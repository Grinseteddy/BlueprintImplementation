package org.larder.cookingassistance.domain.helprequest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The typed reference to a Recipe is never empty (backlog #12). */
class RecipeIdTest {

  @DisplayName(
      "a RecipeId of null is refused (NullPointerException naming the RecipeId), so an absent recipe stays absent and never reads as RecipeId(null) -- B4-S01,B4-S02 US-CA-04 INV-19 INV-37 (backlog #12)")
  @Test
  void aRecipeIdOfNullIsRefused() {
    assertThatThrownBy(() -> new RecipeId(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("RecipeId");
  }
}
