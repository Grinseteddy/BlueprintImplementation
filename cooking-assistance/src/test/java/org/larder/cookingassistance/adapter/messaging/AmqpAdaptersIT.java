package org.larder.cookingassistance.adapter.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.larder.cookingassistance.adapter.in.messaging.GrandmaHelpProvidedConsumer;
import org.larder.cookingassistance.adapter.in.messaging.Outcome;
import org.larder.cookingassistance.adapter.out.messaging.MessagePublisher;
import org.larder.cookingassistance.adapter.out.messaging.OutgoingMessage;
import org.larder.cookingassistance.adapter.out.messaging.UnroutableMessage;
import org.larder.cookingassistance.adapter.out.persistence.PersistenceTestApplication;
import org.larder.cookingassistance.adapter.out.persistence.PostgresTestContainer;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequestRepository;
import org.larder.cookingassistance.fixtures.Eventually;
import org.larder.cookingassistance.fixtures.HelpRequests;
import org.larder.cookingassistance.fixtures.StoryClock;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.backoff.FixedBackOff;

/** The real AMQP adapters deferred from steps 9 and 10, against RabbitMQ (ADR0003, ADR0015). */
@SpringBootTest(
    classes = PersistenceTestApplication.class,
    properties = {
      "cooking-assistance.outbox.poller.enabled=true",
      "spring.rabbitmq.listener.simple.auto-startup=true"
    })
@Import({PostgresTestContainer.class, RabbitTestContainer.class, StoryClock.class})
class AmqpAdaptersIT {

  static final String CREATED = "cooking-assistance.help-request.created";

  @Autowired MessagePublisher publisher;
  @Autowired RabbitTemplate rabbit;
  @Autowired AmqpAdmin admin;
  @Autowired RabbitListenerEndpointRegistry listeners;

  /**
   * The message with this id from the probe, within 5 s; the class's outbox poller may put rows the
   * earlier tests stored on the same channel first.
   */
  private Message ownMessage(String queue, String messageId) {
    long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
    for (long left = deadline - System.nanoTime(); left > 0; left = deadline - System.nanoTime()) {
      Message received = rabbit.receive(queue, Duration.ofNanos(left).toMillis());
      if (received != null && messageId.equals(received.getMessageProperties().getMessageId())) {
        return received;
      }
    }
    return null;
  }

  /**
   * A queue the test owns, bound to the service's exchange; exclusive, so it goes with the
   * connection, but not auto-delete, so it outlives a receive's consumer.
   */
  private String probe(String routingKey) {
    Queue queue = new Queue("probe." + UUID.randomUUID(), false, true, false);
    admin.declareQueue(queue);
    admin.declareBinding(
        BindingBuilder.bind(queue).to(new TopicExchange("cooking-assistance")).with(routingKey));
    return queue.getName();
  }

  static OutgoingMessage message(String channel) {
    UUID id = UUID.fromString("8c6894b6-9321-3924-ac9a-3d6f6d4c5aa7");
    return new OutgoingMessage(
        channel,
        id,
        Map.of(
            "messageId", id.toString(),
            "correlationId", "23a8eeed-35f6-460b-892e-7bb458a8fded",
            "source", "cooking-assistance"),
        "{\"helpRequestId\":\"23a8eeed-35f6-460b-892e-7bb458a8fded\"}");
  }

  @DisplayName(
      "A1 publish -> on exchange cooking-assistance with routing key = channel address; body = payload, AMQP messageId, headers messageId/correlationId/source, content type application/json, persistent -- B3-S01 US-CA-03 ADR0015 op publishHelpRequestCreated")
  @Test
  void publisherPutsTheMessageOnItsChannel() {
    String queue = probe(CREATED);

    publisher.publish(message(CREATED));

    Message received = ownMessage(queue, "8c6894b6-9321-3924-ac9a-3d6f6d4c5aa7");
    assertThat(received).isNotNull();
    assertThat(new String(received.getBody())).isEqualTo(message(CREATED).payload());
    assertThat(received.getMessageProperties().getMessageId())
        .isEqualTo("8c6894b6-9321-3924-ac9a-3d6f6d4c5aa7");
    assertThat(received.getMessageProperties().getHeaders())
        .containsEntry("messageId", "8c6894b6-9321-3924-ac9a-3d6f6d4c5aa7")
        .containsEntry("correlationId", "23a8eeed-35f6-460b-892e-7bb458a8fded")
        .containsEntry("source", "cooking-assistance");
    assertThat(received.getMessageProperties().getContentType()).isEqualTo("application/json");
    assertThat(received.getMessageProperties().getReceivedDeliveryMode())
        .isEqualTo(MessageDeliveryMode.PERSISTENT);
  }

