package org.larder.cookingassistance.domain.helprequest;

// INV-36: a cook never answers their own request (decision D3), nor asks themself as the Chef
// (step 3 r38)
/** The requester tried to answer their own Help Request or to ask themself for a Menu. */
public final class OwnRequest extends DomainRejection {

  public OwnRequest() {
    super(
        "INV-36",
        "OWN_REQUEST",
        "A cook never answers their own request nor asks themself as the Chef");
  }
}
