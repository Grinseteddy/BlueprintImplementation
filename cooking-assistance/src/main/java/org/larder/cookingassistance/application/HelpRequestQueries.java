package org.larder.cookingassistance.application;

import java.util.Optional;
import org.larder.cookingassistance.domain.helprequest.HelpId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;

/** Query port of the read side (ADR0016): never loads or changes the aggregate. */
public interface HelpRequestQueries {

  /**
   * The help request if the reader may read it (SEC-18, ADR0013): empty for an unknown request and
   * for one the reader may not read alike, so its existence does not leak.
   */
  Optional<HelpRequestView> byId(HelpRequestId id, Actor reader);

  /**
   * The Helps given to a help request, oldest first (ADR0016 L6); empty if no such request or the
   * reader may not read it (SEC-18).
   */
  Optional<Page<HelpView>> helpsOf(
      HelpRequestId id, int limit, Optional<HelpId> after, Actor reader);

  /**
   * One Help of a help request; empty if the request has no Help with this id or the reader may not
   * read the request (SEC-18).
   */
  Optional<HelpView> helpOf(HelpRequestId request, HelpId help, Actor reader);

  /**
   * The Helps the filter lets through, across the help requests the reader may read (SEC-18),
   * oldest first (ADR0016 L6).
   */
  Page<HelpView> helps(HelpFilter filter, int limit, Optional<HelpId> after, Actor reader);

  /**
   * The help requests the filter lets through and the reader may read (SEC-18), oldest first
   * (ADR0016 L6).
   */
  Page<HelpRequestView> list(
      HelpRequestFilter filter, int limit, Optional<HelpRequestId> after, Actor reader);
}
