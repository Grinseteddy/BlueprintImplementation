package org.larder.cookingassistance.adapter.in.rest;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.larder.cookingassistance.adapter.in.rest.generated.model.Answer;
import org.larder.cookingassistance.adapter.in.rest.generated.model.Help;
import org.larder.cookingassistance.adapter.in.rest.generated.model.HelpCreate;
import org.larder.cookingassistance.adapter.in.rest.generated.model.HelpLink;
import org.larder.cookingassistance.adapter.in.rest.generated.model.HelpPage;
import org.larder.cookingassistance.adapter.in.rest.generated.model.Rejection;
import org.larder.cookingassistance.application.AcceptHelp;
import org.larder.cookingassistance.application.Actor;
import org.larder.cookingassistance.application.HelpFilter;
import org.larder.cookingassistance.application.HelpView;
import org.larder.cookingassistance.application.Page;
import org.larder.cookingassistance.application.ProvideHelp;
import org.larder.cookingassistance.application.RejectHelp;
import org.larder.cookingassistance.domain.helprequest.CatastropheMitigation;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.Course;
import org.larder.cookingassistance.domain.helprequest.HelpAnswer;
import org.larder.cookingassistance.domain.helprequest.HelpId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HowToStepId;
import org.larder.cookingassistance.domain.helprequest.IngredientId;
import org.larder.cookingassistance.domain.helprequest.Meal;
import org.larder.cookingassistance.domain.helprequest.MenuProposal;
import org.larder.cookingassistance.domain.helprequest.PreparationStepExplanation;
import org.larder.cookingassistance.domain.helprequest.RecipeId;
import org.larder.cookingassistance.domain.helprequest.Substitute;
import org.larder.cookingassistance.domain.helprequest.SubstituteIngredient;
import org.larder.cookingassistance.domain.helprequest.Substitutes;
import org.larder.cookingassistance.domain.helprequest.Unit;
import org.springframework.lang.Nullable;

/** Maps the Helps DTOs of the OpenAPI contract to commands and results to responses. */
final class HelpMapper {

  private HelpMapper() {}

  static ProvideHelp.Command toCommand(Actor actor, HelpRequestId helpRequestId, HelpCreate body) {
    return new ProvideHelp.Command(
        actor,
        HelpVocabulary.toDomain(body.getHelpProviderType()),
        helpRequestId,
        body.getAnswerTitle(),
        toAnswer(body.getAnswer()));
  }

  /** Every kind of answer the spec names: explanations, substitutes, mitigations and Menus. */
  private static HelpAnswer toAnswer(Answer answer) {
    return switch (answer) {
      case org.larder.cookingassistance.adapter.in.rest.generated.model.PreparationStepExplanation
              explanation ->
          new PreparationStepExplanation(
              new RecipeId(explanation.getRecipe()),
              new HowToStepId(explanation.getHowToStep()),
              explanation.getDescription(),
              pictures(explanation.getImages()));
      case org.larder.cookingassistance.adapter.in.rest.generated.model.Substitutes substitutes ->
          new Substitutes(
              new RecipeId(substitutes.getRecipe()),
              substitutes.getSubstitute().stream().map(HelpMapper::toSubstitute).toList());
      case org.larder.cookingassistance.adapter.in.rest.generated.model.CatastropheMitigation
              mitigation ->
          new CatastropheMitigation(
              // INV-37: a mitigation may name no recipe
              Optional.ofNullable(mitigation.getRecipe()).map(RecipeId::new).orElse(null),
              mitigation.getExplanation(),
              pictures(mitigation.getImages()));
      case org.larder.cookingassistance.adapter.in.rest.generated.model.MenuProposal menu ->
          new MenuProposal(
              menu.getNote(),
              menu.getServings(),
              Meal.valueOf(menu.getMeal().getValue()),
              menu.getHowToServe(),
              menu.getCourse().stream().map(HelpMapper::toCourse).toList());
      default -> throw new NotImplemented("provideHelp with " + answer.getClass().getSimpleName());
    };
  }

  /** Images are optional in the spec: no images, no pictures. */
  private static List<URI> pictures(@Nullable List<URI> images) {
    return Objects.requireNonNullElse(images, List.of());
  }

  // INV-32: each course names its dish and recipe; courses served together share a step
  private static Course toCourse(
      org.larder.cookingassistance.adapter.in.rest.generated.model.Course course) {
    return new Course(
        course.getStep(), course.getMeal().getDish(), new RecipeId(course.getMeal().getRecipe()));
  }

  private static Substitute toSubstitute(
      org.larder.cookingassistance.adapter.in.rest.generated.model.Substitute substitute) {
    return new Substitute(
        new IngredientId(substitute.getIngredient()),
        substitute.getSubstituteIngredients().stream()
            .map(HelpMapper::toSubstituteIngredient)
            .toList());
  }

  private static SubstituteIngredient toSubstituteIngredient(
      org.larder.cookingassistance.adapter.in.rest.generated.model.SubstituteIngredient
          ingredient) {
    return new SubstituteIngredient(
        ingredient.getName(), ingredient.getValue(), Unit.valueOf(ingredient.getUnit().name()));
  }

  static AcceptHelp.Command toAcceptance(Actor actor, HelpRequestId helpRequestId, HelpId helpId) {
    return new AcceptHelp.Command(actor, helpRequestId, helpId);
  }

