package org.larder.cookingassistance.domain.helprequest;

import java.util.List;

/** Answer of type Menu proposal: the complete Menu (INV-32, INV-34); howToServe may be absent. */
public record MenuProposal(
    String note, int servings, Meal meal, String howToServe, List<Course> courses)
    implements HelpAnswer {

  // INV-32: a Menu has 1 to 10 courses (step 3 r29)
  private static final int MIN_COURSES = 1;
  private static final int MAX_COURSES = 10;

  // INV-32: a Menu serves 1 to 100 (step 3 r38)
  private static final int MIN_SERVINGS = 1;
  private static final int MAX_SERVINGS = 100;

  public MenuProposal {
    courses = List.copyOf(courses);
  }

  /** Whether fewer courses are proposed than a Menu has at least (INV-32). */
  boolean proposesNoCourse() {
    return courses.size() < MIN_COURSES;
  }

  /** Whether more courses are proposed than a Menu has at most (INV-32). */
  boolean proposesTooManyCourses() {
    return courses.size() > MAX_COURSES;
  }

  /** Whether the Menu serves fewer than 1 or more than 100 (INV-32). */
  boolean servesOutOfBounds() {
    return servings < MIN_SERVINGS || servings > MAX_SERVINGS;
  }

  /** Whether every course names its recipe (INV-32). */
  boolean everyCourseHasARecipe() {
    return courses.stream().allMatch(course -> course.recipe() != null);
  }
}
