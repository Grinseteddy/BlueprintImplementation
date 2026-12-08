package org.larder.cookingassistance.adapter.out.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.larder.cookingassistance.fixtures.HelpRequests;

/**
 * An outbox row becomes the message the AsyncAPI spec promises: channel, stable message id,
 * headers, payload, validated against the spec before it is sent.
 */
class OutboxMessageMapperTest {

  static final UUID REQUEST = HelpRequests.HELP_REQUEST_ID.value();
  static final String HELP_REQUEST_CREATED = OutboxPayloads.helpRequestCreated(REQUEST);
  static final String HELP_PROVIDED = OutboxPayloads.helpProvided(REQUEST);

  final OutboxMessageMapper mapper = new OutboxMessageMapper();

  @DisplayName(
      "HelpRequestCreated row (id 42, aggregate = Lena's request) -> channel cooking-assistance.help-request.created, messageId = UUID v3 of \"cooking-assistance-outbox-42\", headers {messageId, correlationId = helpRequestId, source = cooking-assistance}, payload unchanged -- B3-S01 US-CA-03 op publishHelpRequestCreated")
  @Test
  void helpRequestCreatedRowBecomesItsMessage() {
    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(42, REQUEST, "HelpRequestCreated", HELP_REQUEST_CREATED));

    UUID messageId = UUID.fromString("8c6894b6-9321-3924-ac9a-3d6f6d4c5aa7");
    assertThat(message)
        .isEqualTo(
            new OutgoingMessage(
                "cooking-assistance.help-request.created",
                messageId,
                Map.of(
                    "messageId", messageId.toString(),
                    "correlationId", REQUEST.toString(),
                    "source", "cooking-assistance"),
                HELP_REQUEST_CREATED));
  }

  @DisplayName(
      "HelpProvided row -> channel cooking-assistance.help.provided, headers by the same rules, payload unchanged -- B3-S02 US-CA-03 op publishHelpProvided")
  @Test
  void helpProvidedRowBecomesItsMessage() {
    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(43, REQUEST, "HelpProvided", HELP_PROVIDED));

    UUID messageId = UUID.fromString("14020e3e-d27b-3db8-8fac-cc788859d6e0");
    assertThat(message)
        .isEqualTo(
            new OutgoingMessage(
                "cooking-assistance.help.provided",
                messageId,
                Map.of(
                    "messageId", messageId.toString(),
                    "correlationId", REQUEST.toString(),
                    "source", "cooking-assistance"),
                HELP_PROVIDED));
  }

  @DisplayName("the same row mapped twice -> the same messageId -- B3-S01 US-CA-03 ADR0015")
  @Test
  void sameRowKeepsItsMessageId() {
    OutboxRecord row = new OutboxRecord(42, REQUEST, "HelpRequestCreated", HELP_REQUEST_CREATED);

    assertThat(mapper.toMessage(row).messageId()).isEqualTo(mapper.toMessage(row).messageId());
  }

  @DisplayName(
      "the mapped message validates against the spec; with title removed -> InvalidOutgoingMessage -- B3-S01 US-CA-03 op publishHelpRequestCreated")
  @Test
  void messageBreakingTheSpecIsRefused() {
    String withoutTitle = HELP_REQUEST_CREATED.replace("\"title\":\"Sauce splits\",", "");

    assertThatThrownBy(
            () ->
                mapper.toMessage(new OutboxRecord(42, REQUEST, "HelpRequestCreated", withoutTitle)))
        .isInstanceOf(InvalidOutgoingMessage.class)
        .hasMessageContaining("title");
  }

  @DisplayName(
      "occurredAt \"yesterday\" -> InvalidOutgoingMessage (formats checked on the send side) -- B3-S01 US-CA-03 op publishHelpRequestCreated")
  @Test
  void brokenDateTimeIsRefused() {
    String yesterday =
        HELP_REQUEST_CREATED.replace(
            "\"occurredAt\":\"2026-11-06T18:00:00Z\"", "\"occurredAt\":\"yesterday\"");

    assertThatThrownBy(
            () -> mapper.toMessage(new OutboxRecord(42, REQUEST, "HelpRequestCreated", yesterday)))
        .isInstanceOf(InvalidOutgoingMessage.class);
  }

  @DisplayName(
      "event type the spec does not know (\"CopyBorrowed\") -> UnmappedEvent -- B3-S01 US-CA-03 ADR0015")
  @Test
  void unknownEventTypeIsUnmapped() {
    assertThatThrownBy(() -> mapper.toMessage(new OutboxRecord(44, REQUEST, "CopyBorrowed", "{}")))
        .isInstanceOf(UnmappedEvent.class);
  }

  private static List<String> sendOperationsOfTheSpec() throws Exception {
    try (InputStream in =
        OutboxMessageMapperTest.class
            .getClassLoader()
            .getResourceAsStream("api/cooking-assistance.asyncapi.yaml")) {
      List<String> send = new ArrayList<>();
      new ObjectMapper(new YAMLFactory())
          .readTree(in)
          .get("operations")
          .fields()
          .forEachRemaining(
              operation -> {
                if ("send".equals(operation.getValue().path("action").asText())) {
                  send.add(operation.getKey());
                }
              });
      return send;
    }
  }

  @DisplayName(
      "M1 HelpRequestCancelled row with note 'an ice cube saved it' -> channel cooking-assistance.help-request.cancelled, headers by the same rules, payload unchanged and valid against HelpRequestCancelledPayload -- B3-S03 US-CA-03 op publishHelpRequestCancelled")
  @Test
  void helpRequestCancelledGoesToItsChannel() {
    String cancelled = OutboxPayloads.helpRequestCancelled(REQUEST);

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(44, REQUEST, "HelpRequestCancelled", cancelled));

    UUID messageId = UUID.fromString("18667099-df50-3ac1-a195-d17459263712");
    assertThat(message)
        .isEqualTo(
            new OutgoingMessage(
                "cooking-assistance.help-request.cancelled",
                messageId,
                Map.of(
                    "messageId", messageId.toString(),
                    "correlationId", REQUEST.toString(),
                    "source", "cooking-assistance"),
                cancelled));
  }

  @DisplayName(
      "M2 HelpAccepted row -> channel cooking-assistance.help.accepted, headers by the same rules, payload unchanged and valid against HelpAcceptedPayload -- B3-S04 US-CA-03 op publishHelpAccepted")
  @Test
  void helpAcceptedGoesToItsChannel() {
    String accepted = OutboxPayloads.helpAccepted(REQUEST);

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(45, REQUEST, "HelpAccepted", accepted));

    UUID messageId = UUID.fromString("be1f93d8-d2e4-3fe6-9628-bbe7142bfd69");
    assertThat(message)
        .isEqualTo(
            new OutgoingMessage(
                "cooking-assistance.help.accepted",
                messageId,
                Map.of(
                    "messageId", messageId.toString(),
                    "correlationId", REQUEST.toString(),
                    "source", "cooking-assistance"),
                accepted));
  }

  @DisplayName(
      "M3 HelpRejected row with note 'warm water didn't help' -> channel cooking-assistance.help.rejected, headers by the same rules, payload unchanged and valid against HelpRejectedPayload -- B3-S05 US-CA-03 op publishHelpRejected")
  @Test
  void helpRejectedGoesToItsChannel() {
    String rejected = OutboxPayloads.helpRejected(REQUEST);

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(46, REQUEST, "HelpRejected", rejected));

    UUID messageId = UUID.fromString("577cbd3d-8b41-3202-83f8-1590b0c6d9b9");
    assertThat(message)
        .isEqualTo(
            new OutgoingMessage(
                "cooking-assistance.help.rejected",
                messageId,
                Map.of(
                    "messageId", messageId.toString(),
                    "correlationId", REQUEST.toString(),
                    "source", "cooking-assistance"),
                rejected));
  }

  @DisplayName(
      "M4 HelpRequestTimedOut row (suggestedProviders []) -> channel cooking-assistance.help-request.timed-out, headers by the same rules, payload unchanged and valid against HelpRequestTimedOutPayload -- B3-S06 US-CA-03 op publishHelpRequestTimedOut")
  @Test
  void helpRequestTimedOutGoesToItsChannel() {
    String timedOut = OutboxPayloads.helpRequestTimedOut(REQUEST);

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(47, REQUEST, "HelpRequestTimedOut", timedOut));

    UUID messageId = UUID.fromString("557a5b88-5edd-31f8-967a-8e65db32acc8");
    assertThat(message)
        .isEqualTo(
            new OutgoingMessage(
                "cooking-assistance.help-request.timed-out",
                messageId,
                Map.of(
                    "messageId", messageId.toString(),
                    "correlationId", REQUEST.toString(),
                    "source", "cooking-assistance"),
                timedOut));
  }

  @DisplayName(
      "M5 the send operations of the spec = built (all six); none planned any more (replaces the increment-0 coverage item) -- B3-S03..S06 US-CA-03 ADR0014")
  @Test
  void everySendOperationIsBuilt() throws Exception {
    assertThat(SendOperations.BUILT).containsExactlyInAnyOrderElementsOf(sendOperationsOfTheSpec());
  }

  static final String TRACEPARENT = "00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01";

  @DisplayName(
      "T3 HelpRequestCreated row with traceparent 00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01 -> the message carries header traceparent with that value -- B3-S01 US-CA-03 ADR0020 QS-14")
  @Test
  void traceparentTravelsAsHeader() {
    OutgoingMessage message =
        mapper.toMessage(
            new OutboxRecord(42, REQUEST, "HelpRequestCreated", HELP_REQUEST_CREATED, TRACEPARENT));

    assertThat(message.headers()).containsEntry("traceparent", TRACEPARENT);
  }

  @DisplayName(
      "T4 HelpRequestCreated row without traceparent -> the message has no traceparent header -- B3-S01 US-CA-03 ADR0020")
  @Test
  void noTraceparentWithoutTrace() {
    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(42, REQUEST, "HelpRequestCreated", HELP_REQUEST_CREATED));

    assertThat(message.headers()).doesNotContainKey("traceparent");
  }

  @DisplayName(
      "HelpRequestCreated row for an ingredient -> channel cooking-assistance.help-request.created, valid against the spec, payload unchanged -- B2-S01 US-CA-02 INV-11 op publishHelpRequestCreated")
  @Test
  void helpRequestCreatedForAnIngredientBecomesItsMessage() {
    String payload = OutboxPayloads.helpRequestCreatedForAnIngredient(REQUEST);

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(44, REQUEST, "HelpRequestCreated", payload));

    assertThat(message.channel()).isEqualTo("cooking-assistance.help-request.created");
    assertThat(message.payload()).isEqualTo(payload);
  }

  @DisplayName(
      "HelpProvided row with substitutes -> channel cooking-assistance.help.provided, valid against the spec, payload unchanged -- B2-S02 US-CA-02 INV-12 op publishHelpProvided")
  @Test
  void helpProvidedWithSubstitutesBecomesItsMessage() {
    String payload = OutboxPayloads.helpProvidedWithSubstitutes(REQUEST);

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(45, REQUEST, "HelpProvided", payload));

    assertThat(message.channel()).isEqualTo("cooking-assistance.help.provided");
    assertThat(message.payload()).isEqualTo(payload);
  }

  @DisplayName(
      "HelpProvided row with an empty substitute list -> InvalidOutgoingMessage, never sent -- B2-S02 US-CA-02 INV-12 ADR0015")
  @Test
  void substitutesAgainstTheSpecAreRefused() {
    String noSubstitute =
        OutboxPayloads.helpProvidedWithSubstitutes(REQUEST)
            .replaceAll("\"substitute\":\\[.*\\]\\},", "\"substitute\":[]},");

    assertThatThrownBy(
            () -> mapper.toMessage(new OutboxRecord(46, REQUEST, "HelpProvided", noSubstitute)))
        .isInstanceOf(InvalidOutgoingMessage.class)
        .hasMessageContaining("substitute");
  }

  @DisplayName(
      "HelpRequestCreated row for Lena's catastrophe (recipe Roast chicken, pictures [burnt-chicken-1, burnt-chicken-2]) -> channel cooking-assistance.help-request.created, valid against the spec, payload unchanged -- B4-S01 US-CA-04 INV-19 INV-20 op publishHelpRequestCreated")
  @Test
  void helpRequestCreatedForACatastropheBecomesItsMessage() {
    String payload = OutboxPayloads.helpRequestCreatedForACatastrophe(REQUEST);

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(47, REQUEST, "HelpRequestCreated", payload));

    assertThat(message.channel()).isEqualTo("cooking-assistance.help-request.created");
    assertThat(message.payload()).isEqualTo(payload);
  }

  @DisplayName(
      "HelpRequestCreated row for a catastrophe without recipe and without pictures -> valid against the spec, payload unchanged -- B4-S01 US-CA-04 INV-19 op publishHelpRequestCreated")
  @Test
  void helpRequestCreatedForACatastropheWithoutRecipeOrPicturesBecomesItsMessage() {
    String payload =
        OutboxPayloads.helpRequestCreatedForACatastrophe(REQUEST)
            .replaceFirst("\"recipe\":\"[^\"]*\",\"pictures\":\\[[^\\]]*\\],", "");
    assertThat(payload).doesNotContain("recipe").doesNotContain("pictures");

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(48, REQUEST, "HelpRequestCreated", payload));

    assertThat(message.channel()).isEqualTo("cooking-assistance.help-request.created");
    assertThat(message.payload()).isEqualTo(payload);
  }

  @DisplayName(
      "HelpRequestCreated row with a picture http://img.larder.example/burnt.jpg -> InvalidOutgoingMessage naming pictures, never sent -- B4-S01 US-CA-04 INV-38 SEC-07 ADR0015")
  @Test
  void pictureThatIsNoHttpsLinkIsRefused() {
    String httpPicture =
        OutboxPayloads.helpRequestCreatedForACatastrophe(REQUEST)
            .replace(
                "https://img.larder.example/burnt-chicken-1.jpg",
                "http://img.larder.example/burnt.jpg");
    assertThat(httpPicture).contains("http://img.larder.example/burnt.jpg");

    assertThatThrownBy(
            () ->
                mapper.toMessage(new OutboxRecord(49, REQUEST, "HelpRequestCreated", httpPicture)))
        .isInstanceOf(InvalidOutgoingMessage.class)
        .hasMessageContaining("pictures");
  }

  @DisplayName(
      "HelpProvided row with a CatastropheMitigation (recipe Roast chicken, explanation, images [cut-skin, sauce]) -> channel cooking-assistance.help.provided, valid against the spec, payload unchanged -- B4-S02 US-CA-04 R5.E1 op publishHelpProvided")
  @Test
  void helpProvidedWithAMitigationBecomesItsMessage() {
    String payload = OutboxPayloads.helpProvidedWithAMitigation(REQUEST);

    OutgoingMessage message =
        mapper.toMessage(new OutboxRecord(50, REQUEST, "HelpProvided", payload));

    assertThat(message.channel()).isEqualTo("cooking-assistance.help.provided");
    assertThat(message.payload()).isEqualTo(payload);
  }

  @DisplayName(
      "HelpProvided row with a CatastropheMitigation without explanation -> InvalidOutgoingMessage naming explanation, never sent -- B4-S02 US-CA-04 ADR0015")
  @Test
  void mitigationWithoutExplanationIsRefused() {
    String noExplanation =
        OutboxPayloads.helpProvidedWithAMitigation(REQUEST)
            .replace("\"explanation\":\"Cut off the burnt skin, make a fresh sauce\",", "");
    assertThat(noExplanation).doesNotContain("explanation");

    assertThatThrownBy(
            () -> mapper.toMessage(new OutboxRecord(51, REQUEST, "HelpProvided", noExplanation)))
        .isInstanceOf(InvalidOutgoingMessage.class)
        .hasMessageContaining("explanation");
  }

  // increment 4: B1-S01 (US-CA-01a)

  @DisplayName(
      "the HelpRequestCreated message of Lena's meal-plan request (chef, occasion with +01:00, askedProviders with provider) validates against the spec's send schema; with occasion.guests removed -> InvalidOutgoingMessage (the check reaches into the occasion) -- B1-S01 US-CA-01a op publishHelpRequestCreated")
  @Test
  void aMealPlanHelpRequestCreatedValidatesAgainstTheSpec() {
    String mealPlan =
        """
        {"helpRequestId":"%s","requester":"%s","title":"Menu for my mother-in-law",
         "type":"MENU_PROPOSAL","description":"She is vegetarian and loves Italian food",
         "chef":"%s",
         "occasion":{"name":"Mother-in-law visiting","dateTime":"2026-12-05T19:00:00+01:00",
                     "guests":4,"dietaryNeeds":["vegetarian"],"budget":60.0},
         "askedProviders":[{"providerType":"CHEF","provider":"%s",
                            "deadline":"2026-12-04T18:00:00Z"}],
         "status":"OPEN","occurredAt":"2026-12-03T18:00:00Z"}"""
            .formatted(
                REQUEST,
                HelpRequests.LENA.value(),
                HelpRequests.MARCO.value(),
                HelpRequests.MARCO.value());
    String withoutGuests = mealPlan.replace("\"guests\":4,", "");

    assertThat(mapper.toMessage(new OutboxRecord(44, REQUEST, "HelpRequestCreated", mealPlan)))
        .isNotNull();
    assertThatThrownBy(
            () ->
                mapper.toMessage(
                    new OutboxRecord(45, REQUEST, "HelpRequestCreated", withoutGuests)))
        .isInstanceOf(InvalidOutgoingMessage.class);
  }
}
