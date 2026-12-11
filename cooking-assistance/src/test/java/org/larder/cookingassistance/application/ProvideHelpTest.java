package org.larder.cookingassistance.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.larder.cookingassistance.application.fakes.InMemoryHelpRequestRepository;
import org.larder.cookingassistance.domain.helprequest.AnswerDoesNotMatchRequest;
import org.larder.cookingassistance.domain.helprequest.CatastropheMitigation;
import org.larder.cookingassistance.domain.helprequest.ConcurrencyConflict;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.Course;
import org.larder.cookingassistance.domain.helprequest.CourseRecipeRequired;
import org.larder.cookingassistance.domain.helprequest.Help;
import org.larder.cookingassistance.domain.helprequest.HelpId;
import org.larder.cookingassistance.domain.helprequest.HelpProvided;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestStatus;
import org.larder.cookingassistance.domain.helprequest.HowToStepId;
import org.larder.cookingassistance.domain.helprequest.IngredientId;
import org.larder.cookingassistance.domain.helprequest.InvalidHelpRequestState;
import org.larder.cookingassistance.domain.helprequest.Meal;
import org.larder.cookingassistance.domain.helprequest.MenuProposal;
import org.larder.cookingassistance.domain.helprequest.NoCourseProposed;
import org.larder.cookingassistance.domain.helprequest.NoSubstituteProposed;
import org.larder.cookingassistance.domain.helprequest.OwnRequest;
import org.larder.cookingassistance.domain.helprequest.PreparationStepExplanation;
import org.larder.cookingassistance.domain.helprequest.ProviderNotAsked;
import org.larder.cookingassistance.domain.helprequest.RecipeId;
import org.larder.cookingassistance.domain.helprequest.Substitute;
import org.larder.cookingassistance.domain.helprequest.SubstituteRejectedBefore;
import org.larder.cookingassistance.domain.helprequest.Substitutes;
import org.larder.cookingassistance.domain.helprequest.TextRequired;
import org.larder.cookingassistance.domain.helprequest.TooManyCourses;
import org.larder.cookingassistance.domain.helprequest.TooManyPictures;
import org.larder.cookingassistance.fixtures.HelpRequests;

/**
 * Use case Provide Help through the REST API (B3-S02, US-CA-03): a Community member answers. Access
 * per ADR0013: role community. One retry on ConcurrencyConflict (ADR0010).
 */
class ProvideHelpTest {

  static final Actor JONAS_AS_COMMUNITY =
      new Actor(HelpRequests.JONAS, Set.of(Role.COOK, Role.COMMUNITY), false);

  final InMemoryHelpRequestRepository helpRequests = new InMemoryHelpRequestRepository();
  final ProvideHelp useCase =
      new ProvideHelp(helpRequests, () -> HelpRequests.HELP_ID.value(), HelpRequests.FRIDAY_18_10);

  /** One hour after Lena asked about the creme fraiche. */
  static final Clock MONDAY_19_00 = Clock.offset(HelpRequests.MONDAY_18_00, Duration.ofHours(1));

  final ProvideHelp ingredientUseCase =
      new ProvideHelp(helpRequests, () -> HelpRequests.OTHER_HELP_ID.value(), MONDAY_19_00);

  /** Ten minutes after Lena asked about her burnt roast chicken (Community until 18:55). */
  final ProvideHelp catastropheUseCase =
      new ProvideHelp(
          helpRequests,
          () -> HelpRequests.OTHER_HELP_ID.value(),
          Clock.offset(HelpRequests.SATURDAY_18_40, Duration.ofMinutes(10)));

