package org.larder.cookingassistance.domain.helprequest;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Help Request aggregate. */
public final class HelpRequest {

  // INV-01, INV-10, INV-18: help with a preparation step, an ingredient or a catastrophe comes
  // from the Community or Grandma Avatar, never a Chef; INV-09, INV-17, INV-26: a time-out
  // suggests only these
  private static final List<HelpProviderType> PROVIDERS_TO_SUGGEST =
      List.of(HelpProviderType.COMMUNITY, HelpProviderType.GRANDMA_AVATAR);

  // INV-31: a meal-plan request is made at least 48 h before the Occasion
  private static final Duration MIN_TIME_BEFORE_THE_OCCASION = Duration.ofHours(48);

  private final HelpRequestId id;
  private final CookId requester;
  private final String title;
  private final String description;
  private final HelpType type;
  private final RecipeId recipe;
  private final HowToStepId howToStep;
  private final IngredientId ingredient;
  private final String ingredientName;
  private final String substituteRequirements;
  private final List<URI> pictures;
  // B1 (meal plan) only: the Chef picked by name and the Occasion; absent for the other types
  private final CookId chef;
  private final Occasion occasion;
  private final Optional<URI> reviewOf;
  private List<AskedProvider> askedProviders;
  private HelpRequestStatus status;
  private final long version;
  private final List<Help> helps = new ArrayList<>();
  private final List<Note> notes = new ArrayList<>();
  private final List<HelpRequestEvent> pendingEvents = new ArrayList<>();

  private HelpRequest(
      HelpRequestId id,
      CookId requester,
      String title,
      String description,
      HelpType type,
      RecipeId recipe,
      HowToStepId howToStep,
      IngredientId ingredient,
      String ingredientName,
      String substituteRequirements,
      List<URI> pictures,
      CookId chef,
      Occasion occasion,
      Optional<URI> reviewOf,
      List<AskedProvider> askedProviders,
      HelpRequestStatus status,
      long version) {
    this.id = id;
    this.requester = requester;
    this.title = title;
    this.description = description;
    this.type = type;
    this.recipe = recipe;
    this.howToStep = howToStep;
    this.ingredient = ingredient;
    this.ingredientName = ingredientName;
    this.substituteRequirements = substituteRequirements;
    this.pictures = List.copyOf(pictures);
    this.chef = chef;
    this.occasion = occasion;
    this.reviewOf = reviewOf;
    this.askedProviders = askedProviders;
    this.status = status;
    this.version = version;
  }

  // slice: B2-S01, story: US-CA-02, cmd: Request help ingredients
  public static HelpRequest requestHelpWithIngredient(
      HelpRequestId id,
      CookId requester,
      String title,
      String description,
      RecipeId recipe,
      IngredientId ingredient,
      String ingredientName,
      String substituteRequirements,
      Set<HelpProviderType> preferredProviders,
      Clock clock) {
    ensureTextGiven("title", title);
    ensureTextGiven("description", description);
    ensureProvidersMayBeAsked(preferredProviders);
    ensureOneIngredientOfOneRecipe(recipe, ingredient, ingredientName, substituteRequirements);
    return opened(
        id,
        requester,
        title,
        description,
        HelpType.INGREDIENT_SUBSTITUTE,
        recipe,
        null,
        ingredient,
        ingredientName,
        substituteRequirements,
        List.of(),
        preferredProviders,
        null,
        null,
        Optional.empty(),
        clock);
  }

  // slice: B1-S01, story: US-CA-01a, cmd: Request help meal plan · INV-27, INV-29
  public static HelpRequest requestHelpWithMealPlan(
      HelpRequestId id,
      CookId requester,
      boolean premium,
      String title,
      String description,
      Occasion occasion,
      CookId chef,
      Optional<URI> reviewOf,
      Clock clock) {
    ensureTextGiven("title", title);
    ensureTextGiven("description", description);
    ensureOccasionTextsGiven(occasion);
    ensurePremium(premium);
    ensureChefPicked(chef);
    ensureNotAskingOneself(requester, chef);
    ensureOccasionFarEnough(occasion, clock.instant());
    ensureBudgetWithinBounds(occasion);
    ensureGuestsWithinBounds(occasion);
    ensureReviewOfLinkedLikeAPicture(reviewOf);
    return opened(
        id,
        requester,
        title,
        description,
        HelpType.MENU_PROPOSAL,
        null,
        null,
        null,
        null,
        null,
        List.of(),
        Set.of(HelpProviderType.CHEF),
        chef,
        occasion,
        reviewOf,
        clock);
  }

