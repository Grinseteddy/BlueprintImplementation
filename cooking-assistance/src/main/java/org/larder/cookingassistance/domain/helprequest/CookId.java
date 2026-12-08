package org.larder.cookingassistance.domain.helprequest;

import java.util.Objects;
import java.util.UUID;

/** Reference to a Cook (Cook Profile context); never empty. */
public record CookId(UUID value) {

  public CookId {
    Objects.requireNonNull(value, "A CookId needs a value");
  }
}
