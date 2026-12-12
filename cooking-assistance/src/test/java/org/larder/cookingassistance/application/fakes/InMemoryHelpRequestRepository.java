package org.larder.cookingassistance.application.fakes;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.larder.cookingassistance.domain.helprequest.AskedProvider;
import org.larder.cookingassistance.domain.helprequest.ConcurrencyConflict;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.Help;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestEvent;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestRepository;
import org.larder.cookingassistance.domain.helprequest.HelpRequestStatus;
import org.larder.cookingassistance.domain.helprequest.HelpType;
import org.larder.cookingassistance.domain.helprequest.HowToStepId;
import org.larder.cookingassistance.domain.helprequest.IngredientId;
import org.larder.cookingassistance.domain.helprequest.Note;
import org.larder.cookingassistance.domain.helprequest.Occasion;
import org.larder.cookingassistance.domain.helprequest.ProviderState;
import org.larder.cookingassistance.domain.helprequest.RecipeId;

/**
 * In-memory HelpRequestRepository for use-case tests; passes HelpRequestRepositoryContract. Stores
 * snapshots and rebuilds through reconstitute, never handing out the stored object.
 */
public class InMemoryHelpRequestRepository implements HelpRequestRepository {

  private static final Runnable NO_OTHER_WRITER = () -> {};

  private final Map<HelpRequestId, Snapshot> snapshots = new HashMap<>();
  private final List<HelpRequestEvent> recordedEvents = new ArrayList<>();
  private Runnable interleaved = NO_OTHER_WRITER;

  @Override
  public Optional<HelpRequest> findById(HelpRequestId id) {
    return Optional.ofNullable(snapshots.get(id)).map(Snapshot::reconstitute);
  }

  @Override
  public List<HelpRequest> findDueForTimeOut(Instant now, int limit) {
    return snapshots.values().stream()
        .map(Snapshot::reconstitute)
        .filter(request -> request.status() == HelpRequestStatus.OPEN)
        .filter(
            request ->
                request.askedProviders().stream()
                    .anyMatch(
                        asked ->
                            asked.state() == ProviderState.ASKED && now.isAfter(asked.deadline())))
        .limit(limit)
        .toList();
  }

  @Override
  public void save(HelpRequest helpRequest) {
    letOtherWriterSaveFirst();
    Snapshot stored = snapshots.get(helpRequest.id());
    long storedVersion = stored == null ? 0L : stored.version();
    if (storedVersion != helpRequest.version()) {
      throw new ConcurrencyConflict(helpRequest.id());
    }
    snapshots.put(helpRequest.id(), Snapshot.of(helpRequest, helpRequest.version() + 1));
    recordedEvents.addAll(helpRequest.pullEvents());
  }

  private void letOtherWriterSaveFirst() {
    Runnable otherWriter = interleaved;
    interleaved = NO_OTHER_WRITER;
    otherWriter.run();
  }

  /**
   * Test hook: runs {@code otherWriter} once inside the next save, before its version check, to
   * simulate a concurrent writer.
   */
  public void interleave(Runnable otherWriter) {
    this.interleaved = otherWriter;
  }

  /** Forgets every stored request and recorded event, for a fake shared by several tests. */
  public void clear() {
    snapshots.clear();
    recordedEvents.clear();
  }

  /** Events recorded with saved requests, in order (the fake's stand-in for the outbox). */
  public List<HelpRequestEvent> recordedEvents() {
    return List.copyOf(recordedEvents);
  }

  private record Snapshot(
      HelpRequestId id,
      CookId requester,
      String title,
      String description,
      HelpType type,
      RecipeId recipe,
      HowToStepId howToStep,
      IngredientId ingredient,
      String ingredientName,
      String substituteRequirements,
      List<URI> pictures,
      List<AskedProvider> askedProviders,
      HelpRequestStatus status,
      List<Help> helps,
      List<Note> notes,
      CookId chef,
      Occasion occasion,
      Optional<URI> reviewOf,
      long version) {

    static Snapshot of(HelpRequest request, long storedVersion) {
      return new Snapshot(
          request.id(),
          request.requester(),
          request.title(),
          request.description(),
          request.type(),
          request.recipe(),
          request.howToStep(),
          request.ingredient(),
          request.ingredientName(),
          request.substituteRequirements(),
          request.pictures(),
          List.copyOf(request.askedProviders()),
          request.status(),
          List.copyOf(request.helps()),
          List.copyOf(request.notes()),
          request.chef(),
          request.occasion(),
          request.reviewOf(),
          storedVersion);
    }

    HelpRequest reconstitute() {
      return HelpRequest.reconstitute(
          id,
          requester,
          title,
          description,
          type,
          recipe,
          howToStep,
          ingredient,
          ingredientName,
          substituteRequirements,
          pictures,
          askedProviders,
          status,
          helps,
          notes,
          chef,
          occasion,
          reviewOf,
          version);
    }
  }
}