  // slice: B4-S01, story: US-CA-04, cmd: Request help Catastrophe
  public static HelpRequest requestHelpWithCatastrophe(
      HelpRequestId id,
      CookId requester,
      String title,
      String description,
      Optional<RecipeId> recipe,
      List<URI> pictures,
      Set<HelpProviderType> preferredProviders,
      Clock clock) {
    ensureTextGiven("title", title);
    ensureTextGiven("description", description);
    ensureProvidersMayBeAsked(preferredProviders);
    PictureLinks.ensureMayBeAttached(pictures);
    return opened(
        id,
        requester,
        title,
        description,
        HelpType.STEPS_TO_MITIGATE_CATASTROPHE,
        recipe.orElse(null),
        null,
        null,
        null,
        null,
        pictures,
        preferredProviders,
        null,
        null,
        Optional.empty(),
        clock);
  }

  // slice: B3-S01, story: US-CA-03, cmd: Request help Preparation step
  public static HelpRequest requestHelpWithPreparationStep(
      HelpRequestId id,
      CookId requester,
      String title,
      String description,
      RecipeId recipe,
      HowToStepId howToStep,
      Set<HelpProviderType> preferredProviders,
      Clock clock) {
    ensureTextGiven("title", title);
    ensureTextGiven("description", description);
    ensureProvidersMayBeAsked(preferredProviders);
    ensureOneStepOfOneRecipe(recipe, howToStep);
    return opened(
        id,
        requester,
        title,
        description,
        HelpType.PREPARATION_STEP_EXPLANATION,
        recipe,
        howToStep,
        null,
        null,
        null,
        List.of(),
        preferredProviders,
        null,
        null,
        Optional.empty(),
        clock);
  }

  /** A new request of any kind: open, version 0, providers asked, Help requested raised. */
  private static HelpRequest opened(
      HelpRequestId id,
      CookId requester,
      String title,
      String description,
      HelpType type,
      RecipeId recipe,
      HowToStepId howToStep,
      IngredientId ingredient,
      String ingredientName,
      String substituteRequirements,
      List<URI> pictures,
      Set<HelpProviderType> preferredProviders,
      CookId chef,
      Occasion occasion,
      Optional<URI> reviewOf,
      Clock clock) {
    Instant requestedAt = clock.instant();
    List<AskedProvider> asked =
        askPreferredProviders(preferredProviders, requestedAt, type, occasion, chef);
    HelpRequest request =
        new HelpRequest(
            id,
            requester,
            title,
            description,
            type,
            recipe,
            howToStep,
            ingredient,
            ingredientName,
            substituteRequirements,
            pictures,
            chef,
            occasion,
            reviewOf,
            asked,
            HelpRequestStatus.OPEN,
            0L);
    // evt: Help requested
    request.pendingEvents.add(
        new HelpRequested(
            request.id,
            request.requester,
            request.title,
            request.type,
            request.description,
            request.recipe,
            request.howToStep,
            request.ingredient,
            request.ingredientName,
            request.substituteRequirements,
            request.pictures,
            request.chef,
            request.occasion,
            request.reviewOf,
            request.askedProviders,
            request.status,
            requestedAt));
    return request;
  }

  /**
   * Rebuilds a stored Help Request of any kind, with its pictures (INV-20): no guards, no events.
   */
  public static HelpRequest reconstitute(
      HelpRequestId id,
      CookId requester,
      String title,
      String description,
      HelpType type,
      RecipeId recipe,
      HowToStepId howToStep,
      IngredientId ingredient,
      String ingredientName,
      String substituteRequirements,
      List<URI> pictures,
      List<AskedProvider> askedProviders,
      HelpRequestStatus status,
      List<Help> helps,
      List<Note> notes,
      long version) {
    return reconstitute(
        id,
        requester,
        title,
        description,
        type,
        recipe,
        howToStep,
        ingredient,
        ingredientName,
        substituteRequirements,
        pictures,
        askedProviders,
        status,
        helps,
        notes,
        null,
        null,
        Optional.empty(),
        version);
  }