  @DisplayName(
      "A2 publish returns only after the broker confirmed; with the exchange missing it throws -- B3-S01 US-CA-03 ADR0015")
  @Test
  void publishReturnsOnlyAfterTheConfirm() {
    admin.deleteExchange("cooking-assistance");
    try {
      assertThatThrownBy(() -> publisher.publish(message(CREATED)))
          .isInstanceOf(RuntimeException.class);
    } finally {
      admin.declareExchange(new TopicExchange("cooking-assistance", true, false));
    }
  }

  @DisplayName(
      "A3 an unroutable message (no queue bound) throws UnroutableMessage naming its channel (operation binding mandatory: true) -- B3-S01 US-CA-03 ADR0015 AsyncAPI persistentPublish; backlog #8")
  @Test
  void unroutableMessageIsRefused() {
    assertThatThrownBy(() -> publisher.publish(message("cooking-assistance.nobody-listens")))
        .isInstanceOf(UnroutableMessage.class)
        .hasMessage("no queue is bound for cooking-assistance.nobody-listens");
  }

  @DisplayName(
      "A4 a GrandmaHelpProvided message on exchange grandma-avatar, key grandma-avatar.help.provided -> consumer handles it, acked: queue empty, DLQ empty, help stored -- B3-S02 US-CA-03 op consumeGrandmaHelpProvided")
  @Test
  void receivedMessageIsHandedToTheConsumerAndAcked() {
    lenasRequestToGrandmaIsStored();

    grandmaAnswers(GRANDMAS_ANSWER, "1b2c3d4e-5f60-4718-8a9b-0c1d2e3f4a5b");

    Eventually.within(
        Duration.ofSeconds(10),
        () ->
            assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
                .hasSize(1));
    Eventually.within(
        Duration.ofSeconds(10), () -> assertThat(messageCount(GRANDMA_QUEUE)).isZero());
    assertThat(messageCount(DEAD_LETTER_QUEUE)).isZero();
  }

  static final String GRANDMA_QUEUE = "cooking-assistance.grandma-help-provided";
  static final String DEAD_LETTER_QUEUE = "cooking-assistance.dlq";
  static final String GRANDMAS_ANSWER =
      """
      {"helpRequest":"%s","answerTitle":"Butter in a thin stream",\
      "answer":{"answerType":"PREPARATION_STEP_EXPLANATION","recipe":"%s","howToStep":"%s",\
      "description":"Add the butter in a thin stream"}}"""
          .formatted(
              HelpRequests.HELP_REQUEST_ID.value(),
              HelpRequests.HOLLANDAISE.value(),
              HelpRequests.STEP_4.value());

  @Autowired HelpRequestRepository helpRequests;
  @Autowired JdbcClient jdbc;

