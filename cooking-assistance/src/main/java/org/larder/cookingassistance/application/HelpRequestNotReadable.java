package org.larder.cookingassistance.application;

import org.larder.cookingassistance.domain.helprequest.HelpRequestId;

/**
 * ADR0013 SEC-26, SEC-27: the help request exists, but the actor may not read it; answered as for
 * an unknown id, logged as a refusal.
 */
public final class HelpRequestNotReadable extends HelpRequestNotFound {

  public HelpRequestNotReadable(HelpRequestId id) {
    super(id);
  }
}