  /** Rebuilds a stored request with its Chef, Occasion and reviewOf link: no guards, no events. */
  public static HelpRequest reconstitute(
      HelpRequestId id,
      CookId requester,
      String title,
      String description,
      HelpType type,
      RecipeId recipe,
      HowToStepId howToStep,
      IngredientId ingredient,
      String ingredientName,
      String substituteRequirements,
      List<URI> pictures,
      List<AskedProvider> askedProviders,
      HelpRequestStatus status,
      List<Help> helps,
      List<Note> notes,
      CookId chef,
      Occasion occasion,
      Optional<URI> reviewOf,
      long version) {
    HelpRequest request =
        new HelpRequest(
            id,
            requester,
            title,
            description,
            type,
            recipe,
            howToStep,
            ingredient,
            ingredientName,
            substituteRequirements,
            pictures,
            chef,
            occasion,
            reviewOf,
            askedProviders,
            status,
            version);
    request.helps.addAll(helps);
    request.notes.addAll(notes);
    return request;
  }

  // INV-33 (step 3 r34): the Menu to review is an https link of at most 2048 characters, refused
  // like a picture link
  private static void ensureReviewOfLinkedLikeAPicture(Optional<URI> reviewOf) {
    PictureLinks.ensureSecureAndShortEnough(reviewOf.stream().toList());
  }

  // INV-27 (step 3 r36, SEC-25): a budget, when given, is 0 to 100,000 euro with at most 2 decimals
  private static void ensureBudgetWithinBounds(Occasion occasion) {
    if (occasion.budgetOutOfBounds()) {
      throw new BudgetOutOfBounds();
    }
  }

  // INV-27 (step 3 r38, O-10): an Occasion is for 1 to 100 guests
  private static void ensureGuestsWithinBounds(Occasion occasion) {
    if (occasion.guestsOutOfBounds()) {
      throw new GuestsOutOfBounds();
    }
  }

  // INV-31: a new meal-plan request needs at least 48 h before the Occasion (US-CA-01 R9)
  private static void ensureOccasionFarEnough(Occasion occasion, Instant askedAt) {
    if (askedAt.isAfter(occasion.before(MIN_TIME_BEFORE_THE_OCCASION))) {
      throw new OccasionTooClose();
    }
  }

  // INV-01, INV-29: a meal plan goes to one Chef, picked by name (US-CA-01 R4)
  private static void ensureChefPicked(CookId chef) {
    if (chef == null) {
      throw new NoHelpProviderChosen();
    }
  }

  // INV-36 (step 3 r38): a Cook who is also a Chef never asks themself for a Menu (US-CA-01 R4.E4)
  private static void ensureNotAskingOneself(CookId requester, CookId chef) {
    if (chef.equals(requester)) {
      throw new OwnRequest();
    }
  }

  // INV-28: only a premium Cook can ask a Chef (US-CA-01 R3)
  private static void ensurePremium(boolean premium) {
    if (!premium) {
      throw new NotPremium();
    }
  }

  // INV-40: a text holds at least one non-blank character (step 3 r31)
  private static void ensureTextGiven(String field, String text) {
    if (!Note.saysSomething(text)) {
      throw new TextRequired(field);
    }
  }

  // INV-40 (step 3 r38): an Occasion's name and tastes, when given, and each dietary need hold
  // text
  private static void ensureOccasionTextsGiven(Occasion occasion) {
    ensureTextGivenIfPresent("occasion.name", occasion.name());
    occasion.dietaryNeeds().forEach(need -> ensureTextGiven("occasion.dietaryNeeds", need));
    ensureTextGivenIfPresent("occasion.tastes", occasion.tastes());
  }

  // INV-40: an optional text, when given, holds at least one non-blank character
  private static void ensureTextGivenIfPresent(String field, String text) {
    if (text != null) {
      ensureTextGiven(field, text);
    }
  }

