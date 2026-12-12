package org.larder.cookingassistance.domain.helprequest;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Why and when the Cook is cooking (INV-27, step 3 r30): part of a meal-plan request, as the Cook
 * gives it; budget and tastes may be absent.
 */
public record Occasion(
    String name,
    OffsetDateTime dateTime,
    int guests,
    List<String> dietaryNeeds,
    BigDecimal budget,
    String tastes) {

  public Occasion {
    dietaryNeeds = List.copyOf(dietaryNeeds);
  }

  // INV-31, INV-35: the instant a given time before the Occasion, wherever the Cook gave its time
  // zone
  Instant before(Duration lead) {
    return dateTime.toInstant().minus(lead);
  }
}
