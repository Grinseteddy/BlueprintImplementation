package org.larder.cookingassistance.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.larder.cookingassistance.application.fakes.InMemoryHelpRequestRepository;
import org.larder.cookingassistance.domain.helprequest.AskedProvider;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestStatus;
import org.larder.cookingassistance.domain.helprequest.HelpRequested;
import org.larder.cookingassistance.domain.helprequest.HelpType;
import org.larder.cookingassistance.domain.helprequest.NoHelpProviderChosen;
import org.larder.cookingassistance.domain.helprequest.NotPremium;
import org.larder.cookingassistance.domain.helprequest.Occasion;
import org.larder.cookingassistance.domain.helprequest.OccasionTooClose;
import org.larder.cookingassistance.domain.helprequest.PictureLinkNotSecure;
import org.larder.cookingassistance.domain.helprequest.ProviderState;
import org.larder.cookingassistance.domain.helprequest.TextRequired;
import org.larder.cookingassistance.fixtures.HelpRequests;

/**
 * Use case Request help with a meal plan (B1-S01, US-CA-01a/b) with contract-checked fakes, a fixed
 * clock (Thu 3 Dec 19:00 CET) and a predictable id generator. Access per ADR0013: role cook; the
 * premium claim per ADR0012 (INV-28).
 */
class RequestHelpWithMealPlanTest {

  static final Actor LENA_AS_PREMIUM_COOK = new Actor(HelpRequests.LENA, Set.of(Role.COOK), true);

  final InMemoryHelpRequestRepository helpRequests = new InMemoryHelpRequestRepository();
  final RequestHelpWithMealPlan useCase =
      new RequestHelpWithMealPlan(
          helpRequests, () -> HelpRequests.HELP_REQUEST_ID.value(), HelpRequests.THURSDAY_19_00);

  static RequestHelpWithMealPlan.Command lenaAsksMarco(
      Actor actor, String title, Occasion occasion, Optional<URI> reviewOf) {
    return new RequestHelpWithMealPlan.Command(
        actor,
        title,
        "She is vegetarian and loves Italian food",
        occasion,
        HelpRequests.MARCO,
        reviewOf);
  }

  static RequestHelpWithMealPlan.Command lenaAsksMarco(Actor actor) {
    return lenaAsksMarco(
        actor, "Menu for my mother-in-law", HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty());
  }

  @DisplayName(
      "Lena (role cook, premium) asks Marco for a Menu for \"Mother-in-law visiting\", Sat 19:00, Thu 19:00 -> the id from the id generator is returned; the saved request is OPEN, MENU_PROPOSAL, Chef Marco, the Occasion, Marco asked by name until Fri 19:00 -- B1-S01 US-CA-01a cmd Request help with a meal plan R1.E1")
  @Test
  void lenaAsksMarcoForAMenu() {
    HelpRequestId id = useCase.execute(lenaAsksMarco(LENA_AS_PREMIUM_COOK));

    assertThat(id).isEqualTo(HelpRequests.HELP_REQUEST_ID);
    assertThat(helpRequests.findById(id))
        .hasValueSatisfying(
            saved -> {
              assertThat(saved.status()).isEqualTo(HelpRequestStatus.OPEN);
              assertThat(saved.type()).isEqualTo(HelpType.MENU_PROPOSAL);
              assertThat(saved.chef()).isEqualTo(HelpRequests.MARCO);
              assertThat(saved.occasion()).isEqualTo(HelpRequests.MOTHER_IN_LAW_VISITING);
              assertThat(saved.askedProviders())
                  .containsExactly(
                      new AskedProvider(
                          HelpProviderType.CHEF,
                          Optional.of(HelpRequests.MARCO),
                          Instant.parse("2026-12-04T18:00:00Z"),
                          ProviderState.ASKED));
            });
  }

  @DisplayName(
      "the HelpRequested event with the Occasion and Marco is saved with the request -- B1-S01 US-CA-01a evt HelpRequested")
  @Test
  void helpRequestedIsSavedWithTheRequest() {
    useCase.execute(lenaAsksMarco(LENA_AS_PREMIUM_COOK));

    assertThat(helpRequests.recordedEvents())
        .singleElement()
        .isInstanceOfSatisfying(
            HelpRequested.class,
            event -> {
              assertThat(event.occasion()).isEqualTo(HelpRequests.MOTHER_IN_LAW_VISITING);
              assertThat(event.chef()).isEqualTo(HelpRequests.MARCO);
            });
  }

  @DisplayName(
      "Lena asks Marco to review Grandma's Menu \"Lasagne and salad\" -> the saved request keeps the reviewOf link -- B1-S01 US-CA-01b INV-33 R6.E1")
  @Test
  void theReviewOfLinkIsSaved() {
    URI grandmasMenu =
        URI.create(
            "https://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df");

    useCase.execute(
        lenaAsksMarco(
            LENA_AS_PREMIUM_COOK,
            "Please review Grandma's Menu",
            HelpRequests.MOTHER_IN_LAW_VISITING,
            Optional.of(grandmasMenu)));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(saved -> assertThat(saved.reviewOf()).contains(grandmasMenu));
  }