  // INV-01, INV-10, INV-18: help goes to 1..2 providers - the Community and/or Grandma Avatar,
  // never a Chef (US-CA-03 R1, US-CA-02 R1, US-CA-04 R1)
  private static void ensureProvidersMayBeAsked(Set<HelpProviderType> preferredProviders) {
    if (preferredProviders.isEmpty()) {
      throw new NoHelpProviderChosen();
    }
    if (preferredProviders.contains(HelpProviderType.CHEF)) {
      throw new ChefNotAllowed();
    }
  }

  // INV-02: a preparation-step request names one numbered step of one recipe (US-CA-03 R2)
  private static void ensureOneStepOfOneRecipe(RecipeId recipe, HowToStepId howToStep) {
    if (recipe == null) {
      throw new RecipeRequired();
    }
    if (howToStep == null) {
      throw new PreparationStepRequired();
    }
  }

  // INV-11: an ingredient request names one ingredient of one recipe, by id and by name
  // (US-CA-02 R2, step 3 r15)
  private static void ensureOneIngredientOfOneRecipe(
      RecipeId recipe,
      IngredientId ingredient,
      String ingredientName,
      String substituteRequirements) {
    if (recipe == null) {
      throw new RecipeRequired();
    }
    if (ingredient == null) {
      throw new IngredientRequired();
    }
    if (ingredientName == null || ingredientName.isBlank()) {
      throw new IngredientNameRequired();
    }
    if (substituteRequirements == null || substituteRequirements.isBlank()) {
      throw new SubstituteRequirementsRequired();
    }
  }

  // INV-09, INV-17, INV-26: each asked provider's deadline is the request time + its answer time;
  // INV-35: for a Menu at most until 24 h before the Occasion
  private static List<AskedProvider> askPreferredProviders(
      Set<HelpProviderType> preferredProviders,
      Instant requestedAt,
      HelpType type,
      Occasion occasion,
      CookId chef) {
    return preferredProviders.stream()
        .map(
            provider ->
                new AskedProvider(
                    provider,
                    // INV-29: the Chef asked is the one the Cook picked by name
                    provider == HelpProviderType.CHEF ? Optional.of(chef) : Optional.empty(),
                    AnswerTime.deadline(type, provider, requestedAt, occasion),
                    ProviderState.ASKED))
        .toList();
  }

  // slice: B3-S02, story: US-CA-03, cmd: Provide Help
  public void provideHelp(
      HelpId helpId,
      HelpProvider provider,
      String answerTitle,
      PreparationStepExplanation answer,
      Clock clock) {
    Instant answeredAt = clock.instant();
    ensureProviderMayAnswer(provider, answeredAt);
    ensureAnswerOfTheRequestedKind(HelpType.PREPARATION_STEP_EXPLANATION);
    ensureTextGiven("answerTitle", answerTitle);
    ensureTextGiven("description", answer.description());
    PictureLinks.ensureMayBeAttached(answer.images());
    ensureAnswerMatchesRequest(answer);
    recordHelp(helpId, provider, answerTitle, answer, answeredAt);
  }

  // slice: B2-S02, story: US-CA-02, cmd: Provide Help
  public void provideHelp(
      HelpId helpId, HelpProvider provider, String answerTitle, Substitutes answer, Clock clock) {
    Instant answeredAt = clock.instant();
    ensureProviderMayAnswer(provider, answeredAt);
    ensureAnswerOfTheRequestedKind(HelpType.INGREDIENT_SUBSTITUTE);
    ensureTextGiven("answerTitle", answerTitle);
    ensureSomethingProposed(answer);
    ensureSubstitutesMatchRequest(answer);
    ensureNotRejectedBefore(answer);
    recordHelp(helpId, provider, answerTitle, answer, answeredAt);
  }

  // slice: B4-S02, story: US-CA-04, cmd: Provide Help
  public void provideHelp(
      HelpId helpId,
      HelpProvider provider,
      String answerTitle,
      CatastropheMitigation answer,
      Clock clock) {
    Instant answeredAt = clock.instant();
    ensureProviderMayAnswer(provider, answeredAt);
    ensureAnswerOfTheRequestedKind(HelpType.STEPS_TO_MITIGATE_CATASTROPHE);
    ensureTextGiven("answerTitle", answerTitle);
    ensureTextGiven("explanation", answer.explanation());
    PictureLinks.ensureMayBeAttached(answer.images());
    ensureMitigationMatchesRequest(answer);
    recordHelp(helpId, provider, answerTitle, answer, answeredAt);
  }

