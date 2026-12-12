package org.larder.cookingassistance.application;

import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestRepository;

/**
 * ADR0013 SEC-26: the help request a write is about, as the actor sees it; one the actor may not
 * read (SEC-18) answers as for an unknown id.
 */
final class ReadableHelpRequests {

  private ReadableHelpRequests() {}

  static HelpRequest load(HelpRequestRepository helpRequests, HelpRequestId id, Actor actor) {
    HelpRequest helpRequest =
        helpRequests.findById(id).orElseThrow(() -> new HelpRequestNotFound(id));
    if (!actor.mayRead(helpRequest)) {
      throw new HelpRequestNotReadable(id);
    }
    return helpRequest;
  }
}
