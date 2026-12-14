package org.larder.cookingassistance.adapter.in.rest;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.larder.cookingassistance.adapter.in.rest.generated.model.AskedProvider;
import org.larder.cookingassistance.adapter.in.rest.generated.model.Cancellation;
import org.larder.cookingassistance.adapter.in.rest.generated.model.HelpRequest;
import org.larder.cookingassistance.adapter.in.rest.generated.model.HelpRequestCreate;
import org.larder.cookingassistance.adapter.in.rest.generated.model.HelpRequestLink;
import org.larder.cookingassistance.adapter.in.rest.generated.model.HelpRequestPage;
import org.larder.cookingassistance.adapter.in.rest.generated.model.HelpRequestStatus;
import org.larder.cookingassistance.adapter.in.rest.generated.model.Note;
import org.larder.cookingassistance.adapter.in.rest.generated.model.ProviderState;
import org.larder.cookingassistance.application.Actor;
import org.larder.cookingassistance.application.CancelHelpRequest;
import org.larder.cookingassistance.application.HelpRequestFilter;
import org.larder.cookingassistance.application.HelpRequestView;
import org.larder.cookingassistance.application.Page;
import org.larder.cookingassistance.application.PreviousNote;
import org.larder.cookingassistance.application.RequestHelpWithCatastrophe;
import org.larder.cookingassistance.application.RequestHelpWithIngredient;
import org.larder.cookingassistance.application.RequestHelpWithMealPlan;
import org.larder.cookingassistance.application.RequestHelpWithPreparationStep;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HowToStepId;
import org.larder.cookingassistance.domain.helprequest.IngredientId;
import org.larder.cookingassistance.domain.helprequest.Occasion;
import org.larder.cookingassistance.domain.helprequest.RecipeId;
import org.springframework.lang.Nullable;

/** Maps the Help Requests DTOs of the OpenAPI contract to commands and results to responses. */
final class HelpRequestMapper {

  private HelpRequestMapper() {}

  static RequestHelpWithPreparationStep.Command toPreparationStepCommand(
      Actor actor, HelpRequestCreate body) {
    return new RequestHelpWithPreparationStep.Command(
        actor,
        body.getTitle(),
        body.getDescription(),
        new RecipeId(body.getRecipe()),
        new HowToStepId(body.getHowToStep()),
        preferredProviders(body));
  }

  static RequestHelpWithIngredient.Command toIngredientCommand(
      Actor actor, HelpRequestCreate body) {
    return new RequestHelpWithIngredient.Command(
        actor,
        body.getTitle(),
        body.getDescription(),
        new RecipeId(body.getRecipe()),
        new IngredientId(body.getIngredient()),
        body.getIngredientName(),
        body.getSubstituteRequirements(),
        preferredProviders(body));
  }

  static RequestHelpWithCatastrophe.Command toCatastropheCommand(
      Actor actor, HelpRequestCreate body) {
    return new RequestHelpWithCatastrophe.Command(
        actor,
        body.getTitle(),
        body.getDescription(),
        Optional.ofNullable(body.getRecipe()).map(RecipeId::new),
        // INV-19: no pictures given, no pictures
        OptionalArrays.emptyWhenAbsent(body.getPictures()),
        preferredProviders(body));
  }

  static RequestHelpWithMealPlan.Command toMealPlanCommand(Actor actor, HelpRequestCreate body) {
    return new RequestHelpWithMealPlan.Command(
        actor,
        body.getTitle(),
        body.getDescription(),
        toOccasion(body.getOccasion()),
        new CookId(body.getChef()),
        Optional.ofNullable(body.getReviewOf()));
  }

  // INV-27: the Occasion as the Cook gives it, the time with the Cook's offset (decided 2026-12-02)
  private static Occasion toOccasion(
      org.larder.cookingassistance.adapter.in.rest.generated.model.Occasion occasion) {
    return new Occasion(
        occasion.getName(),
        occasion.getDateTime(),
        occasion.getGuests(),
        OptionalArrays.emptyWhenAbsent(occasion.getDietaryNeeds()),
        occasion.getBudget(),
        occasion.getTastes());
  }

  private static Set<HelpProviderType> preferredProviders(HelpRequestCreate body) {
    return body.getPreferredProvider().stream()
        .map(HelpVocabulary::toDomain)
        .collect(Collectors.toSet());
  }

  static CancelHelpRequest.Command toCommand(
      Actor actor, HelpRequestId helpRequestId, Cancellation body) {
    return new CancelHelpRequest.Command(
        actor, helpRequestId, Optional.ofNullable(body).map(Cancellation::getNote));
  }