  // INV-32: the Chef proposes a recipe for each course
  private static void ensureEveryCourseHasARecipe(MenuProposal menu) {
    if (!menu.everyCourseHasARecipe()) {
      throw new CourseRecipeRequired();
    }
  }

  // INV-32: a Menu has 1 to 10 courses (step 3 r29)
  private static void ensureCoursesWithinBounds(MenuProposal menu) {
    if (menu.proposesNoCourse()) {
      throw new NoCourseProposed();
    }
    if (menu.proposesTooManyCourses()) {
      throw new TooManyCourses();
    }
  }

  // INV-34 (step 3 r38, O-12): a Chef answers again only after a rejection
  private void ensureNoMenuPending(HelpProvider provider) {
    boolean pending =
        askedProviders.stream()
            .anyMatch(asked -> asked.isFor(provider) && asked.state() == ProviderState.ANSWERED);
    if (pending) {
      throw new MenuAlreadyPending();
    }
  }

  // INV-32 (step 3 r38, O-10): a Menu serves 1 to 100
  private static void ensureServingsWithinBounds(MenuProposal menu) {
    if (menu.servesOutOfBounds()) {
      throw new ServingsOutOfBounds();
    }
  }

  // INV-37: an answer is of the kind of help that was asked for
  private void ensureAnswerOfTheRequestedKind(HelpType kind) {
    if (type != kind) {
      throw new AnswerDoesNotMatchRequest();
    }
  }

  // INV-37: a mitigation names the request's recipe, if it names one at all
  private void ensureMitigationMatchesRequest(CatastropheMitigation answer) {
    if (!answer.isAbout(recipe)) {
      throw new AnswerDoesNotMatchRequest();
    }
  }

  // slice: B3-S02/B2-S02/B4-S02, story: US-CA-03/US-CA-02/US-CA-04, cmd: Provide Help, for any
  // kind of answer
  public void provideHelp(
      HelpId helpId, HelpProvider provider, String answerTitle, HelpAnswer answer, Clock clock) {
    switch (answer) {
      case PreparationStepExplanation explanation ->
          provideHelp(helpId, provider, answerTitle, explanation, clock);
      case Substitutes substitutes ->
          provideHelp(helpId, provider, answerTitle, substitutes, clock);
      case CatastropheMitigation mitigation ->
          provideHelp(helpId, provider, answerTitle, mitigation, clock);
      case MenuProposal menu -> provideHelp(helpId, provider, answerTitle, menu, clock);
    }
  }

  // slice: B1-S02, story: US-CA-01b, cmd: Provide Help with a Menu · INV-32
  private void provideHelp(
      HelpId helpId, HelpProvider provider, String answerTitle, MenuProposal answer, Clock clock) {
    Instant answeredAt = clock.instant();
    ensureProviderMayAnswer(provider, answeredAt);
    ensureNoMenuPending(provider);
    ensureAnswerOfTheRequestedKind(HelpType.MENU_PROPOSAL);
    ensureTextGiven("answerTitle", answerTitle);
    ensureTextGiven("note", answer.note());
    ensureCoursesWithinBounds(answer);
    ensureServingsWithinBounds(answer);
    ensureEveryCourseHasARecipe(answer);
    recordHelp(helpId, provider, answerTitle, answer, answeredAt);
  }

  /** Who may answer and until when: the same for every kind of help. */
  private void ensureProviderMayAnswer(HelpProvider provider, Instant answeredAt) {
    ensureNotFinal();
    ensureProviderWasAsked(provider);
    ensureAnsweredInTime(provider, answeredAt);
    ensureNotOwnRequest(provider);
  }

  private void recordHelp(
      HelpId helpId,
      HelpProvider provider,
      String answerTitle,
      HelpAnswer answer,
      Instant answeredAt) {
    helps.add(new Help(helpId, provider, answerTitle, answer));
    status = HelpRequestStatus.ANSWERED;
    markSideAnswered(provider);
    // evt: Help provided
    pendingEvents.add(
        new HelpProvided(
            helpId,
            id,
            requester,
            answerTitle,
            provider.type(),
            provider.person(),
            answer,
            status,
            answeredAt));
  }

