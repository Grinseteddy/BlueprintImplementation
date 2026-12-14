package org.larder.cookingassistance.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.larder.cookingassistance.adapter.messaging.AsyncApiContract;
import org.larder.cookingassistance.domain.helprequest.CatastropheMitigation;
import org.larder.cookingassistance.domain.helprequest.Course;
import org.larder.cookingassistance.domain.helprequest.HelpProvider;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestEvent;
import org.larder.cookingassistance.domain.helprequest.Meal;
import org.larder.cookingassistance.domain.helprequest.MenuProposal;
import org.larder.cookingassistance.domain.helprequest.Occasion;
import org.larder.cookingassistance.domain.helprequest.PreparationStepExplanation;
import org.larder.cookingassistance.domain.helprequest.RecipeId;
import org.larder.cookingassistance.domain.helprequest.Substitute;
import org.larder.cookingassistance.domain.helprequest.SubstituteIngredient;
import org.larder.cookingassistance.domain.helprequest.Unit;
import org.larder.cookingassistance.fixtures.HelpRequests;

/** The wire format of the outbox payloads: exactly the AsyncAPI fields, no nulls (step 7 r2). */
class OutboxEventMapperTest {

  /** One second after the 12 h deadline of a request made Fri 18:00 (UTC+1). */
  private static final Clock SATURDAY_06_00_01 =
      Clock.fixed(Instant.parse("2026-11-07T05:00:01Z"), ZoneOffset.UTC);