  static HelpRequestLink toLink(String publicBaseUrl, HelpRequestId id) {
    return new HelpRequestLink(
        id.value(), Links.absolute(publicBaseUrl, "/help-requests/{helpRequestId}", id.value()));
  }

  /** An absent query parameter does not narrow the list. */
  static HelpRequestFilter toFilter(
      @Nullable UUID requester,
      @Nullable HelpRequestStatus status,
      @Nullable org.larder.cookingassistance.adapter.in.rest.generated.model.HelpType type) {
    return new HelpRequestFilter(
        Optional.ofNullable(requester).map(CookId::new),
        Optional.ofNullable(status).map(HelpRequestMapper::domainStatus),
        Optional.ofNullable(type).map(HelpVocabulary::toDomain));
  }

  static HelpRequestPage toPage(Page<HelpRequestView> page, String publicBaseUrl) {
    return new HelpRequestPage(
            page.items().stream().map(view -> toResponse(view, publicBaseUrl)).toList())
        .nextCursor(Cursors.next(page, view -> view.id().value()));
  }

  // INV-27: the Occasion as the Cook gave it, with its offset; optional fields absent
  private static org.larder.cookingassistance.adapter.in.rest.generated.model.Occasion toContract(
      Occasion occasion) {
    if (occasion == null) {
      return null;
    }
    return new org.larder.cookingassistance.adapter.in.rest.generated.model.Occasion(
            occasion.dateTime(), occasion.guests())
        .name(occasion.name())
        .dietaryNeeds(OptionalArrays.absentWhenEmpty(occasion.dietaryNeeds()))
        .budget(occasion.budget())
        .tastes(occasion.tastes());
  }

  static HelpRequest toResponse(HelpRequestView view, String publicBaseUrl) {
    List<AskedProvider> asked =
        view.askedProviders().stream()
            .map(
                provider ->
                    new AskedProvider(
                            HelpVocabulary.toContract(provider.providerType()),
                            provider.deadline().atOffset(ZoneOffset.UTC),
                            ProviderState.fromValue(provider.state().name()))
                        // INV-29: the provider asked by name (a Chef), absent for the others
                        .provider(provider.provider().map(CookId::value).orElse(null)))
            .toList();
    HelpRequest response =
        new HelpRequest(
                view.id().value(),
                view.requester().value(),
                view.title(),
                HelpVocabulary.toContract(view.type()),
                view.description(),
                view.preferredProviders().stream()
                    .map(HelpVocabulary::toContract)
                    .collect(Collectors.toSet()),
                asked,
                HelpRequestStatus.fromValue(view.status().name()))
            .recipe(view.recipe() == null ? null : view.recipe().value())
            .howToStep(view.howToStep() == null ? null : view.howToStep().value())
            .ingredient(view.ingredient() == null ? null : view.ingredient().value())
            .ingredientName(view.ingredientName())
            .substituteRequirements(view.substituteRequirements())
            .pictures(OptionalArrays.absentWhenEmpty(view.pictures()))
            .chef(view.chef() == null ? null : view.chef().value())
            .occasion(toContract(view.occasion()))
            .reviewOf(view.reviewOf().orElse(null))
            .helpsLink(
                Links.absolute(
                    publicBaseUrl, "/help-requests/{helpRequestId}/helps", view.id().value()));
    view.acceptedHelp()
        .ifPresent(
            help ->
                response.acceptedHelpLink(
                    HelpMapper.toLink(publicBaseUrl, view.id(), help).getHelpLink()));
    return response
        .suggestedProviders(
            OptionalArrays.absentWhenEmpty(
                view.suggestedProviders().stream().map(HelpVocabulary::toContract).toList()))
        .notes(
            OptionalArrays.absentWhenEmpty(
                view.notes().stream().map(HelpRequestMapper::toNote).toList()))
        .previousNotes(
            OptionalArrays.absentWhenEmpty(
                view.previousNotes().stream()
                    .map(previous -> toPreviousNote(publicBaseUrl, previous))
                    .toList()));
  }

  private static Note toNote(org.larder.cookingassistance.domain.helprequest.Note note) {
    return new Note(
        Note.KindEnum.fromValue(note.kind().name()),
        note.text(),
        note.writtenAt().atOffset(ZoneOffset.UTC));
  }

  /** A note of an earlier request links to the request it was written on. */
  private static Note toPreviousNote(String publicBaseUrl, PreviousNote previous) {
    return toNote(previous.note())
        .helpRequestLink(toLink(publicBaseUrl, previous.helpRequest()).getHelpRequestLink());
  }

  private static org.larder.cookingassistance.domain.helprequest.HelpRequestStatus domainStatus(
      HelpRequestStatus status) {
    return org.larder.cookingassistance.domain.helprequest.HelpRequestStatus.valueOf(status.name());
  }
}
