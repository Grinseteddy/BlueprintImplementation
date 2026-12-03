package org.larder.cookingassistance.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.larder.cookingassistance.domain.helprequest.AskedProvider;
import org.larder.cookingassistance.domain.helprequest.Course;
import org.larder.cookingassistance.domain.helprequest.Help;
import org.larder.cookingassistance.domain.helprequest.HelpProvider;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestRepository;
import org.larder.cookingassistance.domain.helprequest.HelpRequestStatus;
import org.larder.cookingassistance.domain.helprequest.HelpType;
import org.larder.cookingassistance.domain.helprequest.Meal;
import org.larder.cookingassistance.domain.helprequest.MenuProposal;
import org.larder.cookingassistance.domain.helprequest.Occasion;
import org.larder.cookingassistance.domain.helprequest.ProviderState;
import org.larder.cookingassistance.domain.helprequest.RecipeId;
import org.larder.cookingassistance.fixtures.HelpRequests;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Meal-plan requests in the Help Request repository against PostgreSQL 16 (Testcontainers) --
 * increment 4 (US-CA-01a/b, B1-S01, B1-S02, B3-S05). Optimistic locking and failed saves do not
 * depend on the kind of help and stay in HelpRequestRepositoryIT.
 */
@SpringBootTest(classes = PersistenceTestApplication.class)
@Import(PostgresTestContainer.class)
class HelpRequestMealPlanRepositoryIT {

  private static final RecipeId PUMPKIN_SOUP =
      new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a31"));
  private static final RecipeId RISOTTO =
      new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a32"));
  private static final RecipeId TIRAMISU =
      new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a33"));

  @Autowired JdbcClient jdbc;
  @Autowired HelpRequestRepository repository;

  @BeforeEach
  void emptyTables() {
    jdbc.sql("delete from outbox").update();
    jdbc.sql("delete from help_request_note").update();
    jdbc.sql("delete from help").update();
    jdbc.sql("delete from asked_provider").update();
    jdbc.sql("delete from help_request").update();
  }

  // B1-S01: Request help with a meal plan

