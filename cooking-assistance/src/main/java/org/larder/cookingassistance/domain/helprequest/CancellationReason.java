package org.larder.cookingassistance.domain.helprequest;

/**
 * Why a Help Request was cancelled (AsyncAPI HelpRequestCancelled.reason): the requester cancelled
 * it, or a rejection left no answer time before 24 h before the Occasion (INV-35, step 3 r27).
 */
public enum CancellationReason {
  COOK,
  NO_TIME_LEFT
}