  // INV-15: a substitute of a rejected Help is not proposed again in this request (S3)
  private void ensureNotRejectedBefore(Substitutes answer) {
    List<Substitute> rejected =
        helps.stream().flatMap(help -> help.rejectedSubstitutes().stream()).toList();
    if (answer.repeatsAnyOf(rejected)) {
      throw new SubstituteRejectedBefore();
    }
  }

  // INV-37: substitutes are about the request's recipe and its one ingredient
  private void ensureSubstitutesMatchRequest(Substitutes answer) {
    if (!answer.isAbout(recipe, ingredient)) {
      throw new AnswerDoesNotMatchRequest();
    }
  }

  // INV-12: an answer proposes at least one substitute, each naming at least one ingredient with
  // its amount
  private static void ensureSomethingProposed(Substitutes answer) {
    if (!answer.proposesSomething()) {
      throw new NoSubstituteProposed();
    }
  }

  /** Each asked provider has its own state: only the answering provider's side is ANSWERED. */
  private void markSideAnswered(HelpProvider provider) {
    askedProviders =
        askedProviders.stream()
            .map(asked -> asked.isFor(provider) ? asked.answered() : asked)
            .toList();
  }

  // slice: B3-S03, story: US-CA-03/US-CA-02/US-CA-04, cmd: Cancel help request
  public void cancel(Optional<String> note, Clock clock) {
    ensureNotFinal();
    Instant cancelledAt = clock.instant();
    // D-3 (step 13): a blank note says nothing and is treated as no note
    Optional<String> said = note.filter(Note::saysSomething);
    // INV-07, INV-08, INV-16, INV-25: the cancellation note is kept and shown to providers and on
    // future requests
    said.ifPresent(text -> notes.add(Note.cancellation(text, cancelledAt)));
    recordCancellation(said, CancellationReason.COOK, cancelledAt);
  }

  /** A cancelled request is final; the Cook and the asked providers learn why. */
  private void recordCancellation(
      Optional<String> note, CancellationReason reason, Instant cancelledAt) {
    status = HelpRequestStatus.CANCELLED;
    // evt: Help request cancelled
    pendingEvents.add(
        new HelpRequestCancelled(id, requester, note, reason, askedProviders, status, cancelledAt));
  }

  // slice: B3-S04, story: US-CA-03/US-CA-02/US-CA-04, cmd: Accept help
  public void accept(HelpId helpId, Clock clock) {
    ensureAnswered();
    Help help = helpGivenToThisRequest(helpId);
    ensureNotRejected(help);
    replaceHelp(help, help.accepted());
    status = HelpRequestStatus.CLOSED;
    // evt: Help accepted
    pendingEvents.add(
        new HelpAccepted(
            id, requester, helpId, help.providerType(), help.provider(), status, clock.instant()));
  }

  // slice: B3-S05, story: US-CA-03/US-CA-02/US-CA-04, cmd: Reject help
  public void reject(HelpId helpId, String note, Clock clock) {
    ensureAnswered();
    ensureNoteGiven(note);
    Help help = helpGivenToThisRequest(helpId);
    ensureNotRejected(help);
    Instant rejectedAt = clock.instant();
    // INV-06, INV-07, INV-15, INV-24: what didn't work is kept and shown to providers and on future
    // requests
    notes.add(Note.rejection(note, rejectedAt, helpId));
    replaceHelp(help, help.rejected());
    // INV-35: a rejection that leaves no time before the Occasion asks nobody again
    boolean noTimeLeft = noTimeLeftBeforeTheOccasion(rejectedAt);
    if (!noTimeLeft) {
      askAgain(rejectedAt);
    }
    status = HelpRequestStatus.OPEN;
    // evt: Help rejected
    pendingEvents.add(
        new HelpRejected(id, requester, helpId, note, askedProviders, status, rejectedAt));
    // INV-35: ... and cancels the request; the Cook is told
    if (noTimeLeft) {
      recordCancellation(Optional.empty(), CancellationReason.NO_TIME_LEFT, rejectedAt);
    }
  }