  @DisplayName(
      "the V11 migration adds help_request.chef (uuid), review_of (text), occasion_name (text), occasion_at (timestamptz), occasion_utc_offset (text), occasion_guests (int), occasion_dietary_needs (text[]), occasion_budget (numeric), occasion_tastes (text) and asked_provider.provider (uuid), all nullable; a step request saved before has none of them -- B1-S01 US-CA-01a INV-27 INV-29 ADR0009 (decided 2026-12-02: flat columns)")
  @Test
  void v11AddsTheMealPlanColumns() {
    repository.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR));

    List<String> columns =
        jdbc.sql(
                "select table_name || '.' || column_name || ' ' || data_type || ' ' || is_nullable"
                    + " from information_schema.columns"
                    + " where table_schema = 'cooking_assistance'"
                    + " and (table_name = 'help_request' and (column_name in ('chef', 'review_of')"
                    + "      or column_name like 'occasion%')"
                    + "   or table_name = 'asked_provider' and column_name = 'provider')"
                    + " order by table_name, column_name")
            .query(String.class)
            .list();

    assertThat(columns)
        .containsExactly(
            "asked_provider.provider uuid YES",
            "help_request.chef uuid YES",
            "help_request.occasion_at timestamp with time zone YES",
            "help_request.occasion_budget numeric YES",
            "help_request.occasion_dietary_needs ARRAY YES",
            "help_request.occasion_guests integer YES",
            "help_request.occasion_name text YES",
            "help_request.occasion_tastes text YES",
            "help_request.occasion_utc_offset text YES",
            "help_request.review_of text YES");
    assertThat(
            jdbc.sql(
                    "select num_nonnulls(chef, review_of, occasion_name, occasion_at,"
                        + " occasion_utc_offset, occasion_guests, occasion_dietary_needs,"
                        + " occasion_budget, occasion_tastes) from help_request")
                .query(Integer.class)
                .single())
        .isZero();
    assertThat(jdbc.sql("select count(provider) from asked_provider").query(Integer.class).single())
        .isZero();
  }

  @DisplayName(
      "Lena's OPEN request to Marco for \"Mother-in-law visiting\", Sat 5 Dec 2026 19:00+01:00, 4 guests, [vegetarian], budget 60, no tastes, is found again with every field equal: type MENU_PROPOSAL, Chef Marco, the Occasion with offset +01:00, only CHEF asked (Marco by name) until Fri 4 Dec 19:00 CET, ASKED, no reviewOf, no recipe, step, ingredient or pictures, no helps -- B1-S01 US-CA-01a INV-27 INV-29 INV-31 R1.E1")
  @Test
  void lenasMealPlanRequestRoundTrips() {
    repository.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));

    assertThat(repository.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            found -> {
              assertThat(found.type()).isEqualTo(HelpType.MENU_PROPOSAL);
              assertThat(found.chef()).isEqualTo(HelpRequests.MARCO);
              assertThat(found.occasion()).isEqualTo(HelpRequests.MOTHER_IN_LAW_VISITING);
              assertThat(found.askedProviders())
                  .containsExactly(
                      new AskedProvider(
                          HelpProviderType.CHEF,
                          Optional.of(HelpRequests.MARCO),
                          Instant.parse("2026-12-04T18:00:00Z"),
                          ProviderState.ASKED));
              assertThat(found.reviewOf()).isEmpty();
              assertThat(found.recipe()).isNull();
              assertThat(found.howToStep()).isNull();
              assertThat(found.ingredient()).isNull();
              assertThat(found.pictures()).isEmpty();
              assertThat(found.status()).isEqualTo(HelpRequestStatus.OPEN);
              assertThat(found.helps()).isEmpty();
            });
  }

  @DisplayName(
      "an Occasion with budget 60.50, tastes \"Italian, no fish\" and dietary needs [vegetarian, nut-free] round-trips exactly: budget scale kept (60.50, not 60.5), needs in order -- B1-S01 US-CA-01a INV-27")
  @Test
  void aFullOccasionRoundTripsExactly() {
    Occasion full =
        new Occasion(
            "Mother-in-law visiting",
            OffsetDateTime.parse("2026-12-05T19:00:00+01:00"),
            4,
            List.of("vegetarian", "nut-free"),
            new BigDecimal("60.50"),
            "Italian, no fish");
    repository.save(HelpRequests.lenaAsksMarcoForAMenu(full, Optional.empty()));

    assertThat(repository.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            found -> {
              assertThat(found.occasion()).isEqualTo(full);
              assertThat(found.occasion().budget()).hasToString("60.50");
              assertThat(found.occasion().dietaryNeeds()).containsExactly("vegetarian", "nut-free");
            });
  }

  @DisplayName(
      "an Occasion without name, budget and tastes and with no dietary needs round-trips: absent stays absent (null), no needs stays an empty list -- B1-S01 US-CA-01a INV-27")
  @Test
  void aBareOccasionRoundTrips() {
    Occasion bare =
        new Occasion(
            null, OffsetDateTime.parse("2026-12-05T19:00:00+01:00"), 2, List.of(), null, null);
    repository.save(HelpRequests.lenaAsksMarcoForAMenu(bare, Optional.empty()));

    assertThat(repository.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            found -> {
              assertThat(found.occasion()).isEqualTo(bare);
              assertThat(found.occasion().name()).isNull();
              assertThat(found.occasion().budget()).isNull();
              assertThat(found.occasion().tastes()).isNull();
              assertThat(found.occasion().dietaryNeeds()).isEmpty();
            });
  }

  @DisplayName(
      "Lena's request to Marco to review Grandma's Menu \"Lasagne and salad\" keeps its reviewOf link after a reload -- B1-S01 US-CA-01b INV-33 R6.E1")
  @Test
  void theReviewOfLinkRoundTrips() {
    URI grandmasMenu =
        URI.create(
            "https://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df");
    repository.save(
        HelpRequests.lenaAsksMarcoForAMenu(
            HelpRequests.MOTHER_IN_LAW_VISITING, Optional.of(grandmasMenu)));

    assertThat(repository.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(found -> assertThat(found.reviewOf()).contains(grandmasMenu));
  }

  @DisplayName(
      "saving Lena's meal-plan request appends exactly one outbox row HelpRequestCreated for her request (its chef and occasion fields come with step 10) -- B1-S01 US-CA-01a ADR0015")
  @Test
  void savingAMealPlanRequestAppendsHelpRequestCreated() {
    repository.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));

    assertThat(
            jdbc.sql(
                    "select aggregate_type || ' ' || aggregate_id || ' ' || event_type from outbox")
                .query(String.class)
                .list())
        .containsExactly(
            "HelpRequest " + HelpRequests.HELP_REQUEST_ID.value() + " HelpRequestCreated");
  }

  // B1-S02: Provide a Menu

  @DisplayName(
      "Marco's 3-course Menu (starter, main, dessert, each with a recipe) round-trips: ANSWERED, one help by CHEF Marco with the MenuProposal equal, courses in order -- B1-S02 US-CA-01b INV-32 R2.E1")
  @Test
  void marcosMenuRoundTrips() {
    HelpRequest request =
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty());
    MenuProposal menu =
        new MenuProposal(
            "Prepare the soup the day before",
            4,
            Meal.DINNER,
            "Family style",
            List.of(
                new Course(1, "Pumpkin soup", PUMPKIN_SOUP),
                new Course(2, "Mushroom risotto", RISOTTO),
                new Course(3, "Tiramisu", TIRAMISU)));
    HelpRequests.marcoProposes(request, menu);
    repository.save(request);

    assertThat(repository.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            found -> {
              assertThat(found.status()).isEqualTo(HelpRequestStatus.ANSWERED);
              assertThat(found.helps())
                  .singleElement()
                  .satisfies(
                      help -> {
                        assertThat(help.providerType()).isEqualTo(HelpProviderType.CHEF);
                        assertThat(help.provider()).contains(HelpRequests.MARCO);
                        assertThat(help.answer()).isEqualTo(menu);
                      });
            });
  }

  @DisplayName(
      "a Menu with two courses sharing step 2 and no howToServe round-trips: both courses at step 2 in order, howToServe absent -- B1-S02 US-CA-01b INV-32 R2.E2")
  @Test
  void aMenuWithParallelCoursesRoundTrips() {
    HelpRequest request =
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty());
    MenuProposal menu =
        new MenuProposal(
            "Two mains, served together",
            4,
            Meal.DINNER,
            null,
            List.of(
                new Course(1, "Pumpkin soup", PUMPKIN_SOUP),
                new Course(2, "Mushroom risotto", RISOTTO),
                new Course(2, "Tiramisu", TIRAMISU)));
    HelpRequests.marcoProposes(request, menu);
    repository.save(request);

    assertThat(repository.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            found -> {
              MenuProposal stored = (MenuProposal) found.helps().getFirst().answer();
              assertThat(stored).isEqualTo(menu);
              assertThat(stored.courses())
                  .extracting(Course::step, Course::dish)
                  .containsExactly(
                      tuple(1, "Pumpkin soup"), tuple(2, "Mushroom risotto"), tuple(2, "Tiramisu"));
              assertThat(stored.howToServe()).isNull();
            });
  }

  // B3-S05: Reject help (shared), on a meal-plan request

  @DisplayName(
      "Lena rejects Marco's Menu with time left -> Marco asked again (by name) with his new deadline, found again after a reload: rejected help, CHEF side ASKED with provider Marco and the new deadline -- B1-S02,B3-S05 US-CA-01b INV-29 INV-34")
  @Test
  void theChefAskedAgainRoundTrips() {
    HelpRequest request = lenaAsksMarcoTuesdayAndHeAnswers();
    request.reject(HelpRequests.HELP_ID, "Too much meat for her", WEDNESDAY_18_00);
    repository.save(request);

    assertThat(repository.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            found -> {
              assertThat(found.status()).isEqualTo(HelpRequestStatus.OPEN);
              assertThat(found.helps()).singleElement().matches(Help::isRejected);
              assertThat(found.askedProviders())
                  .containsExactly(
                      new AskedProvider(
                          HelpProviderType.CHEF,
                          Optional.of(HelpRequests.MARCO),
                          Instant.parse("2026-12-04T17:00:00Z"),
                          ProviderState.ASKED));
            });
  }

  @DisplayName(
      "Lena rejects Marco's Menu with no time left before the Occasion -> CANCELLED found again after a reload, and the outbox holds HelpRejected, then HelpRequestCancelled, in that order -- B3-S05 US-CA-01b INV-35")
  @Test
  void aRejectionWithNoTimeLeftRoundTripsAsCancelled() {
    HelpRequest request = lenaAsksMarcoTuesdayAndHeAnswers();
    repository.save(request);
    jdbc.sql("delete from outbox").update();
    HelpRequest loaded = repository.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    loaded.reject(
        HelpRequests.HELP_ID,
        "Too much meat for her",
        Clock.fixed(Instant.parse("2026-12-04T20:00:00Z"), ZoneOffset.UTC));
    repository.save(loaded);

    assertThat(repository.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            found -> assertThat(found.status()).isEqualTo(HelpRequestStatus.CANCELLED));
    assertThat(jdbc.sql("select event_type from outbox order by id").query(String.class).list())
        .containsExactly("HelpRejected", "HelpRequestCancelled");
  }

  /** Tuesday 1 December 2026, 10:00 CET. */
  private static final Clock TUESDAY_10_00 =
      Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneOffset.UTC);

  /** Wednesday 2 December 2026, 18:00 CET. */
  private static final Clock WEDNESDAY_18_00 =
      Clock.fixed(Instant.parse("2026-12-02T17:00:00Z"), ZoneOffset.UTC);

  /** Lena asks Marco on Tuesday 10:00 for Saturday 19:00; Marco answers at once. */
  private static HelpRequest lenaAsksMarcoTuesdayAndHeAnswers() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            HelpRequests.MOTHER_IN_LAW_VISITING,
            HelpRequests.MARCO,
            Optional.empty(),
            TUESDAY_10_00);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(HelpRequests.MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before",
            4,
            Meal.DINNER,
            null,
            List.of(new Course(1, "Pumpkin soup", PUMPKIN_SOUP))),
        TUESDAY_10_00);
    return request;
  }
}