  @BeforeEach
  void lenasRequestToTheCommunityIsStored() {
    helpRequests.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY));
  }

  static ProvideHelp.Command answerFrom(Actor actor) {
    return new ProvideHelp.Command(
        actor,
        HelpProviderType.COMMUNITY,
        HelpRequests.HELP_REQUEST_ID,
        "Warm the bowl",
        HelpRequests.BUTTER_WITH_THREE_PHOTOS);
  }

  @DisplayName(
      "Jonas (role community) answers Lena's stored request to the Community -> the help id from the id generator is returned; the saved request holds Jonas's Help -- B3-S02 US-CA-03 cmd Provide Help")
  @Test
  void communityMemberProvidesHelpAndGetsTheNewHelpId() {
    HelpId helpId = useCase.execute(answerFrom(JONAS_AS_COMMUNITY));

    assertThat(helpId).isEqualTo(HelpRequests.HELP_ID);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .singleElement()
        .satisfies(help -> assertThat(help.provider()).contains(HelpRequests.JONAS));
  }

  @DisplayName(
      "the HelpProvided event is saved with the request -- B3-S02 US-CA-03 evt HelpProvided")
  @Test
  void helpProvidedIsSavedWithTheRequest() {
    useCase.execute(answerFrom(JONAS_AS_COMMUNITY));

    assertThat(helpRequests.recordedEvents())
        .filteredOn(HelpProvided.class::isInstance)
        .singleElement()
        .isInstanceOfSatisfying(
            HelpProvided.class,
            event -> assertThat(event.helpId()).isEqualTo(HelpRequests.HELP_ID));
  }

  @DisplayName(
      "unknown help request id -> HelpRequestNotFound, nothing saved -- B3-S02 US-CA-03 404")
  @Test
  void unknownHelpRequestIsNotFound() {
    HelpRequestId unknown =
        new HelpRequestId(UUID.fromString("00000000-0000-7000-8000-000000000009"));

    assertThatThrownBy(
            () ->
                useCase.execute(
                    new ProvideHelp.Command(
                        JONAS_AS_COMMUNITY,
                        HelpProviderType.COMMUNITY,
                        unknown,
                        "Warm the bowl",
                        HelpRequests.BUTTER_WITH_THREE_PHOTOS)))
        .isInstanceOf(HelpRequestNotFound.class);
    assertThat(helpRequests.recordedEvents()).noneMatch(HelpProvided.class::isInstance);
  }

  @DisplayName(
      "Lena answers her own request (she holds role community) -> OwnRequest passes through unchanged (rule INV-36), nothing saved -- B3-S02 US-CA-03 INV-36")
  @Test
  void ownRequestPassesThrough() {
    Actor lenaAsCommunity = new Actor(HelpRequests.LENA, Set.of(Role.COOK, Role.COMMUNITY), false);

    assertThatThrownBy(() -> useCase.execute(answerFrom(lenaAsCommunity)))
        .isInstanceOfSatisfying(
            OwnRequest.class, rejection -> assertThat(rejection.rule()).isEqualTo("INV-36"));
    assertNoHelpSaved();
  }

  private void assertNoHelpSaved() {
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps()).isEmpty();
    assertThat(helpRequests.recordedEvents()).noneMatch(HelpProvided.class::isInstance);
  }

  @DisplayName(
      "an answer about step 6 on a step-4 request -> AnswerDoesNotMatchRequest passes through unchanged (rule INV-37) -- B3-S02 US-CA-03 INV-37")
  @Test
  void answerDoesNotMatchRequestPassesThrough() {
    HowToStepId step6 = new HowToStepId(UUID.fromString("c3d4e5f6-a7b8-4c9d-8e0f-2a3b4c5d6e7f"));
    PreparationStepExplanation aboutStep6 =
        new PreparationStepExplanation(
            HelpRequests.HOLLANDAISE, step6, "Warm the butter to 60 degrees", List.of());

    assertThatThrownBy(
            () ->
                useCase.execute(
                    new ProvideHelp.Command(
                        JONAS_AS_COMMUNITY,
                        HelpProviderType.COMMUNITY,
                        HelpRequests.HELP_REQUEST_ID,
                        "About step 6",
                        aboutStep6)))
        .isInstanceOfSatisfying(
            AnswerDoesNotMatchRequest.class,
            rejection -> assertThat(rejection.rule()).isEqualTo("INV-37"));
    assertNoHelpSaved();
  }

  @DisplayName(
      "11 pictures -> TooManyPictures passes through unchanged (rule INV-38) -- B3-S02 US-CA-03 INV-38")
  @Test
  void tooManyPicturesPassesThrough() {
    List<URI> elevenPhotos =
        IntStream.rangeClosed(1, 11)
            .mapToObj(i -> URI.create("https://larder.org/media/images/photo-" + i))
            .toList();
    PreparationStepExplanation withElevenPhotos =
        new PreparationStepExplanation(
            HelpRequests.HOLLANDAISE, HelpRequests.STEP_4, "Add the butter slowly", elevenPhotos);

    assertThatThrownBy(
            () ->
                useCase.execute(
                    new ProvideHelp.Command(
                        JONAS_AS_COMMUNITY,
                        HelpProviderType.COMMUNITY,
                        HelpRequests.HELP_REQUEST_ID,
                        "Butter",
                        withElevenPhotos)))
        .isInstanceOfSatisfying(
            TooManyPictures.class, rejection -> assertThat(rejection.rule()).isEqualTo("INV-38"));
    assertNoHelpSaved();
  }

  @DisplayName(
      "request sent only to the Community; Marco (chef and community member, so he may read it) answers as CHEF -> ProviderNotAsked passes through unchanged -- B3-S02 US-CA-03 INV-01 (caller changed for SEC-26, user 2026-12-11)")
  @Test
  void providerNotAskedPassesThrough() {
    InMemoryHelpRequestRepository onlyCommunityAsked = new InMemoryHelpRequestRepository();
    onlyCommunityAsked.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY));
    ProvideHelp provideHelp =
        new ProvideHelp(
            onlyCommunityAsked, () -> HelpRequests.HELP_ID.value(), HelpRequests.FRIDAY_18_10);
    Actor marcoAsChefAndCommunity =
        new Actor(HelpRequests.MARCO, Set.of(Role.CHEF, Role.COMMUNITY), false);

    assertThatThrownBy(
            () ->
                provideHelp.execute(
                    new ProvideHelp.Command(
                        marcoAsChefAndCommunity,
                        HelpProviderType.CHEF,
                        HelpRequests.HELP_REQUEST_ID,
                        "Warm the bowl",
                        HelpRequests.BUTTER_WITH_THREE_PHOTOS)))
        .isInstanceOf(ProviderNotAsked.class);
    assertThat(onlyCommunityAsked.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .isEmpty();
  }

  @DisplayName(
      "request sent only to Grandma Avatar; Jonas (community, may not read it) answers -> HelpRequestNotFound, as for an unknown id; the same after Lena cancelled it (no INVALID_STATE) -- B3-S02 US-CA-03 SEC-18 ADR0013 OWASP-API1 SEC-26")
  @Test
  void aCallerWhoMayNotReadTheRequestFindsNoRequest() {
    InMemoryHelpRequestRepository onlyGrandmaAsked = new InMemoryHelpRequestRepository();
    HelpRequest grandmaOnly = HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR);
    onlyGrandmaAsked.save(grandmaOnly);
    ProvideHelp provideHelp =
        new ProvideHelp(
            onlyGrandmaAsked, () -> HelpRequests.HELP_ID.value(), HelpRequests.FRIDAY_18_10);

    assertThatThrownBy(() -> provideHelp.execute(answerFrom(JONAS_AS_COMMUNITY)))
        .isInstanceOf(HelpRequestNotFound.class);
    HelpRequest cancelled = onlyGrandmaAsked.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    cancelled.cancel(Optional.empty(), HelpRequests.FRIDAY_18_10);
    onlyGrandmaAsked.save(cancelled);
    assertThatThrownBy(() -> provideHelp.execute(answerFrom(JONAS_AS_COMMUNITY)))
        .isInstanceOf(HelpRequestNotFound.class);
    assertThat(onlyGrandmaAsked.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .isEmpty();
  }

  @DisplayName(
      "Jonas (community) answers a request sent only to Grandma Avatar -> HelpRequestNotReadable (the request exists); an unknown id -> HelpRequestNotFound, not HelpRequestNotReadable -- B3-S02 US-CA-03 SEC-18 ADR0013 OWASP-A09 SEC-26 SEC-27")
  @Test
  void anUnreadableRequestIsToldApartFromAnUnknownOne() {
    InMemoryHelpRequestRepository onlyGrandmaAsked = new InMemoryHelpRequestRepository();
    onlyGrandmaAsked.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.GRANDMA_AVATAR));
    ProvideHelp provideHelp =
        new ProvideHelp(
            onlyGrandmaAsked, () -> HelpRequests.HELP_ID.value(), HelpRequests.FRIDAY_18_10);
    HelpRequestId unknown =
        new HelpRequestId(UUID.fromString("00000000-0000-7000-8000-000000000009"));

    assertThatThrownBy(() -> provideHelp.execute(answerFrom(JONAS_AS_COMMUNITY)))
        .isInstanceOf(HelpRequestNotReadable.class);
    assertThatThrownBy(
            () ->
                provideHelp.execute(
                    new ProvideHelp.Command(
                        JONAS_AS_COMMUNITY,
                        HelpProviderType.COMMUNITY,
                        unknown,
                        "Warm the bowl",
                        HelpRequests.BUTTER_WITH_THREE_PHOTOS)))
        .isInstanceOf(HelpRequestNotFound.class)
        .isNotInstanceOf(HelpRequestNotReadable.class);
  }

  @DisplayName(
      "a CANCELLED request -> InvalidHelpRequestState passes through unchanged -- B3-S02 US-CA-03 lifecycle")
  @Test
  void invalidStatePassesThrough() {
    InMemoryHelpRequestRepository withCancelledRequest = new InMemoryHelpRequestRepository();
    HelpRequest open = HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY);
    withCancelledRequest.save(
        HelpRequest.reconstitute(
            open.id(),
            open.requester(),
            open.title(),
            open.description(),
            open.type(),
            open.recipe(),
            open.howToStep(),
            null,
            null,
            null,
            List.of(),
            open.askedProviders(),
            HelpRequestStatus.CANCELLED,
            List.of(),
            List.of(),
            0L));
    ProvideHelp provideHelp =
        new ProvideHelp(
            withCancelledRequest, () -> HelpRequests.HELP_ID.value(), HelpRequests.FRIDAY_18_10);

    assertThatThrownBy(() -> provideHelp.execute(answerFrom(JONAS_AS_COMMUNITY)))
        .isInstanceOf(InvalidHelpRequestState.class);
    assertThat(withCancelledRequest.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .isEmpty();
  }

  @DisplayName(
      "another writer saves first (Mia answers in between) -> the use case reloads and retries once: both Jonas's and Mia's Helps are stored -- B3-S02 US-CA-03 ADR0010 QS-10")
  @Test
  void conflictIsRetriedOnce() {
    helpRequests.interleave(this::miaAnswersMeanwhile);

    useCase.execute(answerFrom(JONAS_AS_COMMUNITY));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .extracting(help -> help.provider().orElseThrow())
        .containsExactlyInAnyOrder(HelpRequests.MIA, HelpRequests.JONAS);
  }

  /** Another writer: Mia answers the same request and saves first. */
  private void miaAnswersMeanwhile() {
    HelpRequest meanwhile = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    HelpRequests.communityMemberExplainsStep4(
        meanwhile, HelpRequests.OTHER_HELP_ID, HelpRequests.MIA);
    helpRequests.save(meanwhile);
  }

  @DisplayName(
      "the retry conflicts too -> ConcurrencyConflict propagates; only the other writers' changes are stored -- B3-S02 US-CA-03 ADR0010")
  @Test
  void secondConflictPropagates() {
    helpRequests.interleave(
        () -> {
          miaAnswersMeanwhile();
          helpRequests.interleave(this::samAnswersMeanwhile);
        });

    assertThatThrownBy(() -> useCase.execute(answerFrom(JONAS_AS_COMMUNITY)))
        .isInstanceOf(ConcurrencyConflict.class);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .extracting(help -> help.provider().orElseThrow())
        .containsExactlyInAnyOrder(HelpRequests.MIA, SAM);
  }

  static final CookId SAM = new CookId(UUID.fromString("5e6f7a8b-9c0d-4e1f-8a2b-3c4d5e6f7a81"));

  /** A third writer: Community member Sam answers and saves first during the retry. */
  private void samAnswersMeanwhile() {
    HelpRequest meanwhile = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    HelpRequests.communityMemberExplainsStep4(
        meanwhile, new HelpId(UUID.fromString("6f7a8b9c-0d1e-4f2a-9b3c-4d5e6f7a8b92")), SAM);
    helpRequests.save(meanwhile);
  }

  @DisplayName(
      "an actor without role community (only cook) -> NotAuthorized before the request is loaded, nothing saved -- B3-S02 US-CA-03 ADR0013")
  @Test
  void actorWithoutCommunityRoleIsRefused() {
    Actor cookOnly = new Actor(HelpRequests.JONAS, Set.of(Role.COOK), false);
    HelpRequestId unknown =
        new HelpRequestId(UUID.fromString("00000000-0000-7000-8000-000000000009"));

    assertThatThrownBy(
            () ->
                useCase.execute(
                    new ProvideHelp.Command(
                        cookOnly,
                        HelpProviderType.COMMUNITY,
                        unknown,
                        "Warm the bowl",
                        HelpRequests.BUTTER_WITH_THREE_PHOTOS)))
        .isInstanceOf(NotAuthorized.class);
    assertNoHelpSaved();
  }

  @DisplayName(
      "Jonas (role community) answers stating provider type GRANDMA_AVATAR -> NotAuthorized before the request is loaded, nothing saved -- B3-S02 US-CA-03 ADR0013")
  @Test
  void communityMemberCannotAnswerAsGrandmaAvatar() {
    assertThatThrownBy(
            () -> useCase.execute(answerAs(JONAS_AS_COMMUNITY, HelpProviderType.GRANDMA_AVATAR)))
        .isInstanceOf(NotAuthorized.class);
    assertNoHelpSaved();
  }

  static ProvideHelp.Command answerAs(Actor actor, HelpProviderType providerType) {
    return new ProvideHelp.Command(
        actor,
        providerType,
        HelpRequests.HELP_REQUEST_ID,
        "Warm the bowl",
        HelpRequests.BUTTER_WITH_THREE_PHOTOS);
  }

  @DisplayName(
      "an actor without role chef (cook and community) stating provider type CHEF -> NotAuthorized before the request is loaded, nothing saved -- B1-S02 US-CA-01b ADR0013 (replaces the increment-3 placeholder, user 2026-12-04)")
  @Test
  void chefAnswersNeedTheChefRole() {
    Actor jonasWithoutChef =
        new Actor(HelpRequests.JONAS, Set.of(Role.COOK, Role.COMMUNITY), false);

    assertThatThrownBy(() -> useCase.execute(answerAs(jonasWithoutChef, HelpProviderType.CHEF)))
        .isInstanceOf(NotAuthorized.class);
    assertNoHelpSaved();
  }

  @DisplayName(
      "Jonas (role community) proposes yogurt on Lena's ingredient request -> the help id is returned; the saved Help holds the Substitutes; HelpProvided is saved with it -- B2-S02 US-CA-02 cmd Provide Help")
  @Test
  void communityMemberProposesSubstitutes() {
    helpRequests.clear();
    helpRequests.save(HelpRequests.lenaAsksForASubstitute(HelpProviderType.COMMUNITY));
    Substitutes yogurt =
        new Substitutes(HelpRequests.TOMATO_SOUP, List.of(HelpRequests.gramsOf("yogurt", "200")));

    HelpId id = ingredientUseCase.execute(jonasProposes(yogurt));

    assertThat(id).isEqualTo(HelpRequests.OTHER_HELP_ID);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            saved ->
                assertThat(saved.helps())
                    .singleElement()
                    .extracting(Help::answer)
                    .isEqualTo(yogurt));
    assertThat(helpRequests.recordedEvents()).last().isInstanceOf(HelpProvided.class);
  }

  @DisplayName(
      "an answer with no substitute -> NoSubstituteProposed passes through unchanged (rule INV-12), no Help saved -- B2-S02 US-CA-02 INV-12")
  @Test
  void noSubstituteProposedPassesThrough() {
    helpRequests.clear();
    helpRequests.save(HelpRequests.lenaAsksForASubstitute(HelpProviderType.COMMUNITY));

    assertThatThrownBy(
            () ->
                ingredientUseCase.execute(
                    jonasProposes(new Substitutes(HelpRequests.TOMATO_SOUP, List.of()))))
        .isInstanceOfSatisfying(
            NoSubstituteProposed.class,
            rejection -> assertThat(rejection.rule()).isEqualTo("INV-12"));
    assertNoHelpSaved();
  }

  @DisplayName(
      "substitutes for another ingredient -> AnswerDoesNotMatchRequest passes through unchanged (rule INV-37), no Help saved -- B2-S02 US-CA-02 INV-37")
  @Test
  void substitutesForAnotherIngredientPassThrough() {
    helpRequests.clear();
    helpRequests.save(HelpRequests.lenaAsksForASubstitute(HelpProviderType.COMMUNITY));
    Substitute forBacon =
        new Substitute(
            new IngredientId(UUID.fromString("5b1f0a2e-7c3d-4e8f-9a6b-1d2c3e4f5a6b")),
            HelpRequests.gramsOf("yogurt", "200").substituteIngredients());

    assertThatThrownBy(
            () ->
                ingredientUseCase.execute(
                    jonasProposes(new Substitutes(HelpRequests.TOMATO_SOUP, List.of(forBacon)))))
        .isInstanceOfSatisfying(
            AnswerDoesNotMatchRequest.class,
            rejection -> assertThat(rejection.rule()).isEqualTo("INV-37"));
    assertNoHelpSaved();
  }

  @DisplayName(
      "Lena rejected yogurt; Jonas proposes yogurt -> SubstituteRejectedBefore passes through unchanged (rule INV-15), no further Help saved -- B3-S05 US-CA-02 INV-15")
  @Test
  void substituteRejectedBeforePassesThrough() {
    helpRequests.clear();
    HelpRequest request =
        HelpRequests.lenaAsksForASubstitute(
            HelpProviderType.COMMUNITY, HelpProviderType.GRANDMA_AVATAR);
    HelpRequests.grandmaProposes(request, HelpRequests.gramsOf("yogurt", "200"));
    request.reject(HelpRequests.HELP_ID, "too sour", MONDAY_19_00);
    helpRequests.save(request);

    assertThatThrownBy(
            () ->
                ingredientUseCase.execute(
                    jonasProposes(
                        new Substitutes(
                            HelpRequests.TOMATO_SOUP,
                            List.of(HelpRequests.gramsOf("yogurt", "200"))))))
        .isInstanceOfSatisfying(
            SubstituteRejectedBefore.class,
            rejection -> assertThat(rejection.rule()).isEqualTo("INV-15"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().helps())
        .hasSize(1);
  }

  private static HelpRequest lenaAsksTheCommunityAboutBurntChicken() {
    return HelpRequests.lenaAsksAboutBurntChicken(
        Optional.of(HelpRequests.ROAST_CHICKEN),
        HelpRequests.BURNT_CHICKEN_PHOTOS,
        HelpProviderType.COMMUNITY);
  }

  private static ProvideHelp.Command jonasMitigates(CatastropheMitigation answer) {
    return new ProvideHelp.Command(
        JONAS_AS_COMMUNITY,
        HelpProviderType.COMMUNITY,
        HelpRequests.HELP_REQUEST_ID,
        "Save the chicken",
        answer);
  }

  private static ProvideHelp.Command jonasProposes(Substitutes answer) {
    return new ProvideHelp.Command(
        JONAS_AS_COMMUNITY,
        HelpProviderType.COMMUNITY,
        HelpRequests.HELP_REQUEST_ID,
        "Yogurt",
        answer);
  }

  @DisplayName(
      "Jonas (role community) answers Lena's catastrophe request at 18:50 with a mitigation for Roast chicken (explanation, images [cut-skin, sauce]) -> the help id is returned; the saved Help holds the CatastropheMitigation; HelpProvided is saved with it -- B4-S02 US-CA-04 cmd Provide Help R5.E2 INV-22")
  @Test
  void communityMitigatesACatastrophe() {
    helpRequests.clear();
    helpRequests.save(lenaAsksTheCommunityAboutBurntChicken());
    CatastropheMitigation mitigation =
        new CatastropheMitigation(
            HelpRequests.ROAST_CHICKEN,
            "Cut off the black skin and serve it with a sauce",
            List.of(
                URI.create("https://img.larder.example/cut-skin.jpg"),
                URI.create("https://img.larder.example/sauce.jpg")));

    HelpId id = catastropheUseCase.execute(jonasMitigates(mitigation));

    assertThat(id).isEqualTo(HelpRequests.OTHER_HELP_ID);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            saved ->
                assertThat(saved.helps())
                    .singleElement()
                    .extracting(Help::answer)
                    .isEqualTo(mitigation));
    assertThat(helpRequests.recordedEvents()).last().isInstanceOf(HelpProvided.class);
  }

  @DisplayName(
      "a mitigation naming another recipe (Tomato soup) -> AnswerDoesNotMatchRequest passes through unchanged (rule INV-37), no Help saved -- B4-S02 US-CA-04 INV-37")
  @Test
  void aMitigationForAnotherRecipeIsRefused() {
    helpRequests.clear();
    helpRequests.save(lenaAsksTheCommunityAboutBurntChicken());
    CatastropheMitigation aboutTomatoSoup =
        new CatastropheMitigation(HelpRequests.TOMATO_SOUP, "Add more cream", List.of());

    assertThatThrownBy(() -> catastropheUseCase.execute(jonasMitigates(aboutTomatoSoup)))
        .isInstanceOfSatisfying(
            AnswerDoesNotMatchRequest.class,
            rejection -> assertThat(rejection.rule()).isEqualTo("INV-37"));
    assertNoHelpSaved();
  }

  // increment 4: B1-S02 Provide a Menu (US-CA-01b), INV-40

  @DisplayName(
      "Marco (role chef) answers Lena's meal-plan request as CHEF with a 3-course Menu -> the help id from the id generator is returned; the saved Help by CHEF Marco holds the Menu; HelpProvided is saved with it -- B1-S02 US-CA-01b cmd Provide Help R2.E1")
  @Test
  void marcoAnswersWithAMenu() {
    helpRequests.clear();
    helpRequests.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));

    HelpId id = menuUseCase.execute(marcoProposes(THREE_COURSES));

    assertThat(id).isEqualTo(HelpRequests.HELP_ID);
    HelpRequest saved = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    assertThat(saved.helps())
        .singleElement()
        .satisfies(
            help -> {
              assertThat(help.providerType()).isEqualTo(HelpProviderType.CHEF);
              assertThat(help.provider()).contains(HelpRequests.MARCO);
              assertThat(help.answer()).isEqualTo(THREE_COURSES);
            });
    assertThat(helpRequests.recordedEvents()).last().isInstanceOf(HelpProvided.class);
  }

  /** Thursday 21:00 CET, two hours after Lena asked Marco. */
  static final Clock THURSDAY_21_00 =
      Clock.offset(HelpRequests.THURSDAY_19_00, Duration.ofHours(2));

  static final Actor MARCO_AS_CHEF = new Actor(HelpRequests.MARCO, Set.of(Role.CHEF), false);

  static final MenuProposal THREE_COURSES =
      new MenuProposal(
          "Prepare the soup the day before",
          4,
          Meal.DINNER,
          null,
          List.of(
              new Course(
                  1,
                  "Pumpkin soup",
                  new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a31"))),
              new Course(
                  2,
                  "Mushroom risotto",
                  new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a32"))),
              new Course(
                  3,
                  "Tiramisu",
                  new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a33")))));

  final ProvideHelp menuUseCase =
      new ProvideHelp(helpRequests, () -> HelpRequests.HELP_ID.value(), THURSDAY_21_00);

  static ProvideHelp.Command marcoProposes(MenuProposal menu) {
    return new ProvideHelp.Command(
        MARCO_AS_CHEF,
        HelpProviderType.CHEF,
        HelpRequests.HELP_REQUEST_ID,
        "An Italian evening",
        menu);
  }

  @DisplayName(
      "Ana (role chef) answers the request Lena addressed to Marco -> HelpRequestNotFound: she may not read it, so it does not exist for her (SEC-26; INV-29 stays the domain's), nothing saved -- B1-S02 US-CA-01b INV-29 SEC-18 ADR0013 OWASP-API1 SEC-26")
  @Test
  void anotherChefIsNotAsked() {
    helpRequests.clear();
    helpRequests.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));
    Actor anaAsChef =
        new Actor(
            new CookId(UUID.fromString("39a7aed5-2e50-48c8-8aa6-f3afa9f03f75")),
            Set.of(Role.CHEF),
            false);

    assertThatThrownBy(
            () ->
                menuUseCase.execute(
                    new ProvideHelp.Command(
                        anaAsChef,
                        HelpProviderType.CHEF,
                        HelpRequests.HELP_REQUEST_ID,
                        "Ana's Italian evening",
                        THREE_COURSES)))
        .isInstanceOf(HelpRequestNotFound.class);
    assertNoHelpSaved();
  }

  @DisplayName(
      "a Menu with no course -> NoCourseProposed passes through unchanged (rule INV-32), no Help saved -- B1-S02 US-CA-01b INV-32")
  @Test
  void aMenuWithoutCourseIsRejected() {
    helpRequests.clear();
    helpRequests.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));

    assertThatThrownBy(
            () ->
                menuUseCase.execute(
                    marcoProposes(new MenuProposal("Just cook", 4, Meal.DINNER, null, List.of()))))
        .isInstanceOfSatisfying(
            NoCourseProposed.class, rejection -> assertThat(rejection.rule()).isEqualTo("INV-32"));
    assertNoHelpSaved();
  }

  @DisplayName(
      "a Menu with 11 courses -> TooManyCourses passes through unchanged (rule INV-32), no Help saved -- B1-S02 US-CA-01b INV-32")
  @Test
  void aMenuWithElevenCoursesIsRejected() {
    helpRequests.clear();
    helpRequests.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));
    List<Course> elevenCourses =
        IntStream.rangeClosed(1, 11)
            .mapToObj(
                step ->
                    new Course(
                        step,
                        "Course " + step,
                        new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a31"))))
            .toList();

    assertThatThrownBy(
            () ->
                menuUseCase.execute(
                    marcoProposes(
                        new MenuProposal("A long evening", 4, Meal.DINNER, null, elevenCourses))))
        .isInstanceOfSatisfying(
            TooManyCourses.class, rejection -> assertThat(rejection.rule()).isEqualTo("INV-32"));
    assertNoHelpSaved();
  }

  @DisplayName(
      "a course without a recipe -> CourseRecipeRequired passes through unchanged (rule INV-32), no Help saved -- B1-S02 US-CA-01b INV-32")
  @Test
  void aCourseWithoutRecipeIsRejected() {
    helpRequests.clear();
    helpRequests.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));

    assertThatThrownBy(
            () ->
                menuUseCase.execute(
                    marcoProposes(
                        new MenuProposal(
                            "Simple and good",
                            4,
                            Meal.DINNER,
                            null,
                            List.of(new Course(1, "Green salad", null))))))
        .isInstanceOfSatisfying(
            CourseRecipeRequired.class,
            rejection -> assertThat(rejection.rule()).isEqualTo("INV-32"));
    assertNoHelpSaved();
  }

  @DisplayName(
      "a Menu with a blank note -> TextRequired passes through unchanged (rule INV-40, field note), no Help saved -- B1-S02 US-CA-01b INV-40")
  @Test
  void aMenuWithABlankNoteIsRejected() {
    helpRequests.clear();
    helpRequests.save(
        HelpRequests.lenaAsksMarcoForAMenu(HelpRequests.MOTHER_IN_LAW_VISITING, Optional.empty()));

    assertThatThrownBy(
            () ->
                menuUseCase.execute(
                    marcoProposes(
                        new MenuProposal(" ", 4, Meal.DINNER, null, THREE_COURSES.courses()))))
        .isInstanceOfSatisfying(
            TextRequired.class,
            rejection -> {
              assertThat(rejection.rule()).isEqualTo("INV-40");
              assertThat(rejection.field()).isEqualTo("note");
            });
    assertNoHelpSaved();
  }

  @DisplayName(
      "Jonas answers Lena's step-4 request with a blank answer title -> TextRequired passes through unchanged (rule INV-40, field answerTitle), no Help saved -- B3-S02 US-CA-03 INV-40")
  @Test
  void aBlankAnswerTitleIsRejected() {
    assertThatThrownBy(
            () ->
                useCase.execute(
                    new ProvideHelp.Command(
                        JONAS_AS_COMMUNITY,
                        HelpProviderType.COMMUNITY,
                        HelpRequests.HELP_REQUEST_ID,
                        "  ",
                        HelpRequests.BUTTER_WITH_THREE_PHOTOS)))
        .isInstanceOfSatisfying(
            TextRequired.class,
            rejection -> {
              assertThat(rejection.rule()).isEqualTo("INV-40");
              assertThat(rejection.field()).isEqualTo("answerTitle");
            });
    assertNoHelpSaved();
  }

  // increment 4: planned item from step 8, moved here in step 9 (user 2026-12-07)

  @DisplayName(
      "Jonas states provider type GRANDMA_AVATAR -> NotAuthorized (code NOT_AUTHORIZED) whose message says the provider type is not admitted through the API, not 'needs role COMMUNITY' -- B3-S02 US-CA-03 ADR0013")
  @Test
  void grandmaOverTheApiIsRefusedWithItsReason() {
    assertThatThrownBy(
            () -> useCase.execute(answerAs(JONAS_AS_COMMUNITY, HelpProviderType.GRANDMA_AVATAR)))
        .isInstanceOfSatisfying(
            NotAuthorized.class,
            refusal -> {
              assertThat(refusal.code()).isEqualTo("NOT_AUTHORIZED");
              assertThat(refusal.getMessage())
                  .contains("GRANDMA_AVATAR")
                  .contains("not admitted through the API")
                  .doesNotContain("needs role");
            });
    assertNoHelpSaved();
  }
}
