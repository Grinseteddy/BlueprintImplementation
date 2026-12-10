package org.larder.cookingassistance.domain.helprequest;

// INV-32: a Menu has 1 to 10 courses (step 3 r29); the spec's minItems refuses a Menu without
// courses at the edge
/** A Menu proposal without any course. */
public final class NoCourseProposed extends DomainRejection {

  public NoCourseProposed() {
    super("INV-32", "VALIDATION_FAILED", "A Menu has at least one course");
  }
}
