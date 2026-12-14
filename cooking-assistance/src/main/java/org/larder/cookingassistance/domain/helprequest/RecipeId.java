package org.larder.cookingassistance.domain.helprequest;

import java.util.Objects;
import java.util.UUID;

/** Reference to a Recipe (Recipe Catalog context); never empty. */
public record RecipeId(UUID value) {

  public RecipeId {
    Objects.requireNonNull(value, "A RecipeId needs a value");
  }
}