  @DisplayName(
      "Tom, a cook on the free plan (premium false) -> NotPremium passes through unchanged (rule INV-28), nothing saved -- B1-S01 US-CA-01a INV-28 ADR0012")
  @Test
  void aCookOnTheFreePlanIsRejected() {
    Actor tomOnTheFreePlan =
        new Actor(
            new CookId(UUID.fromString("0b2c4d6e-8f10-4a12-9c14-1e3f5a7b9d02")),
            Set.of(Role.COOK),
            false);

    assertThatThrownBy(() -> useCase.execute(lenaAsksMarco(tomOnTheFreePlan)))
        .isInstanceOfSatisfying(
            NotPremium.class, rejection -> assertThat(rejection.rule()).isEqualTo("INV-28"));
    assertNothingSaved();
  }

  private void assertNothingSaved() {
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
    assertThat(helpRequests.recordedEvents()).isEmpty();
  }

  @DisplayName(
      "an Occasion tomorrow at 18:00 -> OccasionTooClose passes through unchanged (rule INV-31), nothing saved -- B1-S01 US-CA-01a INV-31")
  @Test
  void anOccasionTooCloseIsRejected() {
    Occasion tomorrow18_00 =
        new Occasion(
            "Dinner with friends",
            OffsetDateTime.parse("2026-12-04T18:00:00+01:00"),
            4,
            List.of(),
            null,
            null);

    assertThatThrownBy(
            () ->
                useCase.execute(
                    lenaAsksMarco(
                        LENA_AS_PREMIUM_COOK,
                        "Menu for my friends",
                        tomorrow18_00,
                        Optional.empty())))
        .isInstanceOfSatisfying(
            OccasionTooClose.class, rejection -> assertThat(rejection.rule()).isEqualTo("INV-31"));
    assertNothingSaved();
  }

  @DisplayName(
      "no Chef picked -> NoHelpProviderChosen passes through unchanged (rule INV-01), nothing saved -- B1-S01 US-CA-01a INV-29")
  @Test
  void noChefPickedIsRejected() {
    RequestHelpWithMealPlan.Command noChef =
        new RequestHelpWithMealPlan.Command(
            LENA_AS_PREMIUM_COOK,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            HelpRequests.MOTHER_IN_LAW_VISITING,
            null,
            Optional.empty());

    assertThatThrownBy(() -> useCase.execute(noChef))
        .isInstanceOfSatisfying(
            NoHelpProviderChosen.class,
            rejection -> assertThat(rejection.rule()).isEqualTo("INV-01"));
    assertNothingSaved();
  }

  @DisplayName(
      "a blank title -> TextRequired passes through unchanged (rule INV-40, field title), nothing saved -- B1-S01 US-CA-01a INV-40")
  @Test
  void aBlankTitleIsRejected() {
    assertThatThrownBy(
            () ->
                useCase.execute(
                    lenaAsksMarco(
                        LENA_AS_PREMIUM_COOK,
                        "   ",
                        HelpRequests.MOTHER_IN_LAW_VISITING,
                        Optional.empty())))
        .isInstanceOfSatisfying(
            TextRequired.class,
            rejection -> {
              assertThat(rejection.rule()).isEqualTo("INV-40");
              assertThat(rejection.field()).isEqualTo("title");
            });
    assertNothingSaved();
  }

  @DisplayName(
      "a reviewOf link over http -> PictureLinkNotSecure passes through unchanged (rule INV-38), nothing saved -- B1-S01 US-CA-01b INV-33 SEC-07")
  @Test
  void anInsecureReviewOfLinkIsRejected() {
    URI overHttp =
        URI.create(
            "http://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df");

    assertThatThrownBy(
            () ->
                useCase.execute(
                    lenaAsksMarco(
                        LENA_AS_PREMIUM_COOK,
                        "Please review Grandma's Menu",
                        HelpRequests.MOTHER_IN_LAW_VISITING,
                        Optional.of(overHttp))))
        .isInstanceOfSatisfying(
            PictureLinkNotSecure.class,
            rejection -> assertThat(rejection.rule()).isEqualTo("INV-38"));
    assertNothingSaved();
  }

  @DisplayName(
      "an actor without role cook (only chef) -> NotAuthorized, nothing saved -- B1-S01 US-CA-01a ADR0013")
  @Test
  void anActorWithoutRoleCookIsRefused() {
    Actor lenaAsChefOnly = new Actor(HelpRequests.LENA, Set.of(Role.CHEF), true);

    assertThatThrownBy(() -> useCase.execute(lenaAsksMarco(lenaAsChefOnly)))
        .isInstanceOf(NotAuthorized.class);
    assertNothingSaved();
  }
}
