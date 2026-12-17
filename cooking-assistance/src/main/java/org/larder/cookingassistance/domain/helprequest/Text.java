package org.larder.cookingassistance.domain.helprequest;

import java.util.regex.Pattern;

/** When a text the Cook writes is given, and what of it counts (INV-40, step 3 r39). */
public final class Text {

  /**
   * INV-40 (step 3 r39): Unicode spaces, NBSP included, and the invisible zero-width characters,
   * word joiner and BOM are blank; a regular-expression bracket class that JDK and PostgreSQL read
   * alike.
   */
  public static final String BLANK_CHARACTER =
      "[\\t\\n\\x0B\\f\\r \\x85\\u00A0\\u1680\\u2000-\\u200D\\u2028\\u2029\\u202F\\u205F"
          + "\\u2060\\u3000\\uFEFF]";

  private static final Pattern BLANK = Pattern.compile(BLANK_CHARACTER + "*");

  private static final Pattern OUTER_BLANKS =
      Pattern.compile("^" + BLANK_CHARACTER + "+|" + BLANK_CHARACTER + "+$");

  private Text() {}

  // INV-40: a text is given only if it holds at least one character that is not blank
  static boolean isGiven(String text) {
    return text != null && !BLANK.matcher(text).matches();
  }

  // INV-15 S3 (step 3 r39): the outer spaces a name is compared without are the blanks of INV-40
  static String withoutOuterBlanks(String text) {
    return OUTER_BLANKS.matcher(text).replaceAll("");
  }
}