  // INV-06, INV-14, INV-23: sent again to the same providers, each with its own answer time from
  // the rejection; INV-35: for a Menu at most until 24 h before the Occasion
  private void askAgain(Instant rejectedAt) {
    askedProviders =
        askedProviders.stream()
            .map(
                asked ->
                    asked.askedAgain(
                        AnswerTime.deadline(type, asked.providerType(), rejectedAt, occasion)))
            .toList();
  }

  // INV-35: a Menu rejected at or after 24 h before the Occasion leaves the Chef no time to
  // answer again: the reset deadline would not lie after the rejection
  private boolean noTimeLeftBeforeTheOccasion(Instant rejectedAt) {
    return type == HelpType.MENU_PROPOSAL
        && !rejectedAt.isBefore(
            AnswerTime.deadline(type, HelpProviderType.CHEF, rejectedAt, occasion));
  }

  /** A Help is immutable: marking it swaps it for its marked copy in this request. */
  private void replaceHelp(Help help, Help marked) {
    helps.replaceAll(candidate -> candidate == help ? marked : candidate);
  }

  // INV-06: a rejection says what didn't work (step 3 r5)
  private static void ensureNoteGiven(String note) {
    if (!Note.saysSomething(note)) {
      throw new RejectionNoteRequired();
    }
  }

  // INV-39: a rejected answer is never accepted or rejected again (step 3 r5)
  private static void ensureNotRejected(Help help) {
    if (help.isRejected()) {
      throw new HelpAlreadyRejected();
    }
  }

  // INV-05: only a Help given to this request can be accepted or rejected
  private Help helpGivenToThisRequest(HelpId helpId) {
    return helps.stream()
        .filter(help -> help.id().equals(helpId))
        .findFirst()
        .orElseThrow(HelpNotInRequest::new);
  }

  // slice: B3-S06, story: US-CA-03/US-CA-02/US-CA-04, cmd: Time out help request (clock)
  public void timeOut(Clock clock) {
    Instant timedOutAt = clock.instant();
    ensureOpen();
    ensureSomeDeadlinePassed(timedOutAt);
    timeOutSidesDueAt(timedOutAt);
    if (everySideTimedOut(askedProviders)) {
      timeOutRequest(timedOutAt);
    }
  }

  // INV-09, INV-17, INV-26: once every side has timed out, the request itself times out and the
  // requester is offered the providers not yet asked
  private void timeOutRequest(Instant timedOutAt) {
    List<HelpProviderType> timedOutProviders = askedProviderTypes();
    status = HelpRequestStatus.CANCELLED;
    // evt: Help request timed out
    pendingEvents.add(
        new HelpRequestTimedOut(
            id,
            requester,
            timedOutProviders,
            suggestionsAfterTimeOut(askedProviders),
            status,
            timedOutAt));
  }

  /**
   * INV-09, INV-17, INV-26: the providers suggested to the requester after a time-out (event and
   * read side): those not yet asked, once every asked provider has timed out.
   */
  public static List<HelpProviderType> suggestionsAfterTimeOut(List<AskedProvider> asked) {
    if (!everySideTimedOut(asked)) {
      return List.of();
    }
    List<HelpProviderType> askedTypes = asked.stream().map(AskedProvider::providerType).toList();
    // INV-35: a Menu request suggests nobody after the Chef timed out; another Chef comes with
    // INV-30 (planned)
    if (askedTypes.contains(HelpProviderType.CHEF)) {
      return List.of();
    }
    return PROVIDERS_TO_SUGGEST.stream()
        .filter(provider -> !askedTypes.contains(provider))
        .toList();
  }

  // INV-09, INV-17, INV-26: a time-out pass needs at least one side past its deadline (step 3 r5,
  // r21)
  private void ensureSomeDeadlinePassed(Instant timedOutAt) {
    if (askedProviders.stream().noneMatch(asked -> asked.isDueAt(timedOutAt))) {
      throw new DeadlineNotPassed();
    }
  }

  // INV-26 (step 3 r21): each side whose deadline has passed times out on its own
  private void timeOutSidesDueAt(Instant timedOutAt) {
    askedProviders =
        askedProviders.stream()
            .map(asked -> asked.isDueAt(timedOutAt) ? asked.timedOut() : asked)
            .toList();
  }

