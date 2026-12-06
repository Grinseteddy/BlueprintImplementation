package org.larder.cookingassistance.application;

import java.net.URI;
import java.time.Clock;
import java.util.Optional;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestRepository;
import org.larder.cookingassistance.domain.helprequest.Occasion;

// cmd: Request help with a meal plan · agg: Help Request · slice: B1-S01, story: US-CA-01a/b
/** Use case: a premium cook asks a Chef, picked by name, for a Menu for an Occasion. */
public class RequestHelpWithMealPlan {

  private final HelpRequestRepository helpRequests;
  private final IdGenerator ids;
  private final Clock clock;

  public RequestHelpWithMealPlan(HelpRequestRepository helpRequests, IdGenerator ids, Clock clock) {
    this.helpRequests = helpRequests;
    this.ids = ids;
    this.clock = clock;
  }

  public HelpRequestId execute(Command command) {
    // ADR0013: only cooks request help
    command.actor().require(Role.COOK, "Request help with a meal plan");
    HelpRequest request =
        HelpRequest.requestHelpWithMealPlan(
            new HelpRequestId(ids.next()),
            command.actor().id(),
            // ADR0012: the premium claim decides INV-28
            command.actor().premium(),
            command.title(),
            command.description(),
            command.occasion(),
            command.chef(),
            command.reviewOf(),
            clock);
    helpRequests.save(request);
    return request.id();
  }

  /** The request in domain types; step 9 maps the HTTP body to it. */
  public record Command(
      Actor actor,
      String title,
      String description,
      Occasion occasion,
      CookId chef,
      Optional<URI> reviewOf) {}
}
