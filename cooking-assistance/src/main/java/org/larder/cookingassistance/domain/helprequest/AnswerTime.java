package org.larder.cookingassistance.domain.helprequest;

import java.time.Duration;
import java.time.Instant;

/** How long an asked provider has to answer, by the kind of help and the provider. */
final class AnswerTime {

  // INV-09: a provider asked about a preparation step answers within 12 h (US-CA-03 R8);
  // INV-06: asked again after a rejection, it has the same 12 h again (US-CA-03 R5)
  private static final Duration PREPARATION_STEP = Duration.ofHours(12);
  // INV-17: an ingredient request has 24 h
  private static final Duration INGREDIENT = Duration.ofHours(24);
  // INV-26: a catastrophe request has 15 min for the Community, 5 min for the Grandma Avatar
  private static final Duration CATASTROPHE_COMMUNITY = Duration.ofMinutes(15);
  private static final Duration CATASTROPHE_GRANDMA = Duration.ofMinutes(5);
  // INV-35: a Chef has 48 h for a Menu, at most until 24 h before the Occasion
  private static final Duration MENU = Duration.ofHours(48);
  private static final Duration BEFORE_THE_OCCASION = Duration.ofHours(24);

  private AnswerTime() {}

  // A provider's deadline when asked at a time; INV-35: for a Menu 48 h, at most until 24 h before
  // the Occasion; for every other kind the provider's own answer time
  static Instant deadline(
      HelpType type, HelpProviderType provider, Instant from, Occasion occasion) {
    if (type == HelpType.MENU_PROPOSAL) {
      Instant cap = occasion.before(BEFORE_THE_OCCASION);
      Instant fortyEightHours = from.plus(MENU);
      return fortyEightHours.isBefore(cap) ? fortyEightHours : cap;
    }
    return from.plus(of(type, provider));
  }

  // A provider's own answer time for the kind of help: INV-09: 12 h for a preparation step;
  // INV-17: 24 h for an ingredient; INV-26: for a catastrophe 15 min for the Community, 5 min for
  // the Grandma Avatar; INV-35: 48 h for a Chef's Menu
  static Duration of(HelpType type, HelpProviderType provider) {
    return switch (type) {
      case INGREDIENT_SUBSTITUTE -> INGREDIENT;
      case STEPS_TO_MITIGATE_CATASTROPHE ->
          provider == HelpProviderType.COMMUNITY ? CATASTROPHE_COMMUNITY : CATASTROPHE_GRANDMA;
      case MENU_PROPOSAL -> MENU;
      default -> PREPARATION_STEP;
    };
  }
}
