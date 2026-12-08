package org.larder.cookingassistance.application;

import java.time.Clock;
import org.larder.cookingassistance.domain.helprequest.HelpAnswer;
import org.larder.cookingassistance.domain.helprequest.HelpId;
import org.larder.cookingassistance.domain.helprequest.HelpProvider;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestRepository;

// cmd: Provide Help · agg: Help Request · slice: B3-S02/B2-S02/B1-S02, story:
// US-CA-03/US-CA-02/US-CA-01b
/** Use case: a Community member or a Chef answers a help request through the REST API. */
public class ProvideHelp {

  private final HelpRequestRepository helpRequests;
  private final IdGenerator ids;
  private final Clock clock;

  public ProvideHelp(HelpRequestRepository helpRequests, IdGenerator ids, Clock clock) {
    this.helpRequests = helpRequests;
    this.ids = ids;
    this.clock = clock;
  }

  public HelpId execute(Command command) {
    HelpProvider provider = admittedProvider(command);
    // ADR0010: another writer saved first — reload and retry once
    return RetryOnConflict.once(() -> provideHelpOnce(command, provider));
  }

  /** ADR0013, deny by default: decided before the help request is loaded. */
  private static HelpProvider admittedProvider(Command command) {
    return switch (command.providerType()) {
      // ADR0013: only Community members answer as COMMUNITY
      case COMMUNITY -> {
        command.actor().require(Role.COMMUNITY, "Provide Help");
        yield HelpProvider.community(command.actor().id());
      }
      // ADR0013: only chefs answer as CHEF; INV-29 (the Chef picked) is the domain's
      case CHEF -> {
        command.actor().require(Role.CHEF, "Provide Help as CHEF");
        yield HelpProvider.chef(command.actor().id());
      }
      // ADR0013: the Grandma Avatar answers through the broker only
      default ->
          throw NotAuthorized.providerTypeNotAdmitted("Provide Help as " + command.providerType());
    };
  }

  private HelpId provideHelpOnce(Command command, HelpProvider provider) {
    HelpRequest request =
        helpRequests
            .findById(command.helpRequestId())
            .orElseThrow(() -> new HelpRequestNotFound(command.helpRequestId()));
    HelpId helpId = new HelpId(ids.next());
    request.provideHelp(helpId, provider, command.answerTitle(), command.answer(), clock);
    helpRequests.save(request);
    return helpId;
  }

  /** The answer in domain types; step 9 maps the HTTP body to it. */
  public record Command(
      Actor actor,
      HelpProviderType providerType,
      HelpRequestId helpRequestId,
      String answerTitle,
      HelpAnswer answer) {}
}