  // INV-09, INV-17, INV-26: the request times out once every asked provider's side has
  private static boolean everySideTimedOut(List<AskedProvider> asked) {
    return asked.stream().allMatch(provider -> provider.state() == ProviderState.TIMED_OUT);
  }

  // Lifecycle (design brief §3): only an Answered request can be accepted or rejected
  private void ensureAnswered() {
    if (status != HelpRequestStatus.ANSWERED) {
      throw new InvalidHelpRequestState(status);
    }
  }

  // Lifecycle (D5, step 3 r5): only an Open request times out
  private void ensureOpen() {
    if (status != HelpRequestStatus.OPEN) {
      throw new InvalidHelpRequestState(status);
    }
  }

  // Lifecycle (design brief §3): a Closed or Cancelled request accepts no further command
  private void ensureNotFinal() {
    if (status.isFinal()) {
      throw new InvalidHelpRequestState(status);
    }
  }

  // INV-01: the request goes to the providers the cook chose; only they answer; INV-29: for a meal
  // plan only the Chef picked by name
  private void ensureProviderWasAsked(HelpProvider provider) {
    if (!askedProviderTypes().contains(provider.type()) || isAnotherChef(provider)) {
      throw new ProviderNotAsked();
    }
  }

  private boolean isAnotherChef(HelpProvider provider) {
    return provider.type() == HelpProviderType.CHEF && !provider.person().equals(Optional.of(chef));
  }

  // INV-09, INV-17, INV-26: an answer counts at or before the provider's deadline, not after it
  // (step 3 r5)
  private void ensureAnsweredInTime(HelpProvider provider, Instant answeredAt) {
    boolean late =
        askedProviders.stream()
            .anyMatch(asked -> asked.isFor(provider) && asked.deadlinePassedAt(answeredAt));
    if (late) {
      throw new AnswerTooLate();
    }
  }

  // INV-36: a cook never answers their own request (decision D3)
  private void ensureNotOwnRequest(HelpProvider provider) {
    if (provider.person().equals(Optional.of(requester))) {
      throw new OwnRequest();
    }
  }

  // INV-37: an answer is about the request's recipe and step (US-CA-03 S3.E2)
  private void ensureAnswerMatchesRequest(PreparationStepExplanation answer) {
    if (!answer.isAbout(recipe, howToStep)) {
      throw new AnswerDoesNotMatchRequest();
    }
  }

  public CookId chef() {
    return chef;
  }

  public Occasion occasion() {
    return occasion;
  }

  // INV-33: the Grandma Avatar's Menu the Chef is asked to review, if any (F3: kept only)
  public Optional<URI> reviewOf() {
    return reviewOf;
  }

  public HelpRequestId id() {
    return id;
  }

  public String title() {
    return title;
  }

  public String description() {
    return description;
  }

  /** Version for optimistic locking (ADR0010); set by persistence, never incremented here. */
  public long version() {
    return version;
  }

  public HelpRequestStatus status() {
    return status;
  }

  public CookId requester() {
    return requester;
  }

  public HelpType type() {
    return type;
  }

  public RecipeId recipe() {
    return recipe;
  }

  public IngredientId ingredient() {
    return ingredient;
  }

  public String ingredientName() {
    return ingredientName;
  }

  public String substituteRequirements() {
    return substituteRequirements;
  }

  public HowToStepId howToStep() {
    return howToStep;
  }

  public List<URI> pictures() {
    return pictures;
  }

  public List<AskedProvider> askedProviders() {
    return askedProviders;
  }

  public List<HelpProviderType> askedProviderTypes() {
    return askedProviders.stream().map(AskedProvider::providerType).toList();
  }

  public List<Help> helps() {
    return List.copyOf(helps);
  }

  public List<Note> notes() {
    return List.copyOf(notes);
  }

  /** Hands over the recorded events once; the application service publishes them. */
  public List<HelpRequestEvent> pullEvents() {
    List<HelpRequestEvent> pulled = List.copyOf(pendingEvents);
    pendingEvents.clear();
    return pulled;
  }
}
