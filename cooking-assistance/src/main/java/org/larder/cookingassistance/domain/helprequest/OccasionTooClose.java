package org.larder.cookingassistance.domain.helprequest;

// INV-31: a new meal-plan request needs at least 48 h before the Occasion (US-CA-01 R9)
/** A meal-plan request asked less than 48 h before its Occasion. */
public final class OccasionTooClose extends DomainRejection {

  public OccasionTooClose() {
    super("INV-31", "OCCASION_TOO_CLOSE", "A menu request needs at least 48 h before the occasion");
  }
}