  static RejectHelp.Command toRejection(
      Actor actor, HelpRequestId helpRequestId, HelpId helpId, Rejection body) {
    // F3: nextChef belongs to menu requests (increment 4)
    if (body.getNextChef() != null) {
      throw new NotImplemented("rejectHelp nextChef");
    }
    return new RejectHelp.Command(actor, helpRequestId, helpId, body.getNote());
  }

  static HelpLink toLink(String publicBaseUrl, HelpRequestId helpRequestId, HelpId helpId) {
    return new HelpLink(
        Links.absolute(
            publicBaseUrl,
            "/help-requests/{helpRequestId}/helps/{helpId}",
            helpRequestId.value(),
            helpId.value()));
  }

  /** An absent query parameter does not narrow the list. */
  static HelpFilter toFilter(
      @Nullable UUID helpProvider,
      @Nullable org.larder.cookingassistance.adapter.in.rest.generated.model.HelpType type) {
    return new HelpFilter(
        Optional.ofNullable(helpProvider).map(CookId::new),
        Optional.ofNullable(type).map(HelpVocabulary::toDomain));
  }

  static HelpPage toPage(Page<HelpView> page) {
    return new HelpPage(page.items().stream().map(HelpMapper::toResponse).toList())
        .nextCursor(Cursors.next(page, view -> view.id().value()));
  }

  static Help toResponse(HelpView view) {
    return new Help(
            view.id().value(),
            view.helpRequest().value(),
            view.helpRequester().value(),
            view.answerTitle(),
            HelpVocabulary.toContract(view.provider().type()),
            toContractAnswer(view.answer()),
            view.accepted())
        .helpProvider(view.provider().person().map(CookId::value).orElse(null))
        .rejectionNote(view.rejectionNote().orElse(null));
  }

  private static Answer toContractAnswer(HelpAnswer answer) {
    return switch (answer) {
      case PreparationStepExplanation explanation -> toContractExplanation(explanation);
      case Substitutes substitutes -> toContractSubstitutes(substitutes);
      case CatastropheMitigation mitigation -> toContractMitigation(mitigation);
      case MenuProposal menu -> toContractMenu(menu);
    };
  }

  private static Answer toContractMitigation(CatastropheMitigation answer) {
    return new org.larder.cookingassistance.adapter.in.rest.generated.model.CatastropheMitigation(
            org.larder.cookingassistance.adapter.in.rest.generated.model.CatastropheMitigation
                .AnswerTypeEnum.STEPS_TO_MITIGATE_CATASTROPHE,
            answer.explanation())
        .recipe(answer.recipe() == null ? null : answer.recipe().value())
        .images(OptionalArrays.absentWhenEmpty(answer.images()));
  }

  private static Answer toContractMenu(MenuProposal answer) {
    return new org.larder.cookingassistance.adapter.in.rest.generated.model.MenuProposal(
            org.larder.cookingassistance.adapter.in.rest.generated.model.MenuProposal.AnswerTypeEnum
                .MENU_PROPOSAL,
            answer.note(),
            answer.servings(),
            org.larder.cookingassistance.adapter.in.rest.generated.model.Meal.fromValue(
                answer.meal().name()),
            answer.courses().stream().map(HelpMapper::toContractCourse).toList())
        .howToServe(answer.howToServe());
  }

  private static org.larder.cookingassistance.adapter.in.rest.generated.model.Course
      toContractCourse(Course course) {
    return new org.larder.cookingassistance.adapter.in.rest.generated.model.Course(
        course.step(),
        new org.larder.cookingassistance.adapter.in.rest.generated.model.CourseMeal(
                course.recipe().value())
            .dish(course.dish()));
  }

  private static Answer toContractExplanation(PreparationStepExplanation answer) {
    return new org.larder.cookingassistance.adapter.in.rest.generated.model
            .PreparationStepExplanation(
            org.larder.cookingassistance.adapter.in.rest.generated.model.PreparationStepExplanation
                .AnswerTypeEnum.PREPARATION_STEP_EXPLANATION,
            answer.recipe().value(),
            answer.howToStep().value(),
            answer.description())
        .images(OptionalArrays.absentWhenEmpty(answer.images()));
  }

  private static Answer toContractSubstitutes(Substitutes answer) {
    return new org.larder.cookingassistance.adapter.in.rest.generated.model.Substitutes(
        org.larder.cookingassistance.adapter.in.rest.generated.model.Substitutes.AnswerTypeEnum
            .INGREDIENT_SUBSTITUTE,
        answer.recipe().value(),
        answer.substitute().stream().map(HelpMapper::toContractSubstitute).toList());
  }

  private static org.larder.cookingassistance.adapter.in.rest.generated.model.Substitute
      toContractSubstitute(Substitute substitute) {
    return new org.larder.cookingassistance.adapter.in.rest.generated.model.Substitute(
        substitute.ingredient().value(),
        substitute.substituteIngredients().stream()
            .map(HelpMapper::toContractSubstituteIngredient)
            .toList());
  }

  private static org.larder.cookingassistance.adapter.in.rest.generated.model.SubstituteIngredient
      toContractSubstituteIngredient(SubstituteIngredient ingredient) {
    return new org.larder.cookingassistance.adapter.in.rest.generated.model.SubstituteIngredient(
        ingredient.name(),
        ingredient.value(),
        org.larder.cookingassistance.adapter.in.rest.generated.model.Unit.valueOf(
            ingredient.unit().name()));
  }
}
