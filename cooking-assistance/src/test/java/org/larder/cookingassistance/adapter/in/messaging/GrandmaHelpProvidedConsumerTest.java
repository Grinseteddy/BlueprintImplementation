package org.larder.cookingassistance.adapter.in.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.larder.cookingassistance.application.ProvideGrandmaAvatarHelp;
import org.larder.cookingassistance.application.fakes.InMemoryHelpRequestRepository;
import org.larder.cookingassistance.application.fakes.InMemoryProcessedMessages;
import org.larder.cookingassistance.application.fakes.RecordingUnitOfWork;
import org.larder.cookingassistance.domain.helprequest.CatastropheMitigation;
import org.larder.cookingassistance.domain.helprequest.HelpAnswer;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestStatus;
import org.larder.cookingassistance.domain.helprequest.PreparationStepExplanation;
import org.larder.cookingassistance.domain.helprequest.SubstituteIngredient;
import org.larder.cookingassistance.domain.helprequest.Substitutes;
import org.larder.cookingassistance.domain.helprequest.Unit;
import org.larder.cookingassistance.fixtures.HelpRequests;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * Receive operation consumeGrandmaHelpProvided: the raw message as the transport hands it over ->
 * handler input in our language and the outcome for the transport (ADR0015).
 */
class GrandmaHelpProvidedConsumerTest {

  static final UUID M1 = UUID.fromString("8d9e0f1a-2b3c-4d5e-8f6a-7b8c9d0e1f77");
  static final Map<String, Object> HEADERS =
      Map.of(
          "correlationId", "0b8f7a52-4bfa-4d4e-9d6d-1f4b9c8f9a10",
          "messageId", M1.toString(),
          "source", "grandma-avatar");
  static final String GRANDMAS_ANSWER =
      """
      {
        "helpRequest": "%s",
        "answerTitle": "Butter in a thin stream",
        "answer": {
          "answerType": "PREPARATION_STEP_EXPLANATION",
          "recipe": "%s",
          "howToStep": "%s",
          "description": "Add the butter in a thin stream"
        }
      }
      """
          .formatted(
              HelpRequests.HELP_REQUEST_ID.value(),
              HelpRequests.HOLLANDAISE.value(),
              HelpRequests.STEP_4.value());

  final InMemoryHelpRequestRepository helpRequests = new InMemoryHelpRequestRepository();
  final InMemoryProcessedMessages processedMessages = new InMemoryProcessedMessages();
  final GrandmaHelpProvidedConsumer consumer =
      new GrandmaHelpProvidedConsumer(
          new ProvideGrandmaAvatarHelp(
              helpRequests,
              processedMessages,
              new RecordingUnitOfWork(),
              () -> HelpRequests.HELP_ID.value(),
              HelpRequests.FRIDAY_18_10));

