package org.larder.cookingassistance.fixtures;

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
import org.larder.cookingassistance.domain.helprequest.CatastropheMitigation;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.Course;
import org.larder.cookingassistance.domain.helprequest.HelpId;
import org.larder.cookingassistance.domain.helprequest.HelpProvider;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HowToStepId;
import org.larder.cookingassistance.domain.helprequest.IngredientId;
import org.larder.cookingassistance.domain.helprequest.Meal;
import org.larder.cookingassistance.domain.helprequest.MenuProposal;
import org.larder.cookingassistance.domain.helprequest.Occasion;
import org.larder.cookingassistance.domain.helprequest.PreparationStepExplanation;
import org.larder.cookingassistance.domain.helprequest.RecipeId;
import org.larder.cookingassistance.domain.helprequest.Substitute;
import org.larder.cookingassistance.domain.helprequest.SubstituteIngredient;
import org.larder.cookingassistance.domain.helprequest.Substitutes;
import org.larder.cookingassistance.domain.helprequest.Unit;

/**
 * Help Requests built through the domain's public commands, shared by contract and integration
 * tests.
 */
public final class HelpRequests {

  public static final HelpRequestId HELP_REQUEST_ID =
      new HelpRequestId(UUID.fromString("23a8eeed-35f6-460b-892e-7bb458a8fded"));
  public static final CookId LENA =
      new CookId(UUID.fromString("f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074"));
  public static final RecipeId HOLLANDAISE =
      new RecipeId(UUID.fromString("7cf09822-77a1-46bb-812f-b7852bca0913"));
  public static final HowToStepId STEP_4 =
      new HowToStepId(UUID.fromString("65610dee-fb83-4341-a730-26a4a99a621a"));

  public static final RecipeId TOMATO_SOUP =
      new RecipeId(UUID.fromString("3f0a6c1e-2b7d-4d9a-9c41-6a1f0e7b2c10"));
  public static final IngredientId CREME_FRAICHE =
      new IngredientId(UUID.fromString("8956b2e5-8d0c-470e-ae9c-6071bd7c5b0d"));

  /** Monday 18:00 CET. */
  public static final Clock MONDAY_18_00 =
      Clock.fixed(Instant.parse("2026-11-09T17:00:00Z"), ZoneOffset.UTC);

  /** Friday 18:00 CET. */
  public static final Clock FRIDAY_18_00 =
      Clock.fixed(Instant.parse("2026-11-06T17:00:00Z"), ZoneOffset.UTC);

  public static final HelpId HELP_ID =
      new HelpId(UUID.fromString("a9caf90d-00b4-4a66-8184-7d02152e8d6a"));

  /** Friday 18:10 CET. */
  public static final Clock FRIDAY_18_10 =
      Clock.fixed(Instant.parse("2026-11-06T17:10:00Z"), ZoneOffset.UTC);

  public static final PreparationStepExplanation BUTTER_WITH_THREE_PHOTOS =
      new PreparationStepExplanation(
          HOLLANDAISE,
          STEP_4,
          "Add the butter in a thin stream",
          List.of(
              URI.create("https://larder.org/media/images/photo-1"),
              URI.create("https://larder.org/media/images/photo-2"),
              URI.create("https://larder.org/media/images/photo-3")));

  public static final HelpId OTHER_HELP_ID =
      new HelpId(UUID.fromString("1e7c2a90-3a5b-4b1d-8f0e-7c2d9b1a4e22"));

  /** Jonas, a Community member. */
  public static final CookId JONAS =
      new CookId(UUID.fromString("39a7aed5-2e50-48c8-8aa6-f3afa9f03f74"));

  /** Mia, a Community member. */
  public static final CookId MIA =
      new CookId(UUID.fromString("4c5d6e7f-8a9b-4c0d-9e1f-2a3b4c5d6e70"));

  private HelpRequests() {}

  /** A Community member explains step 4 on Friday 18:10. */
  public static void communityMemberExplainsStep4(
      HelpRequest request, HelpId helpId, CookId member) {
    request.provideHelp(
        helpId,
        HelpProvider.community(member),
        "Warm the bowl",
        BUTTER_WITH_THREE_PHOTOS,
        FRIDAY_18_10);
  }

  /** Grandma Avatar explains step 4 with three photos on Friday 18:10. */
  public static void grandmaExplainsStep4(HelpRequest request) {
    request.provideHelp(
        HELP_ID,
        HelpProvider.grandmaAvatar(),
        "Butter in a thin stream",
        BUTTER_WITH_THREE_PHOTOS,
        FRIDAY_18_10);
  }

  /** Lena asks the given providers about step 4 of her Hollandaise on Friday 18:00. */
  public static HelpRequest lenaAsksAboutStep4(HelpProviderType... providers) {
    return HelpRequest.requestHelpWithPreparationStep(
        HELP_REQUEST_ID,
        LENA,
        "How do I keep the sauce from splitting?",
        "Step 4 of my Hollandaise keeps splitting",
        HOLLANDAISE,
        STEP_4,
        Set.of(providers),
        FRIDAY_18_00);
  }

  /** Lena asks for a substitute for creme fraiche in tomato soup, Monday 18:00 CET. */
  public static HelpRequest lenaAsksForASubstitute(HelpProviderType... providers) {
    return HelpRequest.requestHelpWithIngredient(
        HELP_REQUEST_ID,
        LENA,
        "Creme fraiche in tomato soup",
        "The shop has none",
        TOMATO_SOUP,
        CREME_FRAICHE,
        "creme fraiche",
        "200 g, not available",
        Set.of(providers),
        MONDAY_18_00);
  }

