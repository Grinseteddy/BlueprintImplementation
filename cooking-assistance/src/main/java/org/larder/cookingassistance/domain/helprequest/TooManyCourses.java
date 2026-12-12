package org.larder.cookingassistance.domain.helprequest;

// INV-32: a Menu has 1 to 10 courses (step 3 r29); the spec's maxItems refuses more at the edge
/** A Menu proposal with more than 10 courses. */
public final class TooManyCourses extends DomainRejection {

  public TooManyCourses() {
    super("INV-32", "VALIDATION_FAILED", "A Menu has at most 10 courses");
  }
}
