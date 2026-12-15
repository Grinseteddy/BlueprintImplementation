package org.larder.cookingassistance.domain.helprequest;

// INV-27 (step 3 r38, security review O-10): an Occasion is for 1 to 100 guests; the spec's maximum
// refuses more at the edge
/** A meal-plan request whose Occasion has fewer than 1 or more than 100 guests. */
public final class GuestsOutOfBounds extends DomainRejection {

  public GuestsOutOfBounds() {
    super("INV-27", "VALIDATION_FAILED", "An Occasion is for 1 to 100 guests");
  }
}