  /** Grandma Avatar proposes the given substitutes for the creme fraiche, Monday 19:00 CET. */
  public static void grandmaProposes(HelpRequest request, Substitute... substitutes) {
    request.provideHelp(
        HELP_ID,
        HelpProvider.grandmaAvatar(),
        "Grandma's ideas",
        new Substitutes(TOMATO_SOUP, List.of(substitutes)),
        Clock.offset(MONDAY_18_00, Duration.ofHours(1)));
  }

  /** The given amount in grams of one ingredient, in place of the creme fraiche. */
  public static Substitute gramsOf(String name, String grams) {
    return new Substitute(
        CREME_FRAICHE, List.of(new SubstituteIngredient(name, new BigDecimal(grams), Unit.GRAM)));
  }

  /** Lena's roast chicken (US-CA-04). */
  public static final RecipeId ROAST_CHICKEN =
      new RecipeId(UUID.fromString("5b6c7d8e-9f0a-4b1c-8d2e-3f4a5b6c7d8e"));

  /** Saturday 18:40 CET (US-CA-04 R1.E1). */
  public static final Clock SATURDAY_18_40 =
      Clock.fixed(Instant.parse("2026-11-14T17:40:00Z"), ZoneOffset.UTC);

  /** Two photos of the burnt roast chicken. */
  public static final List<URI> BURNT_CHICKEN_PHOTOS =
      List.of(
          URI.create("https://img.larder.example/burnt-chicken-1.jpg"),
          URI.create("https://img.larder.example/burnt-chicken-2.jpg"));

  /** Lena asks the given providers about her burnt roast chicken, Saturday 18:40 CET. */
  public static HelpRequest lenaAsksAboutBurntChicken(
      Optional<RecipeId> recipe, List<URI> pictures, HelpProviderType... providers) {
    return HelpRequest.requestHelpWithCatastrophe(
        HELP_REQUEST_ID,
        LENA,
        "My roast chicken is burnt",
        "The skin is black on one side",
        recipe,
        pictures,
        Set.of(providers),
        SATURDAY_18_40);
  }

  /** Grandma Avatar's mitigation for the burnt chicken, Saturday 18:44 CET; recipe may be null. */
  public static void grandmaMitigates(HelpRequest request, RecipeId recipe) {
    request.provideHelp(
        HELP_ID,
        HelpProvider.grandmaAvatar(),
        "Save the chicken",
        new CatastropheMitigation(
            recipe,
            "Cut off the black skin and serve it with a sauce",
            List.of(
                URI.create("https://img.larder.example/cut-skin.jpg"),
                URI.create("https://img.larder.example/sauce.jpg"))),
        Clock.offset(SATURDAY_18_40, Duration.ofMinutes(4)));
  }

  // increment 4: meal plans (B1-S01, B1-S02, US-CA-01a/b)

  /** Chef Marco, picked by name; his own id, not a Community member's (step 9, user 2026-12-07). */
  public static final CookId MARCO =
      new CookId(UUID.fromString("5d1c9e2a-7b3f-4c8d-9e0a-1b2c3d4e5f60"));

  /** Thursday 3 December 2026, 19:00 CET. */
  public static final Clock THURSDAY_19_00 =
      Clock.fixed(Instant.parse("2026-12-03T18:00:00Z"), ZoneOffset.UTC);

  /** "Mother-in-law visiting", Saturday 5 December 2026, 19:00 CET, 4 guests, vegetarian, 60. */
  public static final Occasion MOTHER_IN_LAW_VISITING =
      new Occasion(
          "Mother-in-law visiting",
          OffsetDateTime.parse("2026-12-05T19:00:00+01:00"),
          4,
          List.of("vegetarian"),
          new BigDecimal("60"),
          null);

  /** Premium Lena asks Chef Marco for a Menu, Thursday 19:00 CET. */
  public static HelpRequest lenaAsksMarcoForAMenu(Occasion occasion, Optional<URI> reviewOf) {
    return HelpRequest.requestHelpWithMealPlan(
        HELP_REQUEST_ID,
        LENA,
        true,
        "Menu for my mother-in-law",
        "She is vegetarian and loves Italian food",
        occasion,
        MARCO,
        reviewOf,
        THURSDAY_19_00);
  }

  /** Chef Marco proposes a Menu, Thursday 21:00 CET. */
  public static void marcoProposes(HelpRequest request, MenuProposal menu) {
    request.provideHelp(
        HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        menu,
        Clock.offset(THURSDAY_19_00, Duration.ofHours(2)));
  }

  /** Tuesday 1 December 2026, 10:00 CET. */
  public static final Clock TUESDAY_10_00 =
      Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneOffset.UTC);

  /** Lena asks Marco on Tuesday 10:00 for Saturday 19:00; Marco answers at once. */
  public static HelpRequest lenaAsksMarcoTuesdayAndHeAnswers() {
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            HELP_REQUEST_ID,
            LENA,
            true,
            "Menu for my mother-in-law",
            "She is vegetarian and loves Italian food",
            MOTHER_IN_LAW_VISITING,
            MARCO,
            Optional.empty(),
            TUESDAY_10_00);
    request.provideHelp(
        HELP_ID,
        HelpProvider.chef(MARCO),
        "An Italian evening",
        new MenuProposal(
            "Prepare the soup the day before",
            4,
            Meal.DINNER,
            null,
            List.of(
                new Course(
                    1,
                    "Pumpkin soup",
                    new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a31"))))),
        TUESDAY_10_00);
    return request;
  }
}
