package org.larder.cookingassistance.domain.helprequest;

// INV-28: only a premium Cook can ask a Chef (US-CA-01 R3)
/** A meal-plan request by a Cook without premium. */
public final class NotPremium extends DomainRejection {

  public NotPremium() {
    super("INV-28", "NOT_PREMIUM", "Only a premium Cook can ask a Chef");
  }
}