  private void lenasRequestToGrandmaIsStored() {
    jdbc.sql("delete from processed_message").update();
    jdbc.sql("delete from outbox").update();
    jdbc.sql("delete from help_request_note").update();
    jdbc.sql("delete from help").update();
    jdbc.sql("delete from asked_provider").update();
    jdbc.sql("delete from help_request").update();
    helpRequests.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR));
  }

  /** The test plays the Grandma Avatar context: it owns the grandma-avatar exchange. */
  private void grandmaAnswers(String payload, String messageId) {
    admin.declareExchange(new TopicExchange("grandma-avatar", true, false));
    MessageProperties properties = new MessageProperties();
    properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
    properties.setHeader("correlationId", "0b8f7a52-4bfa-4d4e-9d6d-1f4b9c8f9a10");
    properties.setHeader("messageId", messageId);
    properties.setHeader("source", "grandma-avatar");
    rabbit.send(
        "grandma-avatar",
        "grandma-avatar.help.provided",
        new Message(payload.getBytes(StandardCharsets.UTF_8), properties));
  }

  private int messageCount(String queue) {
    Properties properties = admin.getQueueProperties(queue);
    return properties == null
        ? -1
        : ((Number) properties.get(RabbitAdmin.QUEUE_MESSAGE_COUNT)).intValue();
  }

  @DisplayName(
      "A5 DEAD_LETTER -> rejected without requeue -> in cooking-assistance.dlq with x-death reason, not redelivered -- B3-S02 US-CA-03 ADR0015")
  @Test
  void deadLetterOutcomeGoesToTheDeadLetterQueue() {
    lenasRequestToGrandmaIsStored();
    rabbit.execute(channel -> channel.queuePurge(DEAD_LETTER_QUEUE));
    String withoutTitle =
        GRANDMAS_ANSWER.replace("\"answerTitle\":\"Butter in a thin stream\",", "");

    grandmaAnswers(withoutTitle, "2c3d4e5f-6071-4829-9bac-1d2e3f4a5b6c");

    Eventually.within(
        Duration.ofSeconds(10), () -> assertThat(messageCount(DEAD_LETTER_QUEUE)).isEqualTo(1));
    Message deadLetter = rabbit.receive(DEAD_LETTER_QUEUE, 5_000);
    assertThat(deadLetter.getMessageProperties().getXDeathHeader())
        .singleElement()
        .satisfies(death -> assertThat(String.valueOf(death.get("reason"))).isEqualTo("rejected"));
    assertThat(messageCount(GRANDMA_QUEUE)).isZero();
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps()).isEmpty();
  }

  @DisplayName(
      "A6 RETRY -> redelivered; after 5 deliveries in cooking-assistance.dlq (quorum queue, delivery limit 5) -- B3-S02 US-CA-03 ADR0015")
  @Test
  void retryOutcomeIsDeadLetteredAfterFiveDeliveries() {
    lenasRequestToGrandmaIsStored();
    rabbit.execute(channel -> channel.queuePurge(DEAD_LETTER_QUEUE));
    doReturn(Outcome.RETRY).when(consumer).handle(any(), any());
    try {
      grandmaAnswers(GRANDMAS_ANSWER, "3d4e5f60-7182-493a-acbd-2e3f4a5b6c7d");

      Eventually.within(
          Duration.ofSeconds(20), () -> assertThat(messageCount(DEAD_LETTER_QUEUE)).isEqualTo(1));
      verify(consumer, times(5)).handle(any(), any());
    } finally {
      reset(consumer);
    }
  }

  @MockitoSpyBean GrandmaHelpProvidedConsumer consumer;

  @DisplayName(
      "A7 the outbox poller publishes a pending row to the broker within 5 s -- B3-S01 US-CA-03 ADR0015 QS-08")
  @Test
  void pollerPublishesPendingOutboxRows() {
    String queue = probe(CREATED);

    lenasRequestToGrandmaIsStored();

    Message published = rabbit.receive(queue, 5_000);
    assertThat(published).isNotNull();
    assertThat(published.getMessageProperties().getHeaders())
        .containsEntry("correlationId", HelpRequests.HELP_REQUEST_ID.value().toString());
  }

  @Autowired CachingConnectionFactory connectionFactory;
  @Autowired TransactionTemplate transactions;

  @DisplayName(
      "W1 a row that failed 7 times waits an hour; the broker connection is lost and established again -> the row is published within 5 s -- B3-S01 US-CA-03 ADR0015 QS-04")
  @Test
  void reconnectPublishesWaitingRowsAtOnce() {
    // a named, non-exclusive queue: it survives the connection reset (a probe() queue would not)
    String queue = "amqp-adapters.reconnect";
    admin.declareQueue(new Queue(queue, false, false, false));
    admin.declareBinding(
        BindingBuilder.bind(new Queue(queue))
            .to(new TopicExchange("cooking-assistance"))
            .with(CREATED));
    admin.purgeQueue(queue, false);
    // in one transaction, so the poller never sees the row before it waits
    transactions.executeWithoutResult(
        status -> {
          lenasRequestToGrandmaIsStored();
          jdbc.sql(
                  "update outbox set attempts = 7, last_error = 'broker rejected the message',"
                      + " next_attempt_at = now() + interval '1 hour'")
              .update();
        });

    try {
      connectionFactory.resetConnection();
      connectionFactory.createConnection().close();

      Message published = rabbit.receive(queue, 5_000);
      assertThat(published).isNotNull();
    } finally {
      admin.deleteQueue(queue);
      // the Grandma consumer reconnects too; later tests start only once it is back
      Eventually.within(
          Duration.ofSeconds(10), () -> assertThat(consumerCount(GRANDMA_QUEUE)).isPositive());
    }
  }

  @DisplayName(
      "W2 the Grandma listener retries its broker connection every second: its reconnect is what ends the outbox backoff (N-1) -- B3-S01 US-CA-03 ADR0015 QS-04")
  @Test
  void grandmaListenerRetriesItsConnectionEverySecond() {
    assertThat(listeners.getListenerContainers())
        .singleElement()
        .extracting(container -> ReflectionTestUtils.getField(container, "recoveryBackOff"))
        .isInstanceOfSatisfying(
            FixedBackOff.class, recovery -> assertThat(recovery.getInterval()).isEqualTo(1_000));
  }

  private int consumerCount(String queue) {
    Properties properties = admin.getQueueProperties(queue);
    return properties == null
        ? 0
        : ((Number) properties.get(RabbitAdmin.QUEUE_CONSUMER_COUNT)).intValue();
  }
}
