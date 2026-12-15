package org.larder.cookingassistance.domain.helprequest;

// INV-32 (step 3 r38, security review O-10): a Menu serves 1 to 100; the spec's maximum refuses
// more at the edge
/** A Menu proposal serving fewer than 1 or more than 100. */
public final class ServingsOutOfBounds extends DomainRejection {

  public ServingsOutOfBounds() {
    super("INV-32", "VALIDATION_FAILED", "A Menu serves 1 to 100");
  }
}
