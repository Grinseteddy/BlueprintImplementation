package org.larder.acceptance;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The service's clock in the acceptance run: it ticks like the real one, at an offset the steps
 * move to the story's time (Friday 18:00, Saturday 06:00, next month); for a boundary example it
 * can stand still at one instant.
 */
public class AcceptanceClock extends Clock {

  private final AtomicReference<Duration> offset = new AtomicReference<>(Duration.ZERO);

  /** Set while the clock stands still at an instant (a boundary example); empty while it ticks. */
  private final AtomicReference<Instant> stillAt = new AtomicReference<>();

  /** From now on, the clock reads the given instant and ticks on from there. */
  public void moveTo(Instant storyTime) {
    stillAt.set(null);
    offset.set(Duration.between(Instant.now(), storyTime));
  }

  /**
   * From now on, the clock reads exactly the given instant until the next {@link #moveTo}: for
   * examples on a boundary (INV-31, 48 h before the Occasion), which a ticking clock would pass by
   * milliseconds before the service reads it.
   */
  public void standStillAt(Instant storyTime) {
    stillAt.set(storyTime);
  }

  @Override
  public Instant instant() {
    Instant still = stillAt.get();
    return still != null ? still : Instant.now().plus(offset.get());
  }

  @Override
  public ZoneId getZone() {
    return ZoneOffset.UTC;
  }

  @Override
  public Clock withZone(ZoneId zone) {
    throw new UnsupportedOperationException("the service reads time in UTC");
  }
}
