package org.larder.cookingassistance.domain.helprequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.larder.cookingassistance.fixtures.HelpRequests;

// Board B1, US-CA-01a/b/c (increment 4): the Help Request aggregate for a meal plan. Week of the
// examples: Occasion "Mother-in-law visiting" Sat 5 Dec 2026 19:00 CET; Lena asks Chef Marco.
// Out of this increment (planned): INV-30 (Chef availability: R5.E1, R5.E2, R7.E5), passing a
// request on to another Chef (R7.E4, R8.E4, R8.E5), INV-28 R3.E3 (premium ending while a request
// is open).
class HelpRequestMealPlanTest {

  // US-CA-01a — Request a Menu from a Chef (B1-S01)

  /** Thursday 3 December 2026, 19:00 in Berlin (CET). */
  static final Clock THURSDAY_19_00 =
      Clock.fixed(Instant.parse("2026-12-03T18:00:00Z"), ZoneOffset.UTC);

  /** Chef Marco, picked by name (the spec's example chef id). */
  static final CookId MARCO = new CookId(UUID.fromString("39a7aed5-2e50-48c8-8aa6-f3afa9f03f74"));

  /**
   * "Mother-in-law visiting", Saturday 5 December 2026, 19:00 CET, 4 guests, vegetarian, 60 EUR.
   */
  static final Occasion MOTHER_IN_LAW_VISITING =
      new Occasion(
          "Mother-in-law visiting",
          OffsetDateTime.parse("2026-12-05T19:00:00+01:00"),
          4,
          List.of("vegetarian"),
          new BigDecimal("60"),
          null);

