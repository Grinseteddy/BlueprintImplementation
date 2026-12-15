package org.larder.cookingassistance.domain.helprequest;

// INV-34 (step 3 r38, security review O-12): a Chef answers again only after a rejection
/** The Chef sent a second Menu while the Cook has not decided on their first. */
public final class MenuAlreadyPending extends DomainRejection {

  public MenuAlreadyPending() {
    super("INV-34", "INVALID_STATE", "Your Menu is waiting for the Cook's decision");
  }
}
