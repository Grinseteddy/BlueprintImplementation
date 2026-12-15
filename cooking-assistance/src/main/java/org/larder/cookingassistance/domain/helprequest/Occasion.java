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

  // INV-27 (step 3 r36): the highest budget a Cook may give, in euro
  private static final BigDecimal MAX_BUDGET = new BigDecimal("100000");

  // INV-27 (step 3 r38): an Occasion is for 1 to 100 guests
  private static final int MIN_GUESTS = 1;
  private static final int MAX_GUESTS = 100;

  public Occasion {
    dietaryNeeds = List.copyOf(dietaryNeeds);
  }

  // INV-31, INV-35: the instant a given time before the Occasion, wherever the Cook gave its time
  // zone
  Instant before(Duration lead) {
    return dateTime.toInstant().minus(lead);
  }

  /** Whether a given budget is below 0, beyond 100,000 euro or finer than a cent (INV-27). */
  boolean budgetOutOfBounds() {
    return budget != null
        && (budget.signum() < 0
            || budget.compareTo(MAX_BUDGET) > 0
            || budget.stripTrailingZeros().scale() > 2);
  }

  /** Whether the Occasion is for fewer than 1 or more than 100 guests (INV-27). */
  boolean guestsOutOfBounds() {
    return guests < MIN_GUESTS || guests > MAX_GUESTS;
  }
}