  @DisplayName(
      "Thu 3 Dec 19:00 premium Lena asks Marco for a Menu for \"Mother-in-law visiting\", Sat 19:00, 4 guests, vegetarian, 60 EUR -> OPEN, type MENU_PROPOSAL, only Marco asked (CHEF), HelpRequested with the Occasion and Marco, no answer yet -- B1-S01 US-CA-01a INV-27 INV-29 R1.E1")
  @Test
  void lenaAsksMarcoForAMenu() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            THURSDAY_19_00);

    assertThat(request.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(request.type()).isEqualTo(HelpType.MENU_PROPOSAL);
    assertThat(request.askedProviders())
        .extracting(AskedProvider::providerType)
        .containsExactly(HelpProviderType.CHEF);
    assertThat(request.chef()).isEqualTo(MARCO);
    assertThat(request.occasion()).isEqualTo(MOTHER_IN_LAW_VISITING);
    assertThat(request.helps()).isEmpty();
    assertThat(request.pullEvents()).singleElement().isInstanceOf(HelpRequested.class);
  }

  @DisplayName(
      "HelpRequested of a meal-plan request carries the Occasion (name, date and time, guests, dietary needs, budget, tastes), the chef and askedProviders [CHEF], type MENU_PROPOSAL, as the AsyncAPI HelpRequestCreated -- B1-S01 US-CA-01a INV-27 R1.E1")
  @Test
  void helpRequestedCarriesTheOccasionAndTheChef() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);

    HelpRequested requested = (HelpRequested) request.pullEvents().getFirst();
    assertThat(requested.type()).isEqualTo(HelpType.MENU_PROPOSAL);
    assertThat(requested.occasion()).isEqualTo(MOTHER_IN_LAW_VISITING);
    assertThat(requested.chef()).isEqualTo(MARCO);
    assertThat(requested.askedProviders())
        .extracting(AskedProvider::providerType)
        .containsExactly(HelpProviderType.CHEF);
  }

  private static HelpRequest lenaAsksMarco(Occasion occasion) {
    return HelpRequest.requestHelpWithMealPlan(
        HelpRequests.HELP_REQUEST_ID,
        HelpRequests.LENA,
        true,
        "Menu for my mother-in-law",
        "She is vegetarian and loves Italian food",
        occasion,
        MARCO,
        Optional.empty(),
        THURSDAY_19_00);
  }

  @DisplayName(
      "a budget of 0 EUR, 60.12 EUR, 100,000.00 EUR and no budget are kept; 100,000.01 EUR, 1e400 EUR, 60.125 EUR (finer than a cent) and -0.01 EUR -> rejected with BudgetOutOfBounds -- B1-S01 US-CA-01a INV-27 (step 3 r36) OWASP-API4 SEC-25")
  @Test
  void aBudgetIsAtMost100000EuroWithCents() {
    for (String budget : List.of("0", "60.12", "100000.00")) {
      assertThat(lenaAsksMarco(withBudget(budget)).occasion().budget())
          .as(budget)
          .isEqualByComparingTo(budget);
    }
    assertThat(lenaAsksMarco(withBudget(null)).occasion().budget()).isNull();
    for (String budget : List.of("100000.01", "1e400", "60.125", "-0.01")) {
      assertThatThrownBy(() -> lenaAsksMarco(withBudget(budget)))
          .as(budget)
          .isInstanceOf(BudgetOutOfBounds.class);
    }
  }

  @DisplayName(
      "Lena's Occasion is named \"   \" -> rejected with TextRequired (occasion.name), nothing requested; no name at all is fine -- B1-S01 US-CA-01a INV-40 R1.E3 (step 3 r38)")
  @Test
  void anOccasionHasAName() {
    Occasion unnamed =
        new Occasion(
            "   ",
            MOTHER_IN_LAW_VISITING.dateTime(),
            MOTHER_IN_LAW_VISITING.guests(),
            MOTHER_IN_LAW_VISITING.dietaryNeeds(),
            MOTHER_IN_LAW_VISITING.budget(),
            MOTHER_IN_LAW_VISITING.tastes());

    assertThatThrownBy(() -> lenaAsksMarco(unnamed))
        .isInstanceOfSatisfying(
            TextRequired.class,
            rejected -> assertThat(rejected.field()).isEqualTo("occasion.name"));
    Occasion noName =
        new Occasion(
            null,
            MOTHER_IN_LAW_VISITING.dateTime(),
            MOTHER_IN_LAW_VISITING.guests(),
            MOTHER_IN_LAW_VISITING.dietaryNeeds(),
            MOTHER_IN_LAW_VISITING.budget(),
            MOTHER_IN_LAW_VISITING.tastes());
    assertThat(lenaAsksMarco(noName).occasion().name()).isNull();
  }

  @DisplayName(
      "Lena's Occasion lists the dietary need \"  \" or \"\" -> rejected with TextRequired (occasion.dietaryNeeds); no dietary needs at all are fine -- B1-S01 US-CA-01a INV-40 R1.E4 (step 3 r38)")
  @Test
  void aDietaryNeedSaysSomething() {
    for (String need : List.of("  ", "")) {
      Occasion blankNeed =
          new Occasion(
              MOTHER_IN_LAW_VISITING.name(),
              MOTHER_IN_LAW_VISITING.dateTime(),
              MOTHER_IN_LAW_VISITING.guests(),
              List.of("vegetarian", need),
              MOTHER_IN_LAW_VISITING.budget(),
              MOTHER_IN_LAW_VISITING.tastes());

      assertThatThrownBy(() -> lenaAsksMarco(blankNeed))
          .as("\"%s\"", need)
          .isInstanceOfSatisfying(
              TextRequired.class,
              rejected -> assertThat(rejected.field()).isEqualTo("occasion.dietaryNeeds"));
    }
    Occasion noNeeds =
        new Occasion(
            MOTHER_IN_LAW_VISITING.name(),
            MOTHER_IN_LAW_VISITING.dateTime(),
            MOTHER_IN_LAW_VISITING.guests(),
            List.of(),
            MOTHER_IN_LAW_VISITING.budget(),
            MOTHER_IN_LAW_VISITING.tastes());
    assertThat(lenaAsksMarco(noNeeds).occasion().dietaryNeeds()).isEmpty();
  }

  @DisplayName(
      "Lena's Occasion has the tastes \"  \" or \"\" -> rejected with TextRequired (occasion.tastes); no tastes at all are fine -- B1-S01 US-CA-01a INV-40 R1.E4 (step 3 r38)")
  @Test
  void tastesWhenGivenSaySomething() {
    for (String tastes : List.of("  ", "")) {
      assertThatThrownBy(() -> lenaAsksMarco(withTastes(tastes)))
          .isInstanceOfSatisfying(
              TextRequired.class,
              rejected -> assertThat(rejected.field()).isEqualTo("occasion.tastes"));
    }
    assertThat(lenaAsksMarco(withTastes(null)).occasion().tastes()).isNull();
  }

  @DisplayName(
      "an Occasion for 1 or 100 guests is kept; 0 or 101 guests -> rejected with GuestsOutOfBounds -- B1-S01 US-CA-01a INV-27 R1.E5 (step 3 r38) OWASP-API4 O-10")
  @Test
  void anOccasionIsFor1To100Guests() {
    for (int guests : List.of(1, 100)) {
      assertThat(lenaAsksMarco(withGuests(guests)).occasion().guests()).isEqualTo(guests);
    }
    for (int guests : List.of(0, 101)) {
      assertThatThrownBy(() -> lenaAsksMarco(withGuests(guests)))
          .as("%d guests", guests)
          .isInstanceOf(GuestsOutOfBounds.class);
    }
  }

  @DisplayName(
      "Lena, who is also a Chef, picks herself -> rejected with OwnRequest (rule INV-36), nothing requested -- B1-S01 US-CA-01a INV-36 R4.E4 (step 3 r38)")
  @Test
  void lenaCannotAskHerself() {
    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithMealPlan(
                    HelpRequests.HELP_REQUEST_ID,
                    HelpRequests.LENA,
                    true,
                    "Menu for my mother-in-law",
                    "She is vegetarian and loves Italian food",
                    MOTHER_IN_LAW_VISITING,
                    HelpRequests.LENA,
                    Optional.empty(),
                    THURSDAY_19_00))
        .isInstanceOfSatisfying(
            OwnRequest.class, rejected -> assertThat(rejected.rule()).isEqualTo("INV-36"));
  }

  private static Occasion withGuests(int guests) {
    return new Occasion(
        MOTHER_IN_LAW_VISITING.name(),
        MOTHER_IN_LAW_VISITING.dateTime(),
        guests,
        MOTHER_IN_LAW_VISITING.dietaryNeeds(),
        MOTHER_IN_LAW_VISITING.budget(),
        MOTHER_IN_LAW_VISITING.tastes());
  }

  private static Occasion withTastes(String tastes) {
    return new Occasion(
        MOTHER_IN_LAW_VISITING.name(),
        MOTHER_IN_LAW_VISITING.dateTime(),
        MOTHER_IN_LAW_VISITING.guests(),
        MOTHER_IN_LAW_VISITING.dietaryNeeds(),
        MOTHER_IN_LAW_VISITING.budget(),
        tastes);
  }

  private static Occasion withBudget(String budget) {
    return new Occasion(
        MOTHER_IN_LAW_VISITING.name(),
        MOTHER_IN_LAW_VISITING.dateTime(),
        MOTHER_IN_LAW_VISITING.guests(),
        MOTHER_IN_LAW_VISITING.dietaryNeeds(),
        budget == null ? null : new BigDecimal(budget),
        MOTHER_IN_LAW_VISITING.tastes());
  }

  @DisplayName(
      "Lena needs Menus for Saturday dinner and Sunday lunch -> two separate requests, each with its own Occasion and id -- B1-S01 US-CA-01a INV-27 R1.E2")
  @Test
  void twoOccasionsAreTwoRequests() {
    Occasion sundayLunch =
        new Occasion(
            "Sunday lunch with the family",
            OffsetDateTime.parse("2026-12-06T13:00:00+01:00"),
            6,
            List.of(),
            null,
            null);
    HelpRequestId sundaysRequest =
        new HelpRequestId(UUID.fromString("01a1db25-0a00-7000-8000-00000000b106"));

    HelpRequest saturday = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    HelpRequest sunday =
        HelpRequest.requestHelpWithMealPlan(
            sundaysRequest,
            HelpRequests.LENA,
            true,
            "Menu for Sunday lunch",
            "The whole family comes",
            sundayLunch,
            MARCO,
            Optional.empty(),
            THURSDAY_19_00);

    assertThat(saturday.id()).isNotEqualTo(sunday.id());
    assertThat(saturday.occasion()).isEqualTo(MOTHER_IN_LAW_VISITING);
    assertThat(sunday.occasion()).isEqualTo(sundayLunch);
  }

  @DisplayName(
      "Tom (free plan, not premium) asks Marco -> rejected with NotPremium (NOT_PREMIUM, rule INV-28), no request, no event -- B1-S01 US-CA-01a INV-28 R3.E1")
  @Test
  void tomOnTheFreePlanIsRefused() {
    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithMealPlan(
                    HelpRequests.HELP_REQUEST_ID,
                    TOM,
                    false,
                    "Menu for my birthday",
                    "Six friends, nothing fancy",
                    MOTHER_IN_LAW_VISITING,
                    MARCO,
                    Optional.empty(),
                    THURSDAY_19_00))
        .isInstanceOfSatisfying(
            NotPremium.class, rejected -> assertThat(rejected.rule()).isEqualTo("INV-28"));
  }

  /** Tom, a Cook on the free plan. */
  static final CookId TOM = new CookId(UUID.fromString("0b2c4d6e-8f10-4a12-9c14-1e3f5a7b9d02"));

  @DisplayName(
      "Lena's premium ended yesterday (not premium now) -> rejected with NotPremium (rule INV-28), no request -- B1-S01 US-CA-01a INV-28 R3.E2")
  @Test
  void endedPremiumIsRefused() {
    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithMealPlan(
                    HelpRequests.HELP_REQUEST_ID,
                    HelpRequests.LENA,
                    false,
                    "Menu for my mother-in-law",
                    "She is vegetarian and loves Italian food",
                    MOTHER_IN_LAW_VISITING,
                    MARCO,
                    Optional.empty(),
                    THURSDAY_19_00))
        .isInstanceOfSatisfying(
            NotPremium.class, rejected -> assertThat(rejected.rule()).isEqualTo("INV-28"));
  }

  @DisplayName(
      "Lena picks Marco -> only Marco receives it: Jonas answering for the Community and Ana (another chef) answering are rejected with ProviderNotAsked (rule INV-01), no help -- B1-S01,B1-S02 US-CA-01a INV-29 R4.E1")
  @Test
  void onlyThePickedChefReceivesIt() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    MenuProposal menu =
        new MenuProposal("A light dinner", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT);

    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.HELP_ID,
                    HelpProvider.community(HelpRequests.JONAS),
                    "My idea",
                    menu,
                    THURSDAY_21_00))
        .isInstanceOf(ProviderNotAsked.class);
    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.HELP_ID, HelpProvider.chef(ANA), "My menu", menu, THURSDAY_21_00))
        .isInstanceOf(ProviderNotAsked.class);
    assertThat(request.helps()).isEmpty();
  }

  /** Chef Ana, not picked by Lena for this request. */
  static final CookId ANA = new CookId(UUID.fromString("39a7aed5-2e50-48c8-8aa6-f3afa9f03f75"));

  @DisplayName(
      "a meal-plan request that names no chef -> rejected with NoHelpProviderChosen (rule INV-01: choose a provider), no request -- B1-S01 US-CA-01a INV-29")
  @Test
  void aMealPlanRequestNamesAChef() {
    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithMealPlan(
                    HelpRequests.HELP_REQUEST_ID,
                    HelpRequests.LENA,
                    true,
                    "Menu for my mother-in-law",
                    "She is vegetarian and loves Italian food",
                    MOTHER_IN_LAW_VISITING,
                    null,
                    Optional.empty(),
                    THURSDAY_19_00))
        .isInstanceOfSatisfying(
            NoHelpProviderChosen.class,
            rejected -> assertThat(rejected.rule()).isEqualTo("INV-01"));
  }

  @DisplayName(
      "Lena asks Marco and Ana, accepts Marco's Menu -> Marco's request CLOSED, Ana's stays OPEN: a design property, two requests are separate aggregates and accepting one changes nothing on the other (the acceptance scenario shows it end to end) -- B1-S01,B3-S04 US-CA-01a INV-29 R4.E2")
  @Test
  void acceptingOneRequestLeavesTheOtherOpen() {
    HelpRequest toMarco = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    HelpRequest toAna =
        HelpRequest.requestHelpWithMealPlan(
            new HelpRequestId(UUID.fromString("01a1db25-0a00-7000-8000-00000000a4e2")),
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            ANA,
            Optional.empty(),
            THURSDAY_19_00);
    toMarco.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal("A light dinner", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        THURSDAY_21_00);

    toMarco.accept(HelpRequests.HELP_ID, THURSDAY_21_00);

    assertThat(toMarco.status()).isEqualTo(HelpRequestStatus.CLOSED);
    assertThat(toAna.status()).isEqualTo(HelpRequestStatus.OPEN);
  }

  @DisplayName(
      "Lena cancels Ana's request herself -> CANCELLED, HelpRequestCancelled with reason COOK names the CHEF side (Ana told) -- B3-S03 US-CA-01a INV-29 R4.E3")
  @Test
  void lenaCancelsAnasRequest() {
    HelpRequest toAna =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            ANA,
            Optional.empty(),
            THURSDAY_19_00);
    toAna.pullEvents();

    toAna.cancel(Optional.empty(), THURSDAY_21_00);

    assertThat(toAna.status()).isEqualTo(HelpRequestStatus.CANCELLED);
    assertThat(toAna.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRequestCancelled.class,
            cancelled -> {
              assertThat(cancelled.reason()).isEqualTo(CancellationReason.COOK);
              assertThat(cancelled.askedProviders())
                  .extracting(AskedProvider::providerType)
                  .containsExactly(HelpProviderType.CHEF);
            });
    assertThat(toAna.chef()).isEqualTo(ANA);
  }

  @DisplayName(
      "asked Thu 19:00 for Sat 19:00 (exactly 48 h) -> request made, Marco's deadline Fri 19:00 -- B1-S01 US-CA-01a INV-31 INV-35 R9.E1")
  @Test
  void fortyEightHoursBeforeIsEnough() {
    Occasion saturday19 =
        new Occasion(
            "Mother-in-law visiting",
            OffsetDateTime.parse("2026-12-05T19:00:00+01:00"),
            4,
            List.of("vegetarian"),
            null,
            null);

    HelpRequest request = lenaAsksMarco(saturday19);

    assertThat(request.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(request.askedProviders())
        .singleElement()
        .extracting(AskedProvider::deadline)
        .isEqualTo(OffsetDateTime.parse("2026-12-04T19:00:00+01:00").toInstant());
  }

  @DisplayName(
      "asked Thu 20:00 for Sat 19:00 (47 h) -> rejected with OccasionTooClose (OCCASION_TOO_CLOSE, rule INV-31), no request -- B1-S01 US-CA-01a INV-31 R9.E2")
  @Test
  void fortySevenHoursBeforeIsTooClose() {
    Clock thursday20 = Clock.fixed(Instant.parse("2026-12-03T19:00:00Z"), ZoneOffset.UTC);
    Occasion saturday19 =
        new Occasion(
            "Mother-in-law visiting",
            OffsetDateTime.parse("2026-12-05T19:00:00+01:00"),
            4,
            List.of("vegetarian"),
            null,
            null);

    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithMealPlan(
                    HelpRequests.HELP_REQUEST_ID,
                    HelpRequests.LENA,
                    true,
                    "Menu for my mother-in-law",
                    "She is vegetarian and loves Italian food",
                    saturday19,
                    MARCO,
                    Optional.empty(),
                    thursday20))
        .isInstanceOfSatisfying(
            OccasionTooClose.class, rejected -> assertThat(rejected.rule()).isEqualTo("INV-31"));
  }

  @Label(
      "for any asking time and Occasion: the request is made exactly when the Occasion is at least 48 h after asking, otherwise OccasionTooClose -- B1-S01 US-CA-01a INV-31 property")
  @Property(tries = 1000, seed = HelpRequestPropertiesTest.SEED)
  void theFortyEightHourRuleHoldsForAnyTimes(
      @ForAll @LongRange(min = 1_577_836_800_000L, max = 2_208_988_800_000L) long askedAtMillis,
      @ForAll @LongRange(min = 40 * 60, max = 56 * 60) long minutesToTheOccasion) {
    Instant askedAt = Instant.ofEpochMilli(askedAtMillis);
    Occasion occasion =
        new Occasion(
            "Dinner",
            askedAt.plus(Duration.ofMinutes(minutesToTheOccasion)).atOffset(ZoneOffset.UTC),
            4,
            List.of(),
            null,
            null);
    Clock clock = Clock.fixed(askedAt, ZoneOffset.UTC);

    if (minutesToTheOccasion >= 48 * 60) {
      assertThat(
              HelpRequest.requestHelpWithMealPlan(
                      HelpRequests.HELP_REQUEST_ID,
                      HelpRequests.LENA,
                      true,
                      "Menu",
                      "For four",
                      occasion,
                      MARCO,
                      Optional.empty(),
                      clock)
                  .status())
          .isEqualTo(HelpRequestStatus.OPEN);
    } else {
      assertThatThrownBy(
              () ->
                  HelpRequest.requestHelpWithMealPlan(
                      HelpRequests.HELP_REQUEST_ID,
                      HelpRequests.LENA,
                      true,
                      "Menu",
                      "For four",
                      occasion,
                      MARCO,
                      Optional.empty(),
                      clock))
          .isInstanceOf(OccasionTooClose.class);
    }
  }

  @DisplayName(
      "Lena asks Marco to review Grandma's Menu \"Lasagne and salad\" -> the request keeps the reviewOf link and HelpRequested carries it (Marco gets Grandma's Menu attached) -- B1-S01 US-CA-01b INV-33 R6.E1")
  @Test
  void marcoIsAskedToReviewGrandmasMenu() {
    URI grandmasMenu =
        URI.create(
            "https://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df");

    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Please review Grandma's menu",
            "Lasagne and salad - is it enough for my mother-in-law?",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.of(grandmasMenu),
            THURSDAY_19_00);

    assertThat(request.reviewOf()).contains(grandmasMenu);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRequested.class,
            requested -> assertThat(requested.reviewOf()).contains(grandmasMenu));
  }

  @DisplayName(
      "a reviewOf link that is not https -> rejected with PictureLinkNotSecure (INVALID_PICTURE_LINK, refused like a picture link) -- B1-S01 US-CA-01b INV-33 (step 3 r34)")
  @Test
  void aReviewOfLinkIsHttps() {
    URI plainHttp =
        URI.create(
            "http://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df");

    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithMealPlan(
                    HelpRequests.HELP_REQUEST_ID,
                    HelpRequests.LENA,
                    true,
                    "Please review Grandma's menu",
                    "Lasagne and salad - is it enough for my mother-in-law?",
                    MOTHER_IN_LAW_VISITING,
                    MARCO,
                    Optional.of(plainHttp),
                    THURSDAY_19_00))
        .isInstanceOf(PictureLinkNotSecure.class);
  }

  @DisplayName(
      "a reviewOf link of 2049 characters -> rejected with PictureLinkTooLong (INVALID_PICTURE_LINK); one of 2048 is kept -- B1-S01 US-CA-01b INV-33 (step 3 r34)")
  @Test
  void aReviewOfLinkIsAtMost2048Characters() {
    String base = "https://larder.example/menus/";
    URI atTheBound = URI.create(base + "m".repeat(2048 - base.length()));
    URI oneTooLong = URI.create(base + "m".repeat(2049 - base.length()));

    assertThat(lenaAsksMarcoToReview(atTheBound).reviewOf()).contains(atTheBound);
    assertThatThrownBy(() -> lenaAsksMarcoToReview(oneTooLong))
        .isInstanceOf(PictureLinkTooLong.class);
  }

  private static HelpRequest lenaAsksMarcoToReview(URI grandmasMenu) {
    return HelpRequest.requestHelpWithMealPlan(
        HelpRequests.HELP_REQUEST_ID,
        HelpRequests.LENA,
        true,
        "Please review Grandma's menu",
        "Lasagne and salad - is it enough for my mother-in-law?",
        MOTHER_IN_LAW_VISITING,
        MARCO,
        Optional.of(grandmasMenu),
        THURSDAY_19_00);
  }

  // US-CA-01b — Answer and decide (B1-S02, B3-S04, B3-S05)

  /** Thursday 3 December 2026, 21:00 CET. */
  static final Clock THURSDAY_21_00 =
      Clock.fixed(Instant.parse("2026-12-03T20:00:00Z"), ZoneOffset.UTC);

  static final RecipeId PUMPKIN_SOUP =
      new RecipeId(UUID.fromString("2a1b3c4d-5e6f-4a7b-8c9d-0e1f2a3b4c01"));
  static final RecipeId LASAGNE =
      new RecipeId(UUID.fromString("2a1b3c4d-5e6f-4a7b-8c9d-0e1f2a3b4c02"));
  static final RecipeId TIRAMISU =
      new RecipeId(UUID.fromString("2a1b3c4d-5e6f-4a7b-8c9d-0e1f2a3b4c03"));

  static final List<Course> STARTER_MAIN_DESSERT =
      List.of(
          new Course(1, "Pumpkin soup", PUMPKIN_SOUP),
          new Course(2, "Vegetable lasagne", LASAGNE),
          new Course(3, "Tiramisu", TIRAMISU));

  @DisplayName(
      "Marco proposes starter, main and dessert, each with a recipe -> ANSWERED, one help with a 3-course MenuProposal, HelpProvided with the MenuProposal -- B1-S02 US-CA-01b INV-32 R2.E1")
  @Test
  void marcoProposesThreeCourses() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    request.pullEvents();
    MenuProposal menu =
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT);

    request.provideHelp(
        HelpRequests.HELP_ID, HelpProvider.chef(MARCO), "An Italian evening", menu, THURSDAY_21_00);

    assertThat(request.status()).isEqualTo(HelpRequestStatus.ANSWERED);
    assertThat(request.helps()).singleElement().extracting(Help::answer).isEqualTo(menu);
    assertThat(((MenuProposal) request.helps().getFirst().answer()).courses()).hasSize(3);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpProvided.class, provided -> assertThat(provided.answer()).isEqualTo(menu));
  }

  @DisplayName(
      "Marco proposes main and dessert only -> a valid 2-course Menu, ANSWERED -- B1-S02 US-CA-01b INV-32 R2.E2")
  @Test
  void aTwoCourseMenuIsValid() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    MenuProposal mainAndDessert =
        new MenuProposal(
            "Keep it simple",
            4,
            Meal.DINNER,
            null,
            List.of(
                new Course(1, "Vegetable lasagne", LASAGNE), new Course(2, "Tiramisu", TIRAMISU)));

    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "Two courses are enough",
        mainAndDessert,
        THURSDAY_21_00);

    assertThat(request.status()).isEqualTo(HelpRequestStatus.ANSWERED);
    assertThat(request.helps()).singleElement().extracting(Help::answer).isEqualTo(mainAndDessert);
  }

  @DisplayName(
      "Marco proposes 11 courses -> rejected with TooManyCourses (rule INV-32; the spec's maxItems refuses it at the edge first), no help -- B1-S02 US-CA-01b INV-32 R2.E4")
  @Test
  void elevenCoursesAreTooMany() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    List<Course> elevenCourses =
        java.util.stream.IntStream.rangeClosed(1, 11)
            .mapToObj(step -> new Course(step, "Course " + step, LASAGNE))
            .toList();
    MenuProposal tooLong = new MenuProposal("A feast", 4, Meal.DINNER, null, elevenCourses);

    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.HELP_ID,
                    HelpProvider.chef(MARCO),
                    "A feast",
                    tooLong,
                    THURSDAY_21_00))
        .isInstanceOfSatisfying(
            TooManyCourses.class, rejected -> assertThat(rejected.rule()).isEqualTo("INV-32"));
    assertThat(request.helps()).isEmpty();
  }

  @DisplayName(
      "Marco's Menu serves 1 or 100 -> kept; 0 or 101 -> rejected with ServingsOutOfBounds, no help -- B1-S02 US-CA-01b INV-32 R2.E5 (step 3 r38) OWASP-API4 O-10")
  @Test
  void aMenuServes1To100() {
    for (int servings : List.of(1, 100)) {
      HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
      request.provideHelp(
          HelpRequests.HELP_ID,
          HelpProvider.chef(MARCO),
          "A light dinner",
          servingMenu(servings),
          THURSDAY_21_00);
      assertThat(request.helps()).as("serves %d", servings).hasSize(1);
    }
    for (int servings : List.of(0, 101)) {
      HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
      assertThatThrownBy(
              () ->
                  request.provideHelp(
                      HelpRequests.HELP_ID,
                      HelpProvider.chef(MARCO),
                      "A light dinner",
                      servingMenu(servings),
                      THURSDAY_21_00))
          .as("serves %d", servings)
          .isInstanceOf(ServingsOutOfBounds.class);
      assertThat(request.helps()).isEmpty();
    }
  }

  @DisplayName(
      "Marco sends a second Menu before Lena decides on his first -> rejected with MenuAlreadyPending (rule INV-34, INVALID_STATE), only the first Menu kept -- B1-S02 US-CA-01b INV-34 R7.E8 (step 3 r38) O-12")
  @Test
  void oneMenuPendingPerChef() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "A light dinner",
        servingMenu(4),
        THURSDAY_21_00);

    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.OTHER_HELP_ID,
                    HelpProvider.chef(MARCO),
                    "A better dinner",
                    servingMenu(4),
                    THURSDAY_21_00))
        .isInstanceOfSatisfying(
            MenuAlreadyPending.class,
            rejected -> {
              assertThat(rejected.rule()).isEqualTo("INV-34");
              assertThat(rejected.code()).isEqualTo("INVALID_STATE");
            });
    assertThat(request.helps()).extracting(Help::id).containsExactly(HelpRequests.HELP_ID);
  }

  private static MenuProposal servingMenu(int servings) {
    return new MenuProposal("A light dinner", servings, Meal.DINNER, null, STARTER_MAIN_DESSERT);
  }

  @DisplayName(
      "a MenuProposal with no course -> rejected with NoCourseProposed (rule INV-32), no help -- B1-S02 US-CA-01b INV-32")
  @Test
  void aMenuHasAtLeastOneCourse() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    MenuProposal empty = new MenuProposal("Nothing yet", 4, Meal.DINNER, null, List.of());

    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.HELP_ID,
                    HelpProvider.chef(MARCO),
                    "Not sure",
                    empty,
                    THURSDAY_21_00))
        .isInstanceOfSatisfying(
            NoCourseProposed.class, rejected -> assertThat(rejected.rule()).isEqualTo("INV-32"));
    assertThat(request.helps()).isEmpty();
  }

  @DisplayName(
      "a course without a recipe -> rejected with CourseRecipeRequired (rule INV-32: a recipe for each course), no help -- B1-S02 US-CA-01b INV-32")
  @Test
  void everyCourseHasARecipe() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    MenuProposal saladWithoutRecipe =
        new MenuProposal(
            "A fresh start",
            4,
            Meal.DINNER,
            null,
            List.of(
                new Course(1, "Green salad", null), new Course(2, "Vegetable lasagne", LASAGNE)));

    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.HELP_ID,
                    HelpProvider.chef(MARCO),
                    "Salad and lasagne",
                    saladWithoutRecipe,
                    THURSDAY_21_00))
        .isInstanceOfSatisfying(
            CourseRecipeRequired.class,
            rejected -> assertThat(rejected.rule()).isEqualTo("INV-32"));
    assertThat(request.helps()).isEmpty();
  }

  @Label(
      "for any number of courses: 1..10 are accepted, 0 is NoCourseProposed, 11 or more is TooManyCourses -- B1-S02 US-CA-01b INV-32 property")
  @Property(tries = 1000, seed = HelpRequestPropertiesTest.SEED)
  void theCourseBoundHoldsForAnyCount(@ForAll @IntRange(min = 0, max = 20) int count) {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    List<Course> courses =
        java.util.stream.IntStream.rangeClosed(1, count)
            .mapToObj(step -> new Course(step, "Course " + step, LASAGNE))
            .toList();
    MenuProposal menu = new MenuProposal("A menu", 4, Meal.DINNER, null, courses);
    ThrowingCallable answer =
        () ->
            request.provideHelp(
                HelpRequests.HELP_ID, HelpProvider.chef(MARCO), "A menu", menu, THURSDAY_21_00);

    if (count == 0) {
      assertThatThrownBy(answer).isInstanceOf(NoCourseProposed.class);
    } else if (count > 10) {
      assertThatThrownBy(answer).isInstanceOf(TooManyCourses.class);
    } else {
      assertThatCode(answer).doesNotThrowAnyException();
      assertThat(request.status()).isEqualTo(HelpRequestStatus.ANSWERED);
    }
  }

  @DisplayName(
      "Marco answers the meal-plan request with a preparation-step explanation -> rejected with AnswerDoesNotMatchRequest (rule INV-37 reading: the answer type is the request type), no help -- B1-S02 US-CA-01b INV-32")
  @Test
  void aMealPlanIsAnsweredWithAMenu() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);

    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.HELP_ID,
                    HelpProvider.chef(MARCO),
                    "Thin stream",
                    HelpRequestTest.BUTTER_IN_A_THIN_STREAM,
                    THURSDAY_21_00))
        .isInstanceOf(AnswerDoesNotMatchRequest.class);
    assertThat(request.helps()).isEmpty();
  }

  @DisplayName(
      "Lena asks Marco for a creme fraiche substitute -> nothing goes to Marco: an ingredient request naming CHEF is rejected with ChefNotAllowed (rule INV-01) -- B2-S01 US-CA-01b INV-01 INV-32 R2.E3")
  @Test
  void chefsNeverHandleSubstitutions() {
    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithIngredient(
                    HelpRequests.HELP_REQUEST_ID,
                    HelpRequests.LENA,
                    "Creme fraiche in tomato soup",
                    "The shop has none",
                    HelpRequests.TOMATO_SOUP,
                    HelpRequests.CREME_FRAICHE,
                    "creme fraiche",
                    "200 g, not available",
                    Set.of(HelpProviderType.CHEF),
                    THURSDAY_19_00))
        .isInstanceOfSatisfying(
            ChefNotAllowed.class, rejected -> assertThat(rejected.rule()).isEqualTo("INV-01"));
  }

  @DisplayName(
      "Lena accepts Marco's Menu -> CLOSED, HelpAccepted names Marco's help and CHEF -- B3-S04 US-CA-01b INV-34 R7.E1")
  @Test
  void lenaAcceptsMarcosMenu() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        THURSDAY_21_00);
    request.pullEvents();

    request.accept(HelpRequests.HELP_ID, THURSDAY_21_00);

    assertThat(request.status()).isEqualTo(HelpRequestStatus.CLOSED);
    assertThat(request.helps()).singleElement().extracting(Help::isAccepted).isEqualTo(true);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpAccepted.class,
            accepted -> {
              assertThat(accepted.helpId()).isEqualTo(HelpRequests.HELP_ID);
              assertThat(accepted.helpProviderType()).isEqualTo(HelpProviderType.CHEF);
              assertThat(accepted.helpProvider()).contains(MARCO);
            });
  }

  @DisplayName(
      "Lena never responds to Marco's Menu -> it stays ANSWERED; a time-out pass after Marco's deadline is refused with InvalidHelpRequestState (nothing expires once answered) -- B3-S06 US-CA-01b INV-34 R7.E2")
  @Test
  void anAnsweredMenuDoesNotExpire() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        THURSDAY_21_00);
    request.pullEvents();
    Clock saturday12_00 = Clock.fixed(Instant.parse("2026-12-05T11:00:00Z"), ZoneOffset.UTC);

    assertThatThrownBy(() -> request.timeOut(saturday12_00))
        .isInstanceOf(InvalidHelpRequestState.class)
        .hasMessageContaining("ANSWERED");
    assertThat(request.status()).isEqualTo(HelpRequestStatus.ANSWERED);
    assertThat(request.pullEvents()).isEmpty();
  }

  @DisplayName(
      "Lena rejects Marco's Menu Wed 18:00 (Occasion Sat 19:00) -> OPEN again, Marco may answer again until Fri 18:00 (48 h), HelpRejected with that deadline -- B3-S05 US-CA-01b INV-34 INV-35 R7.E3")
  @Test
  void aRejectionGivesMarcoFortyEightHours() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            TUESDAY_10_00);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        TUESDAY_10_00);
    request.pullEvents();

    request.reject(HelpRequests.HELP_ID, "Too much meat for her", WEDNESDAY_18_00);

    Instant friday18_00 = Instant.parse("2026-12-04T17:00:00Z");
    assertThat(request.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(request.askedProviders())
        .singleElement()
        .extracting(AskedProvider::deadline)
        .isEqualTo(friday18_00);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRejected.class,
            rejected ->
                assertThat(rejected.askedProviders())
                    .singleElement()
                    .extracting(AskedProvider::deadline)
                    .isEqualTo(friday18_00));
  }

  @DisplayName(
      "Lena rejects Marco's Menu Wed 18:00 (Occasion Sat 19:00) -> Marco answers again at Fri 18:00 -> ANSWERED with his second Menu; at Fri 18:00:01 -> AnswerTooLate -- B3-S05,B1-S02 US-CA-01b INV-34 INV-35 R7.E3 (review m-3)")
  @Test
  void marcoMayAnswerAgainUntilFriday18_00() {
    HelpRequest inTime = marcosMenuRejectedOnWednesday18_00();
    HelpRequest tooLate = marcosMenuRejectedOnWednesday18_00();
    HelpId secondMenu = new HelpId(UUID.fromString("01a1db25-0a00-7000-8000-00000000c0e1"));
    MenuProposal lighter =
        new MenuProposal("No meat this time", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT);

    inTime.provideHelp(
        secondMenu,
        HelpProvider.chef(MARCO),
        "A lighter Italian evening",
        lighter,
        Clock.fixed(Instant.parse("2026-12-04T17:00:00Z"), ZoneOffset.UTC));

    assertThat(inTime.status()).isEqualTo(HelpRequestStatus.ANSWERED);
    assertThat(inTime.helps()).extracting(Help::id).contains(secondMenu);
    assertThatThrownBy(
            () ->
                tooLate.provideHelp(
                    secondMenu,
                    HelpProvider.chef(MARCO),
                    "A lighter Italian evening",
                    lighter,
                    Clock.fixed(Instant.parse("2026-12-04T17:00:01Z"), ZoneOffset.UTC)))
        .isInstanceOf(AnswerTooLate.class);
  }

  /** Lena asks Marco Tue 10:00, he answers at once, she rejects his Menu Wed 18:00. */
  private static HelpRequest marcosMenuRejectedOnWednesday18_00() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            TUESDAY_10_00);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        TUESDAY_10_00);
    request.reject(HelpRequests.HELP_ID, "Too much meat for her", WEDNESDAY_18_00);
    return request;
  }

  @DisplayName(
      "Occasion Sat 19:00: Lena rejects exactly at Fri 19:00 (24 h before) -> CANCELLED with NO_TIME_LEFT; at Fri 18:59:59 -> OPEN, Marco's new deadline Fri 19:00 -- B3-S05 US-CA-01b,US-CA-01c INV-35 R7.E6 R8.E7 boundary (review m-5)")
  @Test
  void theNoTimeLeftBoundaryIsTwentyFourHoursBeforeTheOccasion() {
    Instant friday19_00 = Instant.parse("2026-12-04T18:00:00Z");
    HelpRequest atTheBound = marcosMenuAnsweredOnTuesday10_00();
    HelpRequest aSecondBefore = marcosMenuAnsweredOnTuesday10_00();

    atTheBound.reject(
        HelpRequests.HELP_ID, "Too much meat for her", Clock.fixed(friday19_00, ZoneOffset.UTC));
    aSecondBefore.reject(
        HelpRequests.HELP_ID,
        "Too much meat for her",
        Clock.fixed(friday19_00.minusSeconds(1), ZoneOffset.UTC));

    assertThat(atTheBound.status()).isEqualTo(HelpRequestStatus.CANCELLED);
    assertThat(aSecondBefore.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(aSecondBefore.askedProviders())
        .singleElement()
        .extracting(AskedProvider::deadline)
        .isEqualTo(friday19_00);
  }

  /** Lena asks Marco Tue 10:00 and he answers at once. */
  private static HelpRequest marcosMenuAnsweredOnTuesday10_00() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            TUESDAY_10_00);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        TUESDAY_10_00);
    return request;
  }

  /** Tuesday 1 December 2026, 10:00 in Berlin (CET). */
  static final Clock TUESDAY_10_00 =
      Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneOffset.UTC);

  /** Wednesday 2 December 2026, 18:00 in Berlin (CET). */
  static final Clock WEDNESDAY_18_00 =
      Clock.fixed(Instant.parse("2026-12-02T17:00:00Z"), ZoneOffset.UTC);

  @DisplayName(
      "Lena rejects Fri 21:00, Occasion Sat 19:00 -> the request is CANCELLED, no time left before the Occasion; HelpRejected, then HelpRequestCancelled with reason NO_TIME_LEFT (Lena told) -- B3-S05 US-CA-01b INV-35 R7.E6")
  @Test
  void aRejectionWithNoTimeLeftCancels() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            TUESDAY_10_00);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        TUESDAY_10_00);
    request.pullEvents();
    Clock friday21_00 = Clock.fixed(Instant.parse("2026-12-04T20:00:00Z"), ZoneOffset.UTC);

    request.reject(HelpRequests.HELP_ID, "Too much meat for her", friday21_00);

    assertThat(request.status()).isEqualTo(HelpRequestStatus.CANCELLED);
    List<HelpRequestEvent> events = request.pullEvents();
    assertThat(events).hasSize(2).first().isInstanceOf(HelpRejected.class);
    assertThat(events.get(1))
        .isInstanceOfSatisfying(
            HelpRequestCancelled.class,
            cancelled -> {
              assertThat(cancelled.reason()).isEqualTo(CancellationReason.NO_TIME_LEFT);
              assertThat(cancelled.helpRequestStatus()).isEqualTo(HelpRequestStatus.CANCELLED);
            });
  }

  @DisplayName(
      "Lena rejects Fri 21:00, Occasion Sat 19:00 -> nobody is asked again: Marco's side stays as it was (ANSWERED, his old deadline) in the request and in HelpRejected, no deadline already past -- B3-S05 US-CA-01b INV-35 R7.E6 (review m-7)")
  @Test
  void aRejectionWithNoTimeLeftAsksNobodyAgain() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            TUESDAY_10_00);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        TUESDAY_10_00);
    request.pullEvents();
    List<AskedProvider> answered = request.askedProviders();
    Clock friday21_00 = Clock.fixed(Instant.parse("2026-12-04T20:00:00Z"), ZoneOffset.UTC);

    request.reject(HelpRequests.HELP_ID, "Too much meat for her", friday21_00);

    assertThat(answered).extracting(AskedProvider::state).containsExactly(ProviderState.ANSWERED);
    assertThat(request.askedProviders()).isEqualTo(answered);
    assertThat(request.pullEvents().get(0))
        .isInstanceOfSatisfying(
            HelpRejected.class,
            rejected -> assertThat(rejected.askedProviders()).isEqualTo(answered));
  }

  @DisplayName(
      "Lena cancels before any answer -> CANCELLED (withdrawn), HelpRequestCancelled with reason COOK names Marco (Marco told) -- B3-S03 US-CA-01b INV-34 R7.E7")
  @Test
  void lenaCancelsBeforeAnyAnswer() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);
    request.pullEvents();

    request.cancel(Optional.empty(), THURSDAY_21_00);

    assertThat(request.status()).isEqualTo(HelpRequestStatus.CANCELLED);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRequestCancelled.class,
            cancelled -> {
              assertThat(cancelled.reason()).isEqualTo(CancellationReason.COOK);
              assertThat(cancelled.askedProviders())
                  .singleElement()
                  .extracting(AskedProvider::providerType, AskedProvider::provider)
                  .containsExactly(HelpProviderType.CHEF, Optional.of(MARCO));
            });
  }

  // US-CA-01c — Deadlines and resets (B3-S06, B3-S05)

  @DisplayName(
      "asked Mon 18:00, Occasion Sat 19:00 -> Marco's deadline Wed 18:00 (48 h comes first) -- B1-S01 US-CA-01c INV-35 R8.E1")
  @Test
  void firstDeadlineIsFortyEightHours() {
    Clock monday18_00 = Clock.fixed(Instant.parse("2026-11-30T17:00:00Z"), ZoneOffset.UTC);

    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            monday18_00);

    Instant wednesday18_00 = Instant.parse("2026-12-02T17:00:00Z");
    assertThat(request.askedProviders())
        .singleElement()
        .extracting(AskedProvider::deadline)
        .isEqualTo(wednesday18_00);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRequested.class,
            requested ->
                assertThat(requested.askedProviders())
                    .singleElement()
                    .extracting(AskedProvider::deadline)
                    .isEqualTo(wednesday18_00));
  }

  @DisplayName(
      "asked Thu 10:00, Occasion Sat 19:00 -> Marco's deadline Fri 19:00 (24 h before the Occasion comes first) -- B1-S01 US-CA-01c INV-35 R8.E2")
  @Test
  void firstDeadlineIsTwentyFourHoursBeforeTheOccasion() {
    Clock thursday10_00 = Clock.fixed(Instant.parse("2026-12-03T09:00:00Z"), ZoneOffset.UTC);

    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            thursday10_00);

    Instant friday19_00 = Instant.parse("2026-12-04T18:00:00Z");
    assertThat(request.askedProviders())
        .singleElement()
        .extracting(AskedProvider::deadline)
        .isEqualTo(friday19_00);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRequested.class,
            requested ->
                assertThat(requested.askedProviders())
                    .singleElement()
                    .extracting(AskedProvider::deadline)
                    .isEqualTo(friday19_00));
  }

  @Label(
      "for any asking time at least 48 h before the Occasion: the first deadline is min(asked + 48 h, Occasion - 24 h) -- B1-S01 US-CA-01c INV-35 property")
  @Property(tries = 1000, seed = HelpRequestPropertiesTest.SEED)
  void theFirstDeadlineHoldsForAnyTimes(
      @ForAll @LongRange(min = 1_577_836_800_000L, max = 2_208_988_800_000L) long askedAtMillis,
      @ForAll @LongRange(min = 48 * 60, max = 96 * 60) long minutesToTheOccasion) {
    Instant askedAt = Instant.ofEpochMilli(askedAtMillis);
    Instant occasionAt = askedAt.plus(Duration.ofMinutes(minutesToTheOccasion));
    Occasion occasion =
        new Occasion("Dinner", occasionAt.atOffset(ZoneOffset.UTC), 4, List.of(), null, null);

    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu",
            "For four",
            occasion,
            MARCO,
            Optional.empty(),
            Clock.fixed(askedAt, ZoneOffset.UTC));

    Instant fortyEightHours = askedAt.plus(Duration.ofHours(48));
    Instant dayBefore = occasionAt.minus(Duration.ofHours(24));
    assertThat(request.askedProviders())
        .singleElement()
        .extracting(AskedProvider::deadline)
        .isEqualTo(fortyEightHours.isBefore(dayBefore) ? fortyEightHours : dayBefore);
  }

  @DisplayName(
      "Marco silent until after Wed 18:00 -> the time-out pass cancels the request, HelpRequestTimedOut names CHEF, suggests nobody (naming another Chef is planned with INV-30) -- B3-S06 US-CA-01c INV-35 R8.E3")
  @Test
  void marcoSilentTimesOut() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            Clock.fixed(Instant.parse("2026-11-30T17:00:00Z"), ZoneOffset.UTC));
    request.pullEvents();

    request.timeOut(Clock.fixed(Instant.parse("2026-12-02T17:00:01Z"), ZoneOffset.UTC));

    assertThat(request.status()).isEqualTo(HelpRequestStatus.CANCELLED);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRequestTimedOut.class,
            timedOut -> {
              assertThat(timedOut.timedOutProviders()).containsExactly(HelpProviderType.CHEF);
              assertThat(timedOut.suggestedProviders()).isEmpty();
            });
  }

  @DisplayName(
      "Marco answers Wed 17:58 (deadline Wed 18:00) -> the answer counts, ANSWERED; at Wed 18:00:01 it would be AnswerTooLate -- B1-S02 US-CA-01c INV-35 R8.E6")
  @Test
  void marcoAnswersJustInTime() {
    HelpRequest inTime = lenaAsksMarcoOnMonday18_00();
    HelpRequest tooLate = lenaAsksMarcoOnMonday18_00();
    MenuProposal menu =
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT);

    inTime.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        menu,
        Clock.fixed(Instant.parse("2026-12-02T16:58:00Z"), ZoneOffset.UTC));

    assertThat(inTime.status()).isEqualTo(HelpRequestStatus.ANSWERED);
    assertThatThrownBy(
            () ->
                tooLate.provideHelp(
                    HelpRequests.HELP_ID,
                    HelpProvider.chef(MARCO),
                    "An Italian evening",
                    menu,
                    Clock.fixed(Instant.parse("2026-12-02T17:00:01Z"), ZoneOffset.UTC)))
        .isInstanceOf(AnswerTooLate.class);
  }

  /** Lena asks Marco on Monday 30 November 2026, 18:00 CET: his deadline is Wed 18:00. */
  private static HelpRequest lenaAsksMarcoOnMonday18_00() {
    return HelpRequest.requestHelpWithMealPlan(
        HelpRequests.HELP_REQUEST_ID,
        HelpRequests.LENA,
        true,
        "Menu for my mother-in-law",
        "She is vegetarian and loves Italian food",
        MOTHER_IN_LAW_VISITING,
        MARCO,
        Optional.empty(),
        Clock.fixed(Instant.parse("2026-11-30T17:00:00Z"), ZoneOffset.UTC));
  }

  @DisplayName(
      "Lena rejects Marco's Menu Thu 20:00, Occasion Sat 19:00 -> Marco's new deadline Fri 19:00 (capped at 24 h before), not Sat 20:00 -- B3-S05 US-CA-01c INV-35 R8.E7")
  @Test
  void aResetIsCappedBeforeTheOccasion() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            TUESDAY_10_00);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        TUESDAY_10_00);
    request.pullEvents();
    Clock thursday20_00 = Clock.fixed(Instant.parse("2026-12-03T19:00:00Z"), ZoneOffset.UTC);

    request.reject(HelpRequests.HELP_ID, "Too much meat for her", thursday20_00);

    Instant friday19_00 = Instant.parse("2026-12-04T18:00:00Z");
    assertThat(request.askedProviders())
        .singleElement()
        .extracting(AskedProvider::deadline)
        .isEqualTo(friday19_00);
    assertThat(request.pullEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRejected.class,
            rejected ->
                assertThat(rejected.askedProviders())
                    .singleElement()
                    .extracting(AskedProvider::deadline)
                    .isEqualTo(friday19_00));
  }

  @Label(
      "for any rejection time: the new deadline is min(rejected + 48 h, Occasion - 24 h) while that is later than the rejection, otherwise the request is CANCELLED with reason NO_TIME_LEFT -- B3-S05 US-CA-01c INV-35 property")
  @Property(tries = 1000, seed = HelpRequestPropertiesTest.SEED)
  void theResetRuleHoldsForAnyTimes(
      @ForAll @LongRange(min = 1_577_836_800_000L, max = 2_208_988_800_000L) long askedAtMillis,
      @ForAll @LongRange(min = 48 * 60, max = 96 * 60) long minutesToTheOccasion,
      @ForAll @LongRange(min = 0, max = 96 * 60) long minutesToTheRejection) {
    Instant askedAt = Instant.ofEpochMilli(askedAtMillis);
    Instant occasionAt = askedAt.plus(Duration.ofMinutes(minutesToTheOccasion));
    Instant rejectedAt = askedAt.plus(Duration.ofMinutes(minutesToTheRejection));
    Occasion occasion =
        new Occasion("Dinner", occasionAt.atOffset(ZoneOffset.UTC), 4, List.of(), null, null);
    Clock asked = Clock.fixed(askedAt, ZoneOffset.UTC);
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            true,
            "Menu",
            "For four",
            occasion,
            MARCO,
            Optional.empty(),
            asked);
    request.provideHelp(
        HelpRequests.HELP_ID,
        HelpProvider.chef(MARCO),
        "A menu",
        new MenuProposal("Cook ahead", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
        asked);
    request.pullEvents();

    request.reject(HelpRequests.HELP_ID, "Not this", Clock.fixed(rejectedAt, ZoneOffset.UTC));

    Instant fortyEightHours = rejectedAt.plus(Duration.ofHours(48));
    Instant dayBefore = occasionAt.minus(Duration.ofHours(24));
    Instant newDeadline = fortyEightHours.isBefore(dayBefore) ? fortyEightHours : dayBefore;
    if (newDeadline.isAfter(rejectedAt)) {
      assertThat(request.status()).isEqualTo(HelpRequestStatus.OPEN);
      assertThat(request.askedProviders())
          .singleElement()
          .extracting(AskedProvider::deadline)
          .isEqualTo(newDeadline);
    } else {
      assertThat(request.status()).isEqualTo(HelpRequestStatus.CANCELLED);
      assertThat(request.pullEvents())
          .last()
          .isInstanceOfSatisfying(
              HelpRequestCancelled.class,
              cancelled ->
                  assertThat(cancelled.reason()).isEqualTo(CancellationReason.NO_TIME_LEFT));
    }
  }

  // INV-40 — texts are not blank (meal plan)

  @DisplayName(
      "a meal-plan request with the title \"   \" -> rejected with TextRequired (MISSING_FIELD, rule INV-40) naming the title, no request -- B1-S01 US-CA-01a INV-40")
  @Test
  void aMealPlanTitleIsNotBlank() {
    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithMealPlan(
                    HelpRequests.HELP_REQUEST_ID,
                    HelpRequests.LENA,
                    true,
                    "   ",
                    "She is vegetarian and loves Italian food",
                    MOTHER_IN_LAW_VISITING,
                    MARCO,
                    Optional.empty(),
                    THURSDAY_19_00))
        .isInstanceOfSatisfying(
            TextRequired.class,
            rejected -> {
              assertThat(rejected.rule()).isEqualTo("INV-40");
              assertThat(rejected.code()).isEqualTo("MISSING_FIELD");
              assertThat(rejected.field()).isEqualTo("title");
            });
  }

  @DisplayName(
      "a meal-plan request with a blank description -> rejected with TextRequired (rule INV-40) naming the description -- B1-S01 US-CA-01a INV-40")
  @Test
  void aMealPlanDescriptionIsNotBlank() {
    assertThatThrownBy(
            () ->
                HelpRequest.requestHelpWithMealPlan(
                    HelpRequests.HELP_REQUEST_ID,
                    HelpRequests.LENA,
                    true,
                    "Menu for my mother-in-law",
                    "  ",
                    MOTHER_IN_LAW_VISITING,
                    MARCO,
                    Optional.empty(),
                    THURSDAY_19_00))
        .isInstanceOfSatisfying(
            TextRequired.class,
            rejected -> {
              assertThat(rejected.rule()).isEqualTo("INV-40");
              assertThat(rejected.field()).isEqualTo("description");
            });
  }

  @DisplayName(
      "Marco's MenuProposal with the note \"  \" -> rejected with TextRequired (rule INV-40) naming the note, no help -- B1-S02 US-CA-01b INV-40")
  @Test
  void aMenuNoteIsNotBlank() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);

    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.HELP_ID,
                    HelpProvider.chef(MARCO),
                    "An Italian evening",
                    new MenuProposal("  ", 4, Meal.DINNER, null, STARTER_MAIN_DESSERT),
                    THURSDAY_21_00))
        .isInstanceOfSatisfying(
            TextRequired.class,
            rejected -> {
              assertThat(rejected.rule()).isEqualTo("INV-40");
              assertThat(rejected.field()).isEqualTo("note");
            });
    assertThat(request.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(request.helps()).isEmpty();
  }

  @DisplayName(
      "Marco's answer with a blank answer title -> rejected with TextRequired (rule INV-40) naming the answer title, no help -- B1-S02 US-CA-01b INV-40")
  @Test
  void anAnswerTitleIsNotBlank() {
    HelpRequest request = lenaAsksMarco(MOTHER_IN_LAW_VISITING);

    assertThatThrownBy(
            () ->
                request.provideHelp(
                    HelpRequests.HELP_ID,
                    HelpProvider.chef(MARCO),
                    "  ",
                    new MenuProposal(
                        "Prepare the soup the day before",
                        4,
                        Meal.DINNER,
                        null,
                        STARTER_MAIN_DESSERT),
                    THURSDAY_21_00))
        .isInstanceOfSatisfying(
            TextRequired.class,
            rejected -> {
              assertThat(rejected.rule()).isEqualTo("INV-40");
              assertThat(rejected.field()).isEqualTo("answerTitle");
            });
    assertThat(request.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(request.helps()).isEmpty();
  }

  // Reconstitution

  @DisplayName(
      "a stored meal-plan request is rebuilt with its Occasion, chef and reviewOf link, raising no events and running no guards (an Occasion now closer than 48 h is still rebuilt) -- B1-S01 US-CA-01a INV-27 reconstitution")
  @Test
  void aStoredMealPlanRequestIsRebuilt() {
    URI grandmasMenu =
        URI.create(
            "https://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df");
    // stored on Thursday 19:00; the Occasion on Saturday 19:00 is now less than 48 h away
    AskedProvider marcosSide =
        new AskedProvider(
            HelpProviderType.CHEF,
            Optional.of(MARCO),
            Instant.parse("2026-12-04T18:00:00Z"),
            ProviderState.ASKED);

    HelpRequest request =
        HelpRequest.reconstitute(
            HelpRequests.HELP_REQUEST_ID,
            HelpRequests.LENA,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            HelpType.MENU_PROPOSAL,
            null,
            null,
            null,
            null,
            null,
            List.of(),
            List.of(marcosSide),
            HelpRequestStatus.OPEN,
            List.of(),
            List.of(),
            MARCO,
            MOTHER_IN_LAW_VISITING,
            Optional.of(grandmasMenu),
            3);

    assertThat(request.chef()).isEqualTo(MARCO);
    assertThat(request.occasion()).isEqualTo(MOTHER_IN_LAW_VISITING);
    assertThat(request.reviewOf()).contains(grandmasMenu);
    assertThat(request.askedProviders()).containsExactly(marcosSide);
    assertThat(request.version()).isEqualTo(3);
    assertThat(request.pullEvents()).isEmpty();
  }
}
