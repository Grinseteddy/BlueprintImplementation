package org.larder.cookingassistance.adapter.in;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Backlog #17 (ADR0019, QS-12): a failure as it is logged — the type and stack frames of each
 * exception along the cause chain, never their messages, which can repeat what a caller or sender
 * wrote.
 */
public final class MessageWithheld extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private MessageWithheld(Throwable failure, Set<Throwable> copied) {
    super(failure.getClass().getName(), causeOf(failure, copied), false, true);
    setStackTrace(failure.getStackTrace());
  }

  /** The {@code failure} to log: its types and frames, no message text. */
  public static MessageWithheld of(Throwable failure) {
    return new MessageWithheld(failure, Collections.newSetFromMap(new IdentityHashMap<>()));
  }

  // a cause chain can loop back (initCause); each exception is logged once
  private static MessageWithheld causeOf(Throwable failure, Set<Throwable> copied) {
    copied.add(failure);
    Throwable cause = failure.getCause();
    return cause == null || copied.contains(cause) ? null : new MessageWithheld(cause, copied);
  }
}
