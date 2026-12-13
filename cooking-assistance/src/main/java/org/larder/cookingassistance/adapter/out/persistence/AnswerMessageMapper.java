package org.larder.cookingassistance.adapter.out.persistence;

import java.net.URI;
import org.larder.cookingassistance.adapter.messaging.generated.Answer;
import org.larder.cookingassistance.adapter.messaging.generated.CatastropheMitigation;
import org.larder.cookingassistance.adapter.messaging.generated.CatastropheMitigationAnswerType;
import org.larder.cookingassistance.adapter.messaging.generated.Course;
import org.larder.cookingassistance.adapter.messaging.generated.CourseMeal;
import org.larder.cookingassistance.adapter.messaging.generated.MealType;
import org.larder.cookingassistance.adapter.messaging.generated.MenuProposal;
import org.larder.cookingassistance.adapter.messaging.generated.MenuProposalAnswerType;
import org.larder.cookingassistance.adapter.messaging.generated.PreparationStepExplanation;
import org.larder.cookingassistance.adapter.messaging.generated.PreparationStepExplanationAnswerType;
import org.larder.cookingassistance.adapter.messaging.generated.Substitute;
import org.larder.cookingassistance.adapter.messaging.generated.SubstituteIngredient;
import org.larder.cookingassistance.adapter.messaging.generated.Substitutes;
import org.larder.cookingassistance.adapter.messaging.generated.SubstitutesAnswerType;
import org.larder.cookingassistance.adapter.messaging.generated.Unit;
import org.larder.cookingassistance.domain.helprequest.HelpAnswer;

/** Turns a Help's answer into the message model generated from the AsyncAPI spec. */
final class AnswerMessageMapper {

  private AnswerMessageMapper() {}

  /** The answer in its AsyncAPI shape, one message type per kind of answer. */
  static Answer toMessage(HelpAnswer answer) {
    return switch (answer) {
      case org.larder.cookingassistance.domain.helprequest.PreparationStepExplanation explanation ->
          new PreparationStepExplanation(
              PreparationStepExplanationAnswerType.PREPARATION_STEP_EXPLANATION,
              explanation.recipe().value(),
              explanation.howToStep().value(),
              explanation.description(),
              OptionalArrays.absentWhenEmpty(
                  explanation.images().stream().map(URI::toString).toList()),
              null);
      case org.larder.cookingassistance.domain.helprequest.Substitutes substitutes ->
          new Substitutes(
              SubstitutesAnswerType.INGREDIENT_SUBSTITUTE,
              substitutes.recipe().value(),
              substitutes.substitute().stream().map(AnswerMessageMapper::substitute).toList(),
              null);
      case org.larder.cookingassistance.domain.helprequest.CatastropheMitigation mitigation ->
          new CatastropheMitigation(
              CatastropheMitigationAnswerType.STEPS_TO_MITIGATE_CATASTROPHE,
              // INV-37: a mitigation may name no recipe
              mitigation.recipe() == null ? null : mitigation.recipe().value(),
              mitigation.explanation(),
              OptionalArrays.absentWhenEmpty(
                  mitigation.images().stream().map(URI::toString).toList()),
              null);
      case org.larder.cookingassistance.domain.helprequest.MenuProposal menu ->
          new MenuProposal(
              MenuProposalAnswerType.MENU_PROPOSAL,
              menu.note(),
              menu.servings(),
              MealType.fromValue(menu.meal().name()),
              menu.howToServe(),
              menu.courses().stream().map(AnswerMessageMapper::course).toList(),
              null);
    };
  }

  private static Course course(org.larder.cookingassistance.domain.helprequest.Course course) {
    return new Course(
        course.step(), new CourseMeal(course.dish(), course.recipe().value(), null), null);
  }

  private static Substitute substitute(
      org.larder.cookingassistance.domain.helprequest.Substitute substitute) {
    return new Substitute(
        substitute.ingredient().value(),
        substitute.substituteIngredients().stream()
            .map(AnswerMessageMapper::substituteIngredient)
            .toList(),
        null);
  }

  private static SubstituteIngredient substituteIngredient(
      org.larder.cookingassistance.domain.helprequest.SubstituteIngredient ingredient) {
    return new SubstituteIngredient(
        ingredient.name(),
        ingredient.value().doubleValue(),
        Unit.fromValue(ingredient.unit().name()),
        null);
  }
}
