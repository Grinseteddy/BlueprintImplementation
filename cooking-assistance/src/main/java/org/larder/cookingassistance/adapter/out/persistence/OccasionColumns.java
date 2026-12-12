package org.larder.cookingassistance.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.larder.cookingassistance.domain.helprequest.Occasion;

/**
 * Persistence model of an Occasion: the occasion_* columns of help_request, flat (decided
 * 2026-12-02); all empty for a request without one (INV-27).
 */
record OccasionColumns(
    String name,
    Instant at,
    // the instant alone loses the time zone the Cook gave (decided 2026-12-02)
    String utcOffset,
    int guests,
    List<String> dietaryNeeds,
    BigDecimal budget,
    String tastes) {

  static OccasionColumns of(Occasion occasion) {
    if (occasion == null) {
      return null;
    }
    return new OccasionColumns(
        occasion.name(),
        occasion.dateTime().toInstant(),
        occasion.dateTime().getOffset().getId(),
        occasion.guests(),
        occasion.dietaryNeeds(),
        occasion.budget(),
        occasion.tastes());
  }

  Occasion toOccasion() {
    return new Occasion(
        name, at.atOffset(ZoneOffset.of(utcOffset)), guests, dietaryNeeds, budget, tastes);
  }
}
