package org.larder.cookingassistance.application;

import org.larder.cookingassistance.domain.helprequest.HelpRequestId;

/**
 * No help request with this id exists for the actor: an unknown id, or one the actor may not read
 * ({@link HelpRequestNotReadable}); mapped to 404 in step 9.
 */
public class HelpRequestNotFound extends RuntimeException {

  public HelpRequestNotFound(HelpRequestId id) {
    super("Help request " + id.value() + " not found");
  }
}