  @DisplayName(
      "HelpRequested -> payload with exactly helpRequestId, requester, title, type, description, recipe, howToStep, askedProviders, status, occurredAt and no null field -- B3-S01 US-CA-03 AsyncAPI HelpRequestCreated")
  @Test
  void helpRequestCreatedCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpRequestId",
            "requester",
            "title",
            "type",
            "description",
            "recipe",
            "howToStep",
            "askedProviders",
            "status",
            "occurredAt");
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpProvided by the Grandma Avatar -> payload with exactly helpId, helpRequest, helpRequester, answerTitle, helpProviderType, answer, helpRequestStatus, occurredAt (no helpProvider); answer with exactly answerType, recipe, howToStep, description, images -- B3-S02 US-CA-03 AsyncAPI HelpProvided")
  @Test
  void helpProvidedByGrandmaCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    HelpRequests.grandmaExplainsStep4(request);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpId",
            "helpRequest",
            "helpRequester",
            "answerTitle",
            "helpProviderType",
            "answer",
            "helpRequestStatus",
            "occurredAt");
    assertThat(fieldNames(payload.get("answer")))
        .containsExactlyInAnyOrder("answerType", "recipe", "howToStep", "description", "images");
    assertNoNulls(payload);
  }

  private static JsonNode payloadOf(HelpRequestEvent event) throws Exception {
    return new ObjectMapper().readTree(OutboxEventMapper.toOutboxEvent(event).payload());
  }

  private static List<String> fieldNames(JsonNode node) {
    List<String> names = new ArrayList<>();
    node.fieldNames().forEachRemaining(names::add);
    return names;
  }

  private static void assertNoNulls(JsonNode node) {
    node.fields()
        .forEachRemaining(
            field -> {
              assertThat(field.getValue().isNull()).as(field.getKey()).isFalse();
              if (field.getValue().isObject()) {
                assertNoNulls(field.getValue());
              }
            });
  }

  @DisplayName(
      "HelpRequestCancelled with note 'an ice cube saved it' -> event_type HelpRequestCancelled, payload with exactly helpRequest, helpRequester, note, reason COOK, askedProviders[providerType, deadline], helpRequestStatus CANCELLED, occurredAt and no null field -- B3-S03 US-CA-03,US-CA-01b INV-08 R7.E1 AsyncAPI HelpRequestCancelled (reason added with AsyncAPI 1.0.16, user 2026-12-08)")
  @Test
  void helpRequestCancelledCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    request.cancel(Optional.of("an ice cube saved it"), HelpRequests.FRIDAY_18_10);
    HelpRequestEvent cancelled = request.pullEvents().getFirst();

    JsonNode payload = payloadOf(cancelled);

    assertThat(OutboxEventMapper.toOutboxEvent(cancelled).eventType())
        .isEqualTo("HelpRequestCancelled");
    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpRequest",
            "helpRequester",
            "reason",
            "note",
            "askedProviders",
            "helpRequestStatus",
            "occurredAt");
    assertThat(fieldNames(payload.get("askedProviders").get(0)))
        .containsExactlyInAnyOrder("providerType", "deadline");
    assertThat(payload.get("reason").asText()).isEqualTo("COOK");
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpRequestCancelled without a note -> the payload has no note field (absent, not null) -- B3-S03 US-CA-03 INV-08 AsyncAPI HelpRequestCancelled (note optional)")
  @Test
  void helpRequestCancelledWithoutNoteHasNoNoteField() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    request.cancel(Optional.empty(), HelpRequests.FRIDAY_18_10);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.has("note")).isFalse();
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpAccepted of Jonas's Help -> event_type HelpAccepted, payload with exactly helpRequest, helpRequester, helpId, helpProviderType COMMUNITY, helpProvider Jonas, helpRequestStatus CLOSED, occurredAt and no null field -- B3-S04 US-CA-03 INV-05 AsyncAPI HelpAccepted")
  @Test
  void helpAcceptedFromJonasCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY);
    HelpRequests.communityMemberExplainsStep4(request, HelpRequests.HELP_ID, HelpRequests.JONAS);
    request.pullEvents();
    request.accept(HelpRequests.HELP_ID, HelpRequests.FRIDAY_18_10);
    HelpRequestEvent accepted = request.pullEvents().getFirst();

    JsonNode payload = payloadOf(accepted);

    assertThat(OutboxEventMapper.toOutboxEvent(accepted).eventType()).isEqualTo("HelpAccepted");
    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpRequest",
            "helpRequester",
            "helpId",
            "helpProviderType",
            "helpProvider",
            "helpRequestStatus",
            "occurredAt");
    assertThat(payload.get("helpProviderType").asText()).isEqualTo("COMMUNITY");
    assertThat(payload.get("helpProvider").asText())
        .isEqualTo(HelpRequests.JONAS.value().toString());
    assertThat(payload.get("helpRequestStatus").asText()).isEqualTo("CLOSED");
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpAccepted of Grandma's Help -> helpProviderType GRANDMA_AVATAR and no helpProvider field -- B3-S04 US-CA-03 INV-05 AsyncAPI HelpAccepted")
  @Test
  void helpAcceptedFromGrandmaHasNoHelpProvider() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR);
    HelpRequests.grandmaExplainsStep4(request);
    request.pullEvents();
    request.accept(HelpRequests.HELP_ID, HelpRequests.FRIDAY_18_10);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.get("helpProviderType").asText()).isEqualTo("GRANDMA_AVATAR");
    assertThat(payload.has("helpProvider")).isFalse();
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpRejected of Grandma's Help at Fri 20:00 with note 'warm water didn't help' -> event_type HelpRejected, payload with exactly helpRequest, helpRequester, helpId, note, askedProviders[GRANDMA_AVATAR, deadline 2026-11-07T07:00:00Z], helpRequestStatus OPEN, occurredAt and no null field -- B3-S05 US-CA-03 INV-06 AsyncAPI HelpRejected")
  @Test
  void helpRejectedCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR);
    HelpRequests.grandmaExplainsStep4(request);
    request.pullEvents();
    request.reject(
        HelpRequests.HELP_ID,
        "warm water didn't help",
        Clock.fixed(Instant.parse("2026-11-06T19:00:00Z"), ZoneOffset.UTC));
    HelpRequestEvent rejected = request.pullEvents().getFirst();

    JsonNode payload = payloadOf(rejected);

    assertThat(OutboxEventMapper.toOutboxEvent(rejected).eventType()).isEqualTo("HelpRejected");
    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpRequest",
            "helpRequester",
            "helpId",
            "note",
            "askedProviders",
            "helpRequestStatus",
            "occurredAt");
    assertThat(payload.get("note").asText()).isEqualTo("warm water didn't help");
    assertThat(payload.get("askedProviders").get(0).get("providerType").asText())
        .isEqualTo("GRANDMA_AVATAR");
    assertThat(payload.get("askedProviders").get(0).get("deadline").asText())
        .isEqualTo("2026-11-07T07:00:00Z");
    assertThat(payload.get("helpRequestStatus").asText()).isEqualTo("OPEN");
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpRequestTimedOut (only Community asked) -> event_type HelpRequestTimedOut, payload with exactly helpRequest, helpRequester, timedOutProviders [COMMUNITY], suggestedProviders [GRANDMA_AVATAR], helpRequestStatus CANCELLED, occurredAt and no null field -- B3-S06 US-CA-03 INV-09 R8.E1 AsyncAPI HelpRequestTimedOut")
  @Test
  void helpRequestTimedOutCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY);
    request.pullEvents();
    request.timeOut(SATURDAY_06_00_01);
    HelpRequestEvent timedOut = request.pullEvents().getFirst();

    JsonNode payload = payloadOf(timedOut);

    assertThat(OutboxEventMapper.toOutboxEvent(timedOut).eventType())
        .isEqualTo("HelpRequestTimedOut");
    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpRequest",
            "helpRequester",
            "timedOutProviders",
            "suggestedProviders",
            "helpRequestStatus",
            "occurredAt");
    assertThat(payload.get("timedOutProviders").toString()).isEqualTo("[\"COMMUNITY\"]");
    assertThat(payload.get("suggestedProviders").toString()).isEqualTo("[\"GRANDMA_AVATAR\"]");
    assertThat(payload.get("helpRequestStatus").asText()).isEqualTo("CANCELLED");
    assertThat(payload.get("occurredAt").asText()).isEqualTo("2026-11-07T05:00:01Z");
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpRequestTimedOut (Community and Grandma asked) -> suggestedProviders is an empty array [], not absent -- B3-S06 US-CA-03 INV-09 R8.E3 AsyncAPI HelpRequestTimedOut")
  @Test
  void helpRequestTimedOutWithNothingToSuggestWritesAnEmptyList() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksAboutStep4(
            HelpProviderType.COMMUNITY, HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    request.timeOut(SATURDAY_06_00_01);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.has("suggestedProviders")).isTrue();
    assertThat(payload.get("suggestedProviders").toString()).isEqualTo("[]");
  }

  @DisplayName(
      "HelpRequested for an ingredient -> payload with exactly helpRequestId, requester, title, type, description, recipe, ingredient, ingredientName \"creme fraiche\", substituteRequirements, askedProviders, status, occurredAt, no howToStep and no null field -- B2-S01 US-CA-02 AsyncAPI HelpRequestCreated")
  @Test
  void helpRequestCreatedForAnIngredientCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksForASubstitute(HelpProviderType.GRANDMA_AVATAR);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpRequestId",
            "requester",
            "title",
            "type",
            "description",
            "recipe",
            "ingredient",
            "ingredientName",
            "substituteRequirements",
            "askedProviders",
            "status",
            "occurredAt");
    assertThat(payload.get("ingredient").asText())
        .isEqualTo(HelpRequests.CREME_FRAICHE.value().toString());
    assertThat(payload.get("ingredientName").asText()).isEqualTo("creme fraiche");
    assertThat(payload.get("substituteRequirements").asText()).isEqualTo("200 g, not available");
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpProvided with substitutes -> answer with exactly answerType, recipe, substitute; each substitute with ingredient, substituteIngredients; each of those with name, value, unit; no null field -- B2-S02 US-CA-02 AsyncAPI HelpProvided")
  @Test
  void helpProvidedWithSubstitutesCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksForASubstitute(HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    HelpRequests.grandmaProposes(request, HelpRequests.gramsOf("yogurt", "200"));

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    JsonNode answer = payload.get("answer");
    assertThat(fieldNames(answer)).containsExactlyInAnyOrder("answerType", "recipe", "substitute");
    assertThat(answer.get("answerType").asText()).isEqualTo("INGREDIENT_SUBSTITUTE");
    assertThat(answer.get("recipe").asText())
        .isEqualTo(HelpRequests.TOMATO_SOUP.value().toString());
    JsonNode substitute = answer.get("substitute").get(0);
    assertThat(fieldNames(substitute))
        .containsExactlyInAnyOrder("ingredient", "substituteIngredients");
    assertThat(substitute.get("ingredient").asText())
        .isEqualTo(HelpRequests.CREME_FRAICHE.value().toString());
    JsonNode ingredient = substitute.get("substituteIngredients").get(0);
    assertThat(fieldNames(ingredient)).containsExactlyInAnyOrder("name", "value", "unit");
    assertThat(ingredient.get("name").asText()).isEqualTo("yogurt");
    assertThat(ingredient.get("value").decimalValue()).isEqualByComparingTo("200");
    assertThat(ingredient.get("unit").asText()).isEqualTo("GRAM");
    assertNoNulls(payload);
  }

  @DisplayName(
      "a substitute ingredient in each of the 13 units is written with the AsyncAPI unit of the same name -- B2-S02 US-CA-02 AsyncAPI Unit")
  @ParameterizedTest
  @EnumSource(Unit.class)
  void everyUnitIsAnAsyncApiUnit(Unit unit) throws Exception {
    JsonNode ingredient = publishedIngredientOf(new BigDecimal("2"), unit);

    assertThat(ingredient.get("unit").asText()).isEqualTo(unit.name());
  }

  @DisplayName(
      "an amount of 0.125 is written as the JSON number 0.125 -- B2-S02 US-CA-02 AsyncAPI SubstituteIngredient.value")
  @Test
  void anAmountIsWrittenAsTheSameNumber() throws Exception {
    JsonNode ingredient = publishedIngredientOf(new BigDecimal("0.125"), Unit.KILOGRAM);

    assertThat(ingredient.get("value").decimalValue()).isEqualByComparingTo("0.125");
  }

  private static JsonNode publishedIngredientOf(BigDecimal amount, Unit unit) throws Exception {
    HelpRequest request = HelpRequests.lenaAsksForASubstitute(HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    HelpRequests.grandmaProposes(
        request,
        new Substitute(
            HelpRequests.CREME_FRAICHE, List.of(new SubstituteIngredient("quark", amount, unit))));
    JsonNode payload = payloadOf(request.pullEvents().getFirst());
    return payload.get("answer").get("substitute").get(0).get("substituteIngredients").get(0);
  }

  // B4-S01: Request help Catastrophe

  @DisplayName(
      "HelpRequested for Lena's burnt roast chicken with recipe and 2 photos, asking Community and Grandma -> payload with type STEPS_TO_MITIGATE_CATASTROPHE, recipe, pictures [burnt-chicken-1, burnt-chicken-2] in order, askedProviders Community until 18:55 and Grandma until 18:45, no howToStep, no ingredient, no null field -- B4-S01 US-CA-04 INV-19 INV-20 INV-26 AsyncAPI HelpRequestCreated")
  @Test
  void helpRequestCreatedForACatastropheCarriesRecipeAndPictures() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.of(HelpRequests.ROAST_CHICKEN),
            HelpRequests.BURNT_CHICKEN_PHOTOS,
            HelpProviderType.COMMUNITY,
            HelpProviderType.GRANDMA_AVATAR);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpRequestId",
            "requester",
            "title",
            "type",
            "description",
            "recipe",
            "pictures",
            "askedProviders",
            "status",
            "occurredAt");
    assertThat(payload.get("type").asText()).isEqualTo("STEPS_TO_MITIGATE_CATASTROPHE");
    assertThat(payload.get("recipe").asText())
        .isEqualTo(HelpRequests.ROAST_CHICKEN.value().toString());
    assertThat(payload.get("pictures"))
        .extracting(JsonNode::asText)
        .containsExactly(
            "https://img.larder.example/burnt-chicken-1.jpg",
            "https://img.larder.example/burnt-chicken-2.jpg");
    Map<String, Instant> deadlines = new HashMap<>();
    payload
        .get("askedProviders")
        .forEach(
            asked ->
                deadlines.put(
                    asked.get("providerType").asText(),
                    Instant.parse(asked.get("deadline").asText())));
    assertThat(deadlines)
        .containsOnly(
            Map.entry("COMMUNITY", Instant.parse("2026-11-14T17:55:00Z")),
            Map.entry("GRANDMA_AVATAR", Instant.parse("2026-11-14T17:45:00Z")));
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpRequested for a catastrophe without a recipe -> payload without recipe, no exception -- B4-S01 US-CA-04 INV-19 AsyncAPI HelpRequestCreated")
  @Test
  void aCatastropheWithoutARecipeHasNoRecipeField() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.empty(), HelpRequests.BURNT_CHICKEN_PHOTOS, HelpProviderType.GRANDMA_AVATAR);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.has("recipe")).isFalse();
    assertNoNulls(payload);
  }

  @DisplayName(
      "HelpRequested for a catastrophe without photos -> payload without pictures -- B4-S01 US-CA-04 INV-20 AsyncAPI HelpRequestCreated (decided 2026-11-13: absent when none)")
  @Test
  void aCatastropheWithoutPhotosHasNoPicturesField() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.of(HelpRequests.ROAST_CHICKEN), List.of(), HelpProviderType.GRANDMA_AVATAR);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.has("pictures")).isFalse();
  }

  // B4-S02: Provide Help (catastrophe mitigation)

  @DisplayName(
      "HelpProvided with Grandma's mitigation -> answer with exactly answerType STEPS_TO_MITIGATE_CATASTROPHE, recipe, explanation \"Cut off the black skin and serve it with a sauce\", images [cut-skin, sauce]; no null field -- B4-S02 US-CA-04 INV-22 AsyncAPI HelpProvided CatastropheMitigation")
  @Test
  void helpProvidedWithAMitigationCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.of(HelpRequests.ROAST_CHICKEN),
            HelpRequests.BURNT_CHICKEN_PHOTOS,
            HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    HelpRequests.grandmaMitigates(request, HelpRequests.ROAST_CHICKEN);

    JsonNode answer = payloadOf(request.pullEvents().getFirst()).get("answer");

    assertThat(fieldNames(answer))
        .containsExactlyInAnyOrder("answerType", "recipe", "explanation", "images");
    assertThat(answer.get("answerType").asText()).isEqualTo("STEPS_TO_MITIGATE_CATASTROPHE");
    assertThat(answer.get("recipe").asText())
        .isEqualTo(HelpRequests.ROAST_CHICKEN.value().toString());
    assertThat(answer.get("explanation").asText())
        .isEqualTo("Cut off the black skin and serve it with a sauce");
    assertThat(answer.get("images"))
        .extracting(JsonNode::asText)
        .containsExactly(
            "https://img.larder.example/cut-skin.jpg", "https://img.larder.example/sauce.jpg");
    assertNoNulls(answer);
  }

  @DisplayName(
      "HelpProvided with a mitigation that names no recipe -> answer without recipe -- B4-S02 US-CA-04 INV-37 AsyncAPI CatastropheMitigation")
  @Test
  void aMitigationWithoutARecipeHasNoRecipeField() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.empty(), List.of(), HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    HelpRequests.grandmaMitigates(request, null);

    JsonNode answer = payloadOf(request.pullEvents().getFirst()).get("answer");

    assertThat(answer.has("recipe")).isFalse();
    assertNoNulls(answer);
  }

  @DisplayName(
      "HelpProvided with Grandma's explanation of step 4 without images -> answer with exactly answerType, recipe, howToStep, description (no images field, not []), no null field, valid against the spec -- B3-S02 US-CA-03 INV-04 AsyncAPI HelpProvided PreparationStepExplanation (images optional: absent when none, backlog #11)")
  @Test
  void anExplanationWithoutImagesHasNoImagesField() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.grandmaAvatar(),
        "Butter in a thin stream",
        new PreparationStepExplanation(
            HelpRequests.HOLLANDAISE,
            HelpRequests.STEP_4,
            "Add the butter in a thin stream",
            List.of()),
        HelpRequests.FRIDAY_18_10);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(fieldNames(payload.get("answer")))
        .containsExactlyInAnyOrder("answerType", "recipe", "howToStep", "description");
    assertNoNulls(payload);
    assertThat(new AsyncApiContract().violations("HelpProvidedPayload", payload)).isEmpty();
  }

  @DisplayName(
      "HelpProvided with Grandma's mitigation without images -> answer with exactly answerType, recipe, explanation (no images field, not []), no null field, valid against the spec -- B4-S02 US-CA-04 INV-22 AsyncAPI HelpProvided CatastropheMitigation (images optional: absent when none, backlog #11)")
  @Test
  void aMitigationWithoutImagesHasNoImagesField() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.of(HelpRequests.ROAST_CHICKEN), List.of(), HelpProviderType.GRANDMA_AVATAR);
    request.pullEvents();
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.grandmaAvatar(),
        "Save the chicken",
        new CatastropheMitigation(
            HelpRequests.ROAST_CHICKEN,
            "Cut off the black skin and serve it with a sauce",
            List.of()),
        Clock.offset(HelpRequests.SATURDAY_18_40, Duration.ofMinutes(4)));

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(fieldNames(payload.get("answer")))
        .containsExactlyInAnyOrder("answerType", "recipe", "explanation");
    assertNoNulls(payload);
    assertThat(new AsyncApiContract().violations("HelpProvidedPayload", payload)).isEmpty();
  }

  // B1-S02: Provide a Menu (increment 4)

  @DisplayName(
      "HelpProvided with Marco's Menu -> answer with exactly answerType MENU_PROPOSAL, note \"Prepare the soup the day before\", servings 4, meal DINNER, howToServe \"Family style\", course [{step 1, meal {dish Pumpkin soup, recipe}}, {step 2, ...}] in order; no null field -- B1-S02 US-CA-01b INV-32 R2.E1 AsyncAPI HelpProvided MenuProposal (added in step 7, user 2026-12-02)")
  @Test
  void helpProvidedWithAMenuCarriesExactlyTheSpecFields() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty());
    request.pullEvents();
    RecipeId pumpkinSoup = new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a31"));
    RecipeId risotto = new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a32"));
    HelpRequests.marcoProposes(
        request,
        new MenuProposal(
            "Prepare the soup the day before",
            4,
            Meal.DINNER,
            "Family style",
            List.of(
                new Course(1, "Pumpkin soup", pumpkinSoup),
                new Course(2, "Mushroom risotto", risotto))));

    JsonNode answer = payloadOf(request.pullEvents().getFirst()).get("answer");

    assertThat(fieldNames(answer))
        .containsExactlyInAnyOrder(
            "answerType", "note", "servings", "meal", "howToServe", "course");
    assertThat(answer.get("answerType").asText()).isEqualTo("MENU_PROPOSAL");
    assertThat(answer.get("note").asText()).isEqualTo("Prepare the soup the day before");
    assertThat(answer.get("servings").asInt()).isEqualTo(4);
    assertThat(answer.get("meal").asText()).isEqualTo("DINNER");
    assertThat(answer.get("howToServe").asText()).isEqualTo("Family style");
    assertThat(answer.get("course")).hasSize(2);
    assertThat(fieldNames(answer.get("course").get(0))).containsExactlyInAnyOrder("step", "meal");
    assertThat(answer.get("course").get(0).get("step").asInt()).isEqualTo(1);
    assertThat(fieldNames(answer.get("course").get(0).get("meal")))
        .containsExactlyInAnyOrder("dish", "recipe");
    assertThat(answer.get("course").get(0).get("meal").get("dish").asText())
        .isEqualTo("Pumpkin soup");
    assertThat(answer.get("course").get(0).get("meal").get("recipe").asText())
        .isEqualTo(pumpkinSoup.value().toString());
    assertThat(answer.get("course").get(1).get("step").asInt()).isEqualTo(2);
    assertThat(answer.get("course").get(1).get("meal").get("dish").asText())
        .isEqualTo("Mushroom risotto");
    assertNoNulls(answer);
  }

  // increment 4: B1-S01, B3-S03, B3-S05 (US-CA-01a/b)

  @DisplayName(
      "HelpRequestCreated of Lena's meal-plan request -> type MENU_PROPOSAL, chef Marco, occasion {name 'Mother-in-law visiting', dateTime, guests 4, dietaryNeeds [vegetarian], budget 60}, askedProviders [{CHEF, provider Marco, deadline}], no recipe, howToStep, ingredient or pictures; no null field -- B1-S01 US-CA-01a INV-27 INV-29 AsyncAPI HelpRequestCreated")
  @Test
  void helpRequestCreatedForAMealPlanCarriesChefAndOccasion() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty());

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(fieldNames(payload))
        .containsExactlyInAnyOrder(
            "helpRequestId",
            "requester",
            "title",
            "type",
            "description",
            "chef",
            "occasion",
            "askedProviders",
            "status",
            "occurredAt");
    assertThat(payload.get("type").asText()).isEqualTo("MENU_PROPOSAL");
    assertThat(payload.get("chef").asText()).isEqualTo(HelpRequests.MARCO.value().toString());
    JsonNode occasion = payload.get("occasion");
    assertThat(occasion.get("name").asText()).isEqualTo("Mother-in-law visiting");
    assertThat(occasion.get("guests").asInt()).isEqualTo(4);
    assertThat(occasion.get("dietaryNeeds"))
        .extracting(JsonNode::asText)
        .containsExactly("vegetarian");
    assertThat(occasion.get("budget").decimalValue()).isEqualByComparingTo("60");
    JsonNode asked = payload.get("askedProviders").get(0);
    assertThat(asked.get("providerType").asText()).isEqualTo("CHEF");
    assertThat(asked.get("provider").asText()).isEqualTo(HelpRequests.MARCO.value().toString());
    assertNoNulls(payload);
  }

  @DisplayName(
      "the occasion's dateTime is written as 2026-12-05T19:00:00+01:00, the offset the Cook gave (decided 2026-12-08), while occurredAt and deadlines stay UTC -- B1-S01 US-CA-01a INV-27 AsyncAPI Occasion")
  @Test
  void theOccasionKeepsTheCooksOffset() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty());

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.get("occasion").get("dateTime").asText())
        .isEqualTo("2026-12-05T19:00:00+01:00");
    assertThat(payload.get("occurredAt").asText()).endsWith("Z");
    assertThat(payload.get("askedProviders").get(0).get("deadline").asText()).endsWith("Z");
  }

  @DisplayName(
      "a budget at the bound, 99,999.99 EUR -> HelpRequestCreated carries it as the JSON number 99999.99 (no Infinity, no string), and the payload matches the AsyncAPI schema -- B1-S01 US-CA-01a INV-27 (step 3 r36) ADR0015 OWASP-A08 SEC-25 AsyncAPI HelpRequestCreated")
  @Test
  void aBudgetAtTheBoundIsPublishedAsTheSameNumber() throws Exception {
    Occasion atTheBound =
        new Occasion(
            "Mother-in-law visiting",
            OffsetDateTime.parse("2026-12-05T19:00:00+01:00"),
            4,
            List.of("vegetarian"),
            new BigDecimal("99999.99"),
            null);
    HelpRequest request = HelpRequests.lenaAsksMarcoForAMenu(atTheBound, Optional.empty());

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    JsonNode budget = payload.get("occasion").get("budget");
    assertThat(budget.isNumber()).as("budget is a JSON number").isTrue();
    assertThat(budget.decimalValue()).isEqualByComparingTo("99999.99");
    assertThat(new AsyncApiContract().violations("HelpRequestCreatedPayload", payload)).isEmpty();
  }

  @DisplayName(
      "an Occasion without name, budget, tastes and dietary needs -> occasion with dateTime and guests only (optional fields absent, never null or []) -- B1-S01 US-CA-01a INV-27 AsyncAPI Occasion")
  @Test
  void aBareOccasionHasNoOptionalFields() throws Exception {
    Occasion bare =
        new Occasion(
            null, OffsetDateTime.parse("2026-12-05T19:00:00+01:00"), 2, List.of(), null, null);
    HelpRequest request = HelpRequests.lenaAsksMarcoForAMenu(bare, Optional.empty());

    JsonNode occasion = payloadOf(request.pullEvents().getFirst()).get("occasion");

    assertThat(fieldNames(occasion)).containsExactlyInAnyOrder("dateTime", "guests");
    assertNoNulls(occasion);
  }

  @DisplayName(
      "HelpRequestCreated of Lena's request to review Grandma's Menu -> reviewOf is the link -- B1-S01 US-CA-01b INV-33 R6.E1 AsyncAPI HelpRequestCreated")
  @Test
  void theReviewOfLinkIsCarried() throws Exception {
    URI grandmasMenu =
        URI.create(
            "https://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df");
    HelpRequest request =
        HelpRequests.lenaAsksMarcoForAMenu(
            HelpRequests.MOTHER_IN_LAW_VISITING, Optional.of(grandmasMenu));

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.path("reviewOf").asText()).isEqualTo(grandmasMenu.toString());
  }

  @DisplayName(
      "HelpRequestCreated of a step-4 request -> no chef, occasion or reviewOf; askedProviders without provider -- B3-S01 US-CA-03 AsyncAPI HelpRequestCreated (guard)")
  @Test
  void aStepRequestHasNoMealPlanFields() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY);

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.has("chef")).isFalse();
    assertThat(payload.has("occasion")).isFalse();
    assertThat(payload.has("reviewOf")).isFalse();
    assertThat(fieldNames(payload.get("askedProviders").get(0)))
        .containsExactlyInAnyOrder("providerType", "deadline");
  }

  @DisplayName(
      "HelpRequestCancelled after Lena cancels her request to Marco -> reason COOK, askedProviders [{CHEF, provider Marco}] -- B3-S03 US-CA-01b INV-34 R7.E7 AsyncAPI HelpRequestCancelled")
  @Test
  void cancelledByLenaCarriesReasonCook() throws Exception {
    HelpRequest request =
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty());
    request.pullEvents();
    request.cancel(
        Optional.empty(), Clock.offset(HelpRequests.THURSDAY_19_00, Duration.ofHours(2)));

    JsonNode payload = payloadOf(request.pullEvents().getFirst());

    assertThat(payload.path("reason").asText()).isEqualTo("COOK");
    assertThat(payload.get("askedProviders").get(0).get("provider").asText())
        .isEqualTo(HelpRequests.MARCO.value().toString());
  }

  @DisplayName(
      "HelpRequestCancelled after Lena rejects Marco's Menu Fri 21:00 -> reason NO_TIME_LEFT -- B3-S05 US-CA-01b INV-35 R7.E6 AsyncAPI HelpRequestCancelled")
  @Test
  void cancelledForNoTimeLeftCarriesItsReason() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksMarcoTuesdayAndHeAnswers();
    request.pullEvents();
    request.reject(
        HelpRequests.HELP_ID,
        "Too much meat for her",
        Clock.fixed(Instant.parse("2026-12-04T20:00:00Z"), ZoneOffset.UTC));
    HelpRequestEvent cancelled = request.pullEvents().get(1);

    JsonNode payload = payloadOf(cancelled);

    assertThat(OutboxEventMapper.toOutboxEvent(cancelled).eventType())
        .isEqualTo("HelpRequestCancelled");
    assertThat(payload.path("reason").asText()).isEqualTo("NO_TIME_LEFT");
  }

  @DisplayName(
      "HelpRejected of Marco's Menu Wed 18:00 -> askedProviders [{CHEF, provider Marco, deadline 2026-12-04T17:00:00Z}] -- B3-S05 US-CA-01b INV-29 INV-34 R7.E3 AsyncAPI HelpRejected")
  @Test
  void rejectedMenuAsksMarcoAgainByName() throws Exception {
    HelpRequest request = HelpRequests.lenaAsksMarcoTuesdayAndHeAnswers();
    request.pullEvents();
    request.reject(
        HelpRequests.HELP_ID,
        "Too much meat for her",
        Clock.fixed(Instant.parse("2026-12-02T17:00:00Z"), ZoneOffset.UTC));

    JsonNode asked = payloadOf(request.pullEvents().getFirst()).get("askedProviders").get(0);

    assertThat(asked.get("providerType").asText()).isEqualTo("CHEF");
    assertThat(asked.get("provider").asText()).isEqualTo(HelpRequests.MARCO.value().toString());
    assertThat(asked.get("deadline").asText()).isEqualTo("2026-12-04T17:00:00Z");
  }
}
