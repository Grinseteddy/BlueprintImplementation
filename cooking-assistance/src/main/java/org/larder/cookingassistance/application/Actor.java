package org.larder.cookingassistance.application;

import java.util.Optional;
import java.util.Set;
import org.larder.cookingassistance.domain.helprequest.AskedProvider;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;

/** The authenticated caller as the application sees it (ADR0012): never a framework type. */
public record Actor(CookId id, Set<Role> roles, boolean premium) {

  /** ADR0013, deny by default: the actor must hold the role to issue the command. */
  public void require(Role role, String command) {
    if (!roles.contains(role)) {
      throw new NotAuthorized(command, role);
    }
  }

  /**
   * ADR0013 SEC-18, as the queries' READABLE_BY_READER states it: the requester reads the request,
   * and so does whoever it asks.
   */
  boolean mayRead(HelpRequest request) {
    return request.requester().equals(id)
        || request.askedProviders().stream().anyMatch(this::readsAs);
  }

  // SEC-18: a Community member reads what asks the Community, a Chef what is addressed to them;
  // the Grandma Avatar answers through the broker and reads nothing here
  private boolean readsAs(AskedProvider asked) {
    return switch (asked.providerType()) {
      case COMMUNITY -> roles.contains(Role.COMMUNITY);
      case CHEF -> roles.contains(Role.CHEF) && asked.provider().equals(Optional.of(id));
      case GRANDMA_AVATAR -> false;
    };
  }

  /** ADR0013, resource check on the loaded request: the actor must be its requester. */
  public void requireRequesterOf(HelpRequest request, String command) {
    if (!request.requester().equals(id)) {
      throw NotAuthorized.requesterOnly(command);
    }
  }
}