  @BeforeEach
  void lenasRequestToGrandmaIsStored() {
    helpRequests.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR));
  }

  static byte[] bytes(String json) {
    return json.getBytes(StandardCharsets.UTF_8);
  }

  @DisplayName(
      "valid message -> the handler gets GrandmaAnswer(messageId, HelpRequestId, title, PSE); Grandma's help is stored -> ACK -- B3-S02 US-CA-03 op consumeGrandmaHelpProvided")
  @Test
  void validMessageProvidesGrandmasHelp() {
    Outcome outcome = consumer.handle(HEADERS, bytes(GRANDMAS_ANSWER));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .singleElement()
        .satisfies(
            help -> {
              assertThat(help.providerType()).isEqualTo(HelpProviderType.GRANDMA_AVATAR);
              assertThat(help.answerTitle()).isEqualTo("Butter in a thin stream");
              assertThat(((PreparationStepExplanation) help.answer()).howToStep())
                  .isEqualTo(HelpRequests.STEP_4);
            });
    assertThat(processedMessages.recordFirstProcessing(M1)).as("M1 already recorded").isFalse();
  }

  @DisplayName(
      "valid message with unknown fields in the payload and in the answer -> they are ignored, Grandma's help is stored -> ACK -- B3-S02 US-CA-03 op consumeGrandmaHelpProvided (tolerant reader)")
  @Test
  void unknownFieldsAreIgnored() {
    String withUnknownFields =
        GRANDMAS_ANSWER
            .replace("\"answerTitle\":", "\"mood\": \"cheerful\",\n  \"answerTitle\":")
            .replace("\"description\":", "\"difficulty\": \"easy\",\n    \"description\":");

    Outcome outcome = consumer.handle(HEADERS, bytes(withUnknownFields));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .singleElement()
        .satisfies(help -> assertThat(help.answerTitle()).isEqualTo("Butter in a thin stream"));
  }

  @DisplayName(
      "valid message whose source is not grandma-avatar -> DEAD_LETTER, nothing changed -- B3-S02 US-CA-03 OWASP-API10 op consumeGrandmaHelpProvided")
  @Test
  void messageFromAnotherSourceIsDeadLettered() {
    Map<String, Object> fromElsewhere = new HashMap<>(HEADERS);
    fromElsewhere.put("source", "evil-system");

    expectDeadLetteredWithoutEffect(fromElsewhere, bytes(GRANDMAS_ANSWER));
  }

  @DisplayName(
      "Grandma's answer with a javascript: picture link -> DEAD_LETTER, nothing changed -- B3-S02 US-CA-03 INV-38 OWASP-API10 op consumeGrandmaHelpProvided")
  @Test
  void nonHttpsPictureIsDeadLettered() {
    String withScriptLink =
        GRANDMAS_ANSWER.replace(
            "\"description\":", "\"images\": [\"javascript:alert(1)\"],\n    \"description\":");

    expectDeadLetteredWithoutEffect(HEADERS, bytes(withScriptLink));
  }

  @DisplayName(
      "Grandma's answer with the picture link \"https://\" (passes the schema, no URI) -> DEAD_LETTER at once, nothing changed -- B3-S02 US-CA-03 INV-38 OWASP-A10 op consumeGrandmaHelpProvided")
  @Test
  void unparsablePictureLinkIsDeadLettered() {
    String withUnparsableLink =
        GRANDMAS_ANSWER.replace(
            "\"description\":", "\"images\": [\"https://\"],\n    \"description\":");

    expectDeadLetteredWithoutEffect(HEADERS, bytes(withUnparsableLink));
  }

  @DisplayName(
      "answerTitle missing -> DEAD_LETTER, nothing changed -- B3-S02 US-CA-03 op consumeGrandmaHelpProvided")
  @Test
  void missingAnswerTitleIsDeadLettered() {
    String withoutTitle =
        GRANDMAS_ANSWER.replace("\"answerTitle\": \"Butter in a thin stream\",", "");

    expectDeadLetteredWithoutEffect(HEADERS, bytes(withoutTitle));
  }

  @DisplayName(
      "an answerTitle of only a zero-width space and a word joiner -> DEAD_LETTER by the contract (InvalidMessage, spec pattern), nothing changed -- B3-S02 US-CA-03 INV-40 (step 3 r39) op consumeGrandmaHelpProvided")
  @Test
  @ExtendWith(OutputCaptureExtension.class)
  void anInvisibleAnswerTitleIsRefusedByTheContract(CapturedOutput output) {
    String invisibleTitle =
        GRANDMAS_ANSWER.replace(
            "\"answerTitle\": \"Butter in a thin stream\",",
            "\"answerTitle\": \"\\u200B\\u2060\",");

    expectDeadLetteredWithoutEffect(HEADERS, bytes(invisibleTitle));

    assertThat(output).contains("InvalidMessage");
  }

  @DisplayName(
      "L5 a message that can never succeed -> DEAD_LETTER and one WARN line with its message id and the reason, never the answer's text -- B3-S02 US-CA-03 OWASP-A09 QS-14 SEC-06 ADR0015")
  @Test
  void deadLetterIsLogged() {
    String withoutTitle =
        GRANDMAS_ANSWER.replace("\"answerTitle\": \"Butter in a thin stream\",", "");

    List<ILoggingEvent> lines =
        consumerLogLines(() -> consumer.handle(HEADERS, bytes(withoutTitle)));

    assertThat(lines)
        .singleElement()
        .satisfies(
            line -> {
              assertThat(line.getLevel()).isEqualTo(Level.WARN);
              assertThat(line.getFormattedMessage())
                  .contains(HEADERS.get("messageId").toString(), "dead-letter")
                  .doesNotContain("Add the butter in a thin stream");
            });
  }

  @DisplayName(
      "L5b a message id with a line break -> DEAD_LETTER and one WARN line that has no line break: the sender cannot forge a log line -- B3-S02 US-CA-03 OWASP-A09 SEC-06")
  @Test
  void aMessageIdCannotForgeALogLine() {
    Map<String, Object> forged = new HashMap<>(HEADERS);
    forged.put("messageId", "x\n2026-11-08 ERROR forged line");

    List<ILoggingEvent> lines =
        consumerLogLines(
            () ->
                assertThat(consumer.handle(forged, bytes(GRANDMAS_ANSWER)))
                    .isEqualTo(Outcome.DEAD_LETTER));

    assertThat(lines)
        .singleElement()
        .satisfies(line -> assertThat(line.getFormattedMessage()).doesNotContain("\n"));
  }

  private void expectDeadLetteredWithoutEffect(Map<String, Object> headers, byte[] body) {
    assertThat(consumer.handle(headers, body)).isEqualTo(Outcome.DEAD_LETTER);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps()).isEmpty();
  }

  @DisplayName(
      "messageId header missing -> DEAD_LETTER, nothing changed -- B3-S02 US-CA-03 op consumeGrandmaHelpProvided")
  @Test
  void missingMessageIdIsDeadLettered() {
    Map<String, Object> withoutMessageId = new HashMap<>(HEADERS);
    withoutMessageId.remove("messageId");

    expectDeadLetteredWithoutEffect(withoutMessageId, bytes(GRANDMAS_ANSWER));
  }

  @DisplayName(
      "messageId \"abc\" -> DEAD_LETTER, nothing changed (formats checked) -- B3-S02 US-CA-03 op consumeGrandmaHelpProvided")
  @Test
  void messageIdThatIsNoUuidIsDeadLettered() {
    Map<String, Object> withInvalidMessageId = new HashMap<>(HEADERS);
    withInvalidMessageId.put("messageId", "abc");

    expectDeadLetteredWithoutEffect(withInvalidMessageId, bytes(GRANDMAS_ANSWER));
  }

  @DisplayName(
      "body is not JSON -> DEAD_LETTER, nothing changed -- B3-S02 US-CA-03 op consumeGrandmaHelpProvided")
  @Test
  void bodyThatIsNoJsonIsDeadLettered() {
    expectDeadLetteredWithoutEffect(HEADERS, bytes("{not json"));
  }

  @DisplayName(
      "the same message twice -> one help; ACK both times -- B3-S02 US-CA-03 ADR0015 op consumeGrandmaHelpProvided")
  @Test
  void sameMessageTwiceHasOneEffect() {
    Outcome first = consumer.handle(HEADERS, bytes(GRANDMAS_ANSWER));
    Outcome redelivery = consumer.handle(HEADERS, bytes(GRANDMAS_ANSWER));

    assertThat(List.of(first, redelivery)).containsOnly(Outcome.ACK);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .hasSize(1);
  }

  @DisplayName(
      "unknown help request -> DEAD_LETTER -- B3-S02 US-CA-03 ADR0015 op consumeGrandmaHelpProvided")
  @Test
  void unknownHelpRequestIsDeadLettered() {
    String forUnknownRequest =
        GRANDMAS_ANSWER.replace(
            HelpRequests.HELP_REQUEST_ID.value().toString(),
            "00000000-0000-7000-8000-000000000009");

    assertThat(consumer.handle(HEADERS, bytes(forUnknownRequest))).isEqualTo(Outcome.DEAD_LETTER);
  }

  @DisplayName(
      "Grandma Avatar not asked (ProviderNotAsked) -> DEAD_LETTER -- B3-S02 US-CA-03 INV-01 ADR0015 op consumeGrandmaHelpProvided")
  @Test
  void domainRejectionIsDeadLettered() {
    helpRequests.clear();
    helpRequests.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY));

    expectDeadLetteredWithoutEffect(HEADERS, bytes(GRANDMAS_ANSWER));
  }

  @DisplayName(
      "repository throws an unexpected error -> RETRY -- B3-S02 US-CA-03 ADR0015 op consumeGrandmaHelpProvided")
  @Test
  void unexpectedErrorIsRetried() {
    helpRequests.interleave(
        () -> {
          throw new RuntimeException("connection refused for user larder");
        });

    assertThat(consumer.handle(HEADERS, bytes(GRANDMAS_ANSWER))).isEqualTo(Outcome.RETRY);
  }

  @DisplayName(
      "Grandma's answer to a request that is cancelled, closed or timed out -> ACK (ignored), nothing changed, one INFO log line with the message id and the request's state -- B3-S03,B3-S04,B3-S06 US-CA-03 op consumeGrandmaHelpProvided (step 9 r2 from step 13, Q-A2)")
  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"cancelled", "closed", "timed out"})
  @ExtendWith(OutputCaptureExtension.class)
  void lateAnswerIsIgnored(String state, CapturedOutput output) {
    HelpRequest lenas = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    switch (state) {
      case "cancelled" -> lenas.cancel(Optional.empty(), HelpRequests.FRIDAY_18_10);
      case "closed" -> {
        HelpRequests.grandmaExplainsStep4(lenas);
        lenas.accept(HelpRequests.HELP_ID, HelpRequests.FRIDAY_18_10);
      }
      default -> lenas.timeOut(Clock.fixed(Instant.parse("2026-11-07T05:00:01Z"), ZoneOffset.UTC));
    }
    helpRequests.save(lenas);
    HelpRequest before = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();

    Outcome outcome = consumer.handle(HEADERS, bytes(GRANDMAS_ANSWER));

    HelpRequest after = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(after.status()).isEqualTo(before.status());
    assertThat(after.helps()).hasSameSizeAs(before.helps());
    assertThat(output.getOut())
        .containsOnlyOnce(M1.toString())
        .contains("INFO")
        .contains(before.status().name());
  }

  @DisplayName(
      "Grandma's answer after her deadline, the request still open -> ACK (ignored), no Help stored, one INFO log line with the message id and the reason -- B3-S02 INV-09 US-CA-03 op consumeGrandmaHelpProvided (step 9 r3 from step 13, Q-A2)")
  @Test
  @ExtendWith(OutputCaptureExtension.class)
  void answerAfterItsDeadlineIsIgnored(CapturedOutput output) {
    GrandmaHelpProvidedConsumer oneSecondAfterTheDeadline =
        new GrandmaHelpProvidedConsumer(
            new ProvideGrandmaAvatarHelp(
                helpRequests,
                processedMessages,
                new RecordingUnitOfWork(),
                () -> HelpRequests.HELP_ID.value(),
                Clock.fixed(Instant.parse("2026-11-07T05:00:01Z"), ZoneOffset.UTC)));

    Outcome outcome = oneSecondAfterTheDeadline.handle(HEADERS, bytes(GRANDMAS_ANSWER));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps()).isEmpty();
    assertThat(output.getOut())
        .containsOnlyOnce(M1.toString())
        .contains("INFO")
        .contains("deadline");
  }

  /** The consumer's log lines while {@code handling} runs. */
  private static List<ILoggingEvent> consumerLogLines(Runnable handling) {
    ListAppender<ILoggingEvent> lines = new ListAppender<>();
    lines.start();
    Logger consumerLog = (Logger) LoggerFactory.getLogger(GrandmaHelpProvidedConsumer.class);
    consumerLog.addAppender(lines);
    try {
      handling.run();
    } finally {
      consumerLog.detachAppender(lines);
    }
    return lines.list;
  }

  @DisplayName(
      "M3a Grandma's answer to Lena's cancelled request -> the INFO line 'ignored' has helpRequestId = Lena's request in its log context; afterwards it is cleared -- B3-S03 US-CA-03 ADR0020 QS-14 op consumeGrandmaHelpProvided")
  @Test
  void ignoredAnswerLogLineCarriesTheHelpRequestId() {
    HelpRequest lenas = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    lenas.cancel(Optional.empty(), HelpRequests.FRIDAY_18_10);
    helpRequests.save(lenas);

    List<ILoggingEvent> lines =
        consumerLogLines(() -> consumer.handle(HEADERS, bytes(GRANDMAS_ANSWER)));

    assertThat(lines)
        .filteredOn(line -> line.getFormattedMessage().contains("ignored"))
        .singleElement()
        .satisfies(
            line ->
                assertThat(line.getMDCPropertyMap())
                    .containsEntry(
                        "helpRequestId", HelpRequests.HELP_REQUEST_ID.value().toString()));
    assertThat(MDC.get("helpRequestId")).isNull();
  }

  @DisplayName(
      "M3b repository throws an unexpected error -> the WARN line 'retrying' has helpRequestId = Lena's request in its log context -- B3-S02 US-CA-03 ADR0020 QS-14 op consumeGrandmaHelpProvided")
  @Test
  void retriedAnswerLogLineCarriesTheHelpRequestId() {
    helpRequests.interleave(
        () -> {
          throw new RuntimeException("connection refused for user larder");
        });

    List<ILoggingEvent> lines =
        consumerLogLines(() -> consumer.handle(HEADERS, bytes(GRANDMAS_ANSWER)));

    assertThat(lines)
        .filteredOn(line -> line.getFormattedMessage().contains("retrying"))
        .singleElement()
        .satisfies(
            line ->
                assertThat(line.getMDCPropertyMap())
                    .containsEntry(
                        "helpRequestId", HelpRequests.HELP_REQUEST_ID.value().toString()));
  }

  @DisplayName(
      "T17 repository throws an unexpected error -> RETRY; the WARN line 'retrying' names the type with its frames, not the message -- B3-S02 US-CA-03 ADR0019 ADR0020 QS-12 backlog #17 op consumeGrandmaHelpProvided")
  @Test
  void aRetriedAnswerIsLoggedWithoutTheErrorsMessage() {
    RuntimeException unexpected = new RuntimeException("connection refused for user larder");
    helpRequests.interleave(
        () -> {
          throw unexpected;
        });
    List<Outcome> outcomes = new ArrayList<>();

    List<ILoggingEvent> lines =
        consumerLogLines(() -> outcomes.add(consumer.handle(HEADERS, bytes(GRANDMAS_ANSWER))));

    assertThat(outcomes).containsExactly(Outcome.RETRY);
    ILoggingEvent line =
        lines.stream().filter(l -> l.getFormattedMessage().contains("retrying")).findFirst().get();
    assertThat(line.getFormattedMessage() + " " + line.getThrowableProxy().getMessage())
        .doesNotContain("larder");
    assertThat(line.getThrowableProxy().getMessage()).isEqualTo(RuntimeException.class.getName());
    assertThat(line.getThrowableProxy().getStackTraceElementProxyArray()[0].getStackTraceElement())
        .isEqualTo(unexpected.getStackTrace()[0]);
  }

  @DisplayName(
      "Grandma's answer with substitutes for an ingredient request -> ACK; her Help holds the Substitutes (replaces the dead-letter placeholder) -- B2-S02 US-CA-02 INV-12 op consumeGrandmaHelpProvided")
  @Test
  void grandmasSubstitutesAreProvided() {
    lenasIngredientRequestToGrandmaIsStored();

    Outcome outcome = consumer.handle(HEADERS, bytes(grandmaProposes("yogurt", "200", "GRAM")));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    SubstituteIngredient proposed = firstIngredientOfGrandmasHelp();
    assertThat(proposed.name()).isEqualTo("yogurt");
    assertThat(proposed.value()).isEqualByComparingTo("200");
    assertThat(proposed.unit()).isEqualTo(Unit.GRAM);
  }

  @DisplayName(
      "a substitute ingredient in each unit of the message -> ACK, the same unit in the Help -- B2-S02 US-CA-02 INV-12 op consumeGrandmaHelpProvided")
  @ParameterizedTest
  @EnumSource(Unit.class)
  void everyUnitOfTheMessageArrives(Unit unit) {
    lenasIngredientRequestToGrandmaIsStored();

    assertThat(consumer.handle(HEADERS, bytes(grandmaProposes("quark", "2", unit.name()))))
        .isEqualTo(Outcome.ACK);

    assertThat(firstIngredientOfGrandmasHelp().unit()).isEqualTo(unit);
  }

  @DisplayName(
      "an amount of 0.125 in the message -> ACK, 0.125 in the Help -- B2-S02 US-CA-02 INV-12 op consumeGrandmaHelpProvided")
  @Test
  void aFractionalAmountOfTheMessageArrives() {
    lenasIngredientRequestToGrandmaIsStored();

    assertThat(consumer.handle(HEADERS, bytes(grandmaProposes("quark", "0.125", "KILOGRAM"))))
        .isEqualTo(Outcome.ACK);

    assertThat(firstIngredientOfGrandmasHelp().value()).isEqualByComparingTo("0.125");
  }

  @DisplayName(
      "an amount above 10,000 in Grandma's message (schema maximum) -> DEAD_LETTER at once, not RETRY, nothing changed -- B2-S02 US-CA-02 INV-12 SEC-22 OWASP-API10 op consumeGrandmaHelpProvided")
  @ParameterizedTest
  @ValueSource(strings = {"10000.001", "1e400"})
  void anAmountAboveTheMaximumIsDeadLetteredAtOnce(String amount) {
    lenasIngredientRequestToGrandmaIsStored();

    expectDeadLetteredWithoutEffect(HEADERS, bytes(grandmaProposes("yogurt", amount, "GRAM")));
  }

  @DisplayName(
      "an answer with an empty substitute list (schema) -> DEAD_LETTER, nothing changed -- B2-S02 US-CA-02 op consumeGrandmaHelpProvided")
  @Test
  @ExtendWith(OutputCaptureExtension.class)
  void substitutesAgainstTheSchemaAreDeadLettered(CapturedOutput output) {
    lenasIngredientRequestToGrandmaIsStored();
    String noSubstitute =
        grandmaProposes("yogurt", "200", "GRAM").replaceAll("(?s)\\[\\s*\\{.*\\}\\s*\\]", "[]");

    expectDeadLetteredWithoutEffect(HEADERS, bytes(noSubstitute));

    assertThat(output).contains("InvalidMessage");
  }

  @DisplayName(
      "Grandma proposes 2 SMIDGEN of yogurt (a unit the spec does not know yet) -> ACK without effect, one INFO line 'ignored' with the message id; not dead-lettered: consumers are tolerant readers of enum values -- B2-S02 US-CA-02 AsyncAPI info (backlog #13) op consumeGrandmaHelpProvided")
  @Test
  @ExtendWith(OutputCaptureExtension.class)
  void anUnknownUnitFromGrandmaIsIgnored(CapturedOutput output) {
    lenasIngredientRequestToGrandmaIsStored();

    Outcome outcome = consumer.handle(HEADERS, bytes(grandmaProposes("yogurt", "2", "SMIDGEN")));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps()).isEmpty();
    assertThat(output).contains(M1.toString()).contains("ignored");
  }

  @DisplayName(
      "Grandma answers with the answerType WINE_PAIRING (a kind the spec does not know yet) -> ACK without effect, one INFO line 'ignored' with the message id; not dead-lettered -- B3-S02 US-CA-03 AsyncAPI info (backlog #13) op consumeGrandmaHelpProvided")
  @Test
  @ExtendWith(OutputCaptureExtension.class)
  void anUnknownAnswerTypeFromGrandmaIsIgnored(CapturedOutput output) {
    String unknownKind =
        GRANDMAS_ANSWER.replace(
            "\"answerType\": \"PREPARATION_STEP_EXPLANATION\"", "\"answerType\": \"WINE_PAIRING\"");

    Outcome outcome = consumer.handle(HEADERS, bytes(unknownKind));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps()).isEmpty();
    assertThat(output).contains(M1.toString()).contains("ignored");
  }

  @DisplayName(
      "a name of only spaces from Grandma -> DEAD_LETTER by the contract (InvalidMessage, the spec's non-blank pattern), nothing changed -- B2-S02 US-CA-02 INV-12 (step 3 r13; backlog #9, step 4 r39) op consumeGrandmaHelpProvided")
  @Test
  @ExtendWith(OutputCaptureExtension.class)
  void aBlankNameFromGrandmaIsDeadLettered(CapturedOutput output) {
    lenasIngredientRequestToGrandmaIsStored();

    expectDeadLetteredWithoutEffect(HEADERS, bytes(grandmaProposes("   ", "200", "GRAM")));

    assertThat(output).contains("InvalidMessage");
  }

  @DisplayName(
      "Lena rejected yogurt; Grandma proposes yogurt again -> ACK (ignored), no further Help, one INFO line with message id and the rejection type -- B3-S05 US-CA-02 INV-15 (step 3 r14) op consumeGrandmaHelpProvided")
  @Test
  @ExtendWith(OutputCaptureExtension.class)
  void aRepeatedRejectedSubstituteIsIgnored(CapturedOutput output) {
    helpRequests.clear();
    HelpRequest request = HelpRequests.lenaAsksForASubstitute(HelpProviderType.GRANDMA_AVATAR);
    HelpRequests.grandmaProposes(request, HelpRequests.gramsOf("yogurt", "200"));
    request.reject(
        HelpRequests.HELP_ID,
        "too sour",
        Clock.offset(HelpRequests.MONDAY_18_00, Duration.ofHours(2)));
    helpRequests.save(request);

    Outcome outcome = consumer.handle(HEADERS, bytes(grandmaProposes("Yogurt", "150", "GRAM")));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .hasSize(1);
    assertThat(output).contains(M1.toString()).contains("SubstituteRejectedBefore");
  }

  private void lenasCatastropheRequestToGrandmaIsStored() {
    helpRequests.clear();
    helpRequests.save(
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.of(HelpRequests.ROAST_CHICKEN),
            HelpRequests.BURNT_CHICKEN_PHOTOS,
            HelpProviderType.GRANDMA_AVATAR));
  }

  @DisplayName(
      "Grandma's mitigation with an image link of 2049 characters -> DEAD_LETTER, no Help -- B4-S02 US-CA-04 INV-38 OWASP-API4 OWASP-API10 op consumeGrandmaHelpProvided")
  @Test
  void mitigationWithAnOverlongImageLinkIsDeadLettered() {
    lenasCatastropheRequestToGrandmaIsStored();
    String prefix = "https://img.larder.example/";

    expectDeadLetteredWithoutEffect(
        HEADERS,
        bytes(
            grandmaMitigates(
                "", ", \"images\": [\"" + prefix + "a".repeat(2049 - prefix.length()) + "\"]")));
  }

  /** Grandma's mitigation of the burnt chicken; recipe and images are given as JSON fragments. */
  private static String grandmaMitigates(String recipe, String images) {
    return """
        {
          "helpRequest": "%s",
          "answerTitle": "Save the chicken",
          "answer": {
            "answerType": "STEPS_TO_MITIGATE_CATASTROPHE",
            %s"explanation": "Cut off the burnt skin, make a fresh sauce"%s
          }
        }
        """
        .formatted(HelpRequests.HELP_REQUEST_ID.value(), recipe, images);
  }

  private HelpAnswer grandmasAnswer() {
    return helpRequests
        .findById(HelpRequests.HELP_REQUEST_ID)
        .orElseThrow()
        .helps()
        .getFirst()
        .answer();
  }

  private void lenasIngredientRequestToGrandmaIsStored() {
    helpRequests.clear();
    helpRequests.save(HelpRequests.lenaAsksForASubstitute(HelpProviderType.GRANDMA_AVATAR));
  }

  /** Grandma's message proposing one ingredient for the creme fraiche. */
  private static String grandmaProposes(String name, String value, String unit) {
    return """
        {
          "helpRequest": "%s",
          "answerTitle": "Use this",
          "answer": {
            "answerType": "INGREDIENT_SUBSTITUTE",
            "recipe": "%s",
            "substitute": [
              {
                "ingredient": "%s",
                "substituteIngredients": [{"name": "%s", "value": %s, "unit": "%s"}]
              }
            ]
          }
        }
        """
        .formatted(
            HelpRequests.HELP_REQUEST_ID.value(),
            HelpRequests.TOMATO_SOUP.value(),
            HelpRequests.CREME_FRAICHE.value(),
            name,
            value,
            unit);
  }

  private SubstituteIngredient firstIngredientOfGrandmasHelp() {
    Substitutes answer =
        (Substitutes)
            helpRequests
                .findById(HelpRequests.HELP_REQUEST_ID)
                .orElseThrow()
                .helps()
                .getFirst()
                .answer();
    return answer.substitute().getFirst().substituteIngredients().getFirst();
  }

  @DisplayName(
      "a valid message with a CatastropheMitigation (recipe Roast chicken, explanation, images [cut-skin, sauce]) -> the handler receives the same CatastropheMitigation; ACK (replaces AnswerKindNotBuilt) -- B4-S02 US-CA-04 R5.E1 op consumeGrandmaHelpProvided")
  @Test
  void grandmasMitigationIsMappedAndAcknowledged() {
    lenasCatastropheRequestToGrandmaIsStored();

    Outcome outcome =
        consumer.handle(
            HEADERS,
            bytes(
                grandmaMitigates(
                    "\"recipe\": \"%s\", ".formatted(HelpRequests.ROAST_CHICKEN.value()),
                    ", \"images\": [\"https://img.larder.example/cut-skin.jpg\", \"https://img.larder.example/sauce.jpg\"]")));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(grandmasAnswer())
        .isEqualTo(
            new CatastropheMitigation(
                HelpRequests.ROAST_CHICKEN,
                "Cut off the burnt skin, make a fresh sauce",
                List.of(
                    URI.create("https://img.larder.example/cut-skin.jpg"),
                    URI.create("https://img.larder.example/sauce.jpg"))));
  }

  @DisplayName(
      "a CatastropheMitigation without recipe and without images -> mapped with no recipe and no images; ACK -- B4-S02 US-CA-04 INV-37 op consumeGrandmaHelpProvided")
  @Test
  void grandmasMitigationWithoutRecipeOrImagesIsMapped() {
    lenasCatastropheRequestToGrandmaIsStored();

    Outcome outcome = consumer.handle(HEADERS, bytes(grandmaMitigates("", "")));

    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(grandmasAnswer())
        .isEqualTo(
            new CatastropheMitigation(
                null, "Cut off the burnt skin, make a fresh sauce", List.of()));
  }

  @DisplayName(
      "Grandma's mitigation after her side timed out (AnswerTooLate) -> ignored and logged, ACK, not dead-lettered -- B4-S02 US-CA-04 INV-26 r21 Q-A2 op consumeGrandmaHelpProvided")
  @Test
  @ExtendWith(OutputCaptureExtension.class)
  void grandmasLateMitigationIsIgnored(CapturedOutput output) {
    HelpRequest lenas =
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.of(HelpRequests.ROAST_CHICKEN),
            HelpRequests.BURNT_CHICKEN_PHOTOS,
            HelpProviderType.COMMUNITY,
            HelpProviderType.GRANDMA_AVATAR);
    // Sat 18:45:01 CET: Grandma's side timed out, the Community's runs until 18:55
    lenas.timeOut(Clock.fixed(Instant.parse("2026-11-14T17:45:01Z"), ZoneOffset.UTC));
    helpRequests.clear();
    helpRequests.save(lenas);
    GrandmaHelpProvidedConsumer atSaturday1846 =
        new GrandmaHelpProvidedConsumer(
            new ProvideGrandmaAvatarHelp(
                helpRequests,
                processedMessages,
                new RecordingUnitOfWork(),
                () -> HelpRequests.HELP_ID.value(),
                Clock.fixed(Instant.parse("2026-11-14T17:46:00Z"), ZoneOffset.UTC)));

    Outcome outcome =
        atSaturday1846.handle(
            HEADERS,
            bytes(
                grandmaMitigates(
                    "\"recipe\": \"%s\", ".formatted(HelpRequests.ROAST_CHICKEN.value()), "")));

    HelpRequest after = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    assertThat(outcome).isEqualTo(Outcome.ACK);
    assertThat(after.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(after.helps()).isEmpty();
    assertThat(output.getOut()).containsOnlyOnce(M1.toString()).contains("INFO");
  }

  // increment 4: B1-S02 (US-CA-01b)

  @DisplayName(
      "Grandma's message with a MenuProposal -> DEAD_LETTER, no Help (Grandma is never asked on a meal plan) -- B1-S02 US-CA-01b INV-29 op consumeGrandmaHelpProvided")
  @Test
  void aMenuFromGrandmaIsDeadLettered() {
    helpRequests.clear();
    helpRequests.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));

    expectDeadLetteredWithoutEffect(
        HEADERS,
        bytes(
            """
            {
              "helpRequest": "%s",
              "answerTitle": "Grandma's Italian evening",
              "answer": {
                "answerType": "MENU_PROPOSAL",
                "note": "Prepare the soup the day before",
                "servings": 4,
                "meal": "DINNER",
                "course": [
                  {"step": 1, "meal": {"dish": "Pumpkin soup",
                                       "recipe": "0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a31"}}
                ]
              }
            }
            """
                .formatted(HelpRequests.HELP_REQUEST_ID.value())));
  }
}
