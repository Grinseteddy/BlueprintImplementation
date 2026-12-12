package org.larder.cookingassistance.domain.helprequest;

// INV-40: texts are not blank (step 3 r31)
/** A request's or an answer's text holds no non-blank character. */
public final class TextRequired extends DomainRejection {

  private final String field;

  public TextRequired(String field) {
    super("INV-40", "MISSING_FIELD", "The " + field + " must not be blank");
    this.field = field;
  }

  /** The text that was blank, as the API names it. */
  public String field() {
    return field;
  }
}
