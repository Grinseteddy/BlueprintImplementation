package org.larder.cookingassistance.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.larder.cookingassistance.domain.helprequest.Course;
import org.larder.cookingassistance.domain.helprequest.Meal;
import org.larder.cookingassistance.domain.helprequest.MenuProposal;
import org.larder.cookingassistance.domain.helprequest.RecipeId;

/** Reading a stored answer back: every kind is named, none is guessed (step 7, increment 3). */
class AnswerJsonMapperTest {

  private static final RecipeId BRUSCHETTA =
      new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a21"));
  private static final RecipeId RISOTTO =
      new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a22"));
  private static final RecipeId TIRAMISU =
      new RecipeId(UUID.fromString("0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a23"));

  @DisplayName(
      "a stored answer of an unknown type (WINE_PAIRING, a type no spec names) -> IllegalStateException naming the type, not read as a preparation-step explanation -- B4-S02,B1-S02 US-CA-04,US-CA-01b ADR0015 (step 13 m-2; example moved off MENU_PROPOSAL, user 2026-12-02)")
  @Test
  void anUnknownStoredAnswerTypeIsRefused() {
    AnswerJson stored =
        new AnswerJson(
            """
            {"answerType":"WINE_PAIRING","recipe":"5b6c7d8e-9f0a-4b1c-8d2e-3f4a5b6c7d8e",
             "howToStep":"7a1e5c2b-3d4f-4e6a-8b9c-0d1e2f3a4b5c","description":"Make it a stew",
             "images":[]}""");

    assertThatThrownBy(() -> AnswerJsonMapper.toAnswer(stored))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("WINE_PAIRING");
  }

  @DisplayName(
      "a stored answer with no answerType -> IllegalStateException \"Unknown stored answer type\", as any unknown type -- B4-S02 US-CA-04 ADR0015 (step 13 R-2)")
  @Test
  void aStoredAnswerWithoutAnswerTypeIsRefused() {
    AnswerJson stored =
        new AnswerJson(
            """
            {"recipe":"5b6c7d8e-9f0a-4b1c-8d2e-3f4a5b6c7d8e","explanation":"Cut it off",
             "images":[]}""");

    assertThatThrownBy(() -> AnswerJsonMapper.toAnswer(stored))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Unknown stored answer type");
  }

  // increment 4: B1-S02 (US-CA-01b)

  @DisplayName(
      "Marco's 3-course Menu (note \"Be careful, prepare everything\", 4 servings, DINNER, howToServe \"Family style\", 1 starter / 2 main / 3 dessert, each with its recipe) is stored under the AsyncAPI names: answerType MENU_PROPOSAL, note, servings, meal, howToServe, course[{step, meal{dish, recipe}}] in order -- B1-S02 US-CA-01b INV-32 R2.E1 ADR0015")
  @Test
  void aMenuIsStoredUnderTheAsyncApiNames() throws Exception {
    MenuProposal menu =
        new MenuProposal(
            "Be careful, prepare everything",
            4,
            Meal.DINNER,
            "Family style",
            List.of(
                new Course(1, "Bruschetta", BRUSCHETTA),
                new Course(2, "Mushroom risotto", RISOTTO),
                new Course(3, "Tiramisu", TIRAMISU)));

    AnswerJson stored = AnswerJsonMapper.toJson(menu);

    assertThat(AsyncApiJson.MAPPER.readTree(stored.value()))
        .isEqualTo(
            AsyncApiJson.MAPPER.readTree(
                """
                {"answerType":"MENU_PROPOSAL","note":"Be careful, prepare everything",
                 "servings":4,"meal":"DINNER","howToServe":"Family style",
                 "course":[
                   {"step":1,"meal":{"dish":"Bruschetta",
                                     "recipe":"0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a21"}},
                   {"step":2,"meal":{"dish":"Mushroom risotto",
                                     "recipe":"0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a22"}},
                   {"step":3,"meal":{"dish":"Tiramisu",
                                     "recipe":"0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a23"}}]}"""));
  }

  @DisplayName(
      "a stored Menu with two courses sharing step 2 and no howToServe is read back equal: courses in order, howToServe absent -- B1-S02 US-CA-01b INV-32 R2.E2")
  @Test
  void aStoredMenuIsReadBackEqual() {
    AnswerJson stored =
        new AnswerJson(
            """
            {"answerType":"MENU_PROPOSAL","note":"Two mains, served together",
             "servings":6,"meal":"LUNCH",
             "course":[
               {"step":1,"meal":{"dish":"Bruschetta",
                                 "recipe":"0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a21"}},
               {"step":2,"meal":{"dish":"Mushroom risotto",
                                 "recipe":"0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a22"}},
               {"step":2,"meal":{"dish":"Tiramisu",
                                 "recipe":"0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a23"}}]}""");

    assertThat(AnswerJsonMapper.toAnswer(stored))
        .isEqualTo(
            new MenuProposal(
                "Two mains, served together",
                6,
                Meal.LUNCH,
                null,
                List.of(
                    new Course(1, "Bruschetta", BRUSCHETTA),
                    new Course(2, "Mushroom risotto", RISOTTO),
                    new Course(2, "Tiramisu", TIRAMISU))));
  }
}
