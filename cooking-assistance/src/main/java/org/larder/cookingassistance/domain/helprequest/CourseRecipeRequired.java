package org.larder.cookingassistance.domain.helprequest;

// INV-32: the Chef proposes the courses and a recipe for each (US-CA-01 R2)
/** A Menu proposal with a course that names no recipe. */
public final class CourseRecipeRequired extends DomainRejection {

  public CourseRecipeRequired() {
    super("INV-32", "MISSING_FIELD", "Name a recipe for each course");
  }
}
