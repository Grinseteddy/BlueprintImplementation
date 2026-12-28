package org.larder.cookingassistance.adapter.out.persistence;

import java.net.URI;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import org.larder.cookingassistance.application.Actor;
import org.larder.cookingassistance.application.HelpFilter;
import org.larder.cookingassistance.application.HelpRequestFilter;
import org.larder.cookingassistance.application.HelpRequestQueries;
import org.larder.cookingassistance.application.HelpRequestView;
import org.larder.cookingassistance.application.HelpView;
import org.larder.cookingassistance.application.Page;
import org.larder.cookingassistance.application.PreviousNote;
import org.larder.cookingassistance.application.Role;
import org.larder.cookingassistance.domain.helprequest.AskedProvider;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.domain.helprequest.Help;
import org.larder.cookingassistance.domain.helprequest.HelpId;
import org.larder.cookingassistance.domain.helprequest.HelpProvider;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestStatus;
import org.larder.cookingassistance.domain.helprequest.HelpType;
import org.larder.cookingassistance.domain.helprequest.HowToStepId;
import org.larder.cookingassistance.domain.helprequest.IngredientId;
import org.larder.cookingassistance.domain.helprequest.Note;
import org.larder.cookingassistance.domain.helprequest.Occasion;
import org.larder.cookingassistance.domain.helprequest.RecipeId;
import org.larder.cookingassistance.domain.helprequest.Text;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Reads help requests from the aggregate's tables (ADR0016: read-your-writes, QS-07); child rows
 * become values through {@link HelpRequestMapper}, as on the write side.
 */
@Repository
class JdbcHelpRequestQueries implements HelpRequestQueries {

  // SEC-14: a list page stays bounded however many requests a Cook makes on one step
  private static final int PREVIOUS_NOTES_SHOWN = 10;

  /** A Help's row with its request's requester and the rejection note that names it. */
  private static final String HELPS =
      "select h.id, h.help_request_id, h.provider_type, h.provider_person, h.answer_title,"
          + " h.answer, h.accepted, h.rejected, r.requester, n.text as rejection_note"
          + " from help h join help_request r on r.id = h.help_request_id"
          + " left join help_request_note n on n.help_id = h.id and n.kind = 'REJECTION'";

  /** INV-07: the earlier request is about the same step of the same recipe as the request read. */
  private static final String ABOUT_THE_SAME_STEP_OF_THE_SAME_RECIPE =
      "earlier.recipe = read.recipe and earlier.how_to_step = read.how_to_step";

  // INV-40 (step 3 r39): the outer blanks the domain strips, in the read side's SQL
  private static final String WITHOUT_OUTER_BLANKS =
      "lower(regexp_replace(%s, '^"
          + Text.BLANK_CHARACTER
          + "+|"
          + Text.BLANK_CHARACTER
          + "+$', '', 'g'))";

  /**
   * INV-15 (R5.E3): the earlier request is about an ingredient of the same name, in any recipe, as
   * the request read; S3: a name matches without case or outer blanks (step 3 r39: those of INV-40,
   * as the domain strips them).
   */
  private static final String ABOUT_AN_INGREDIENT_OF_THE_SAME_NAME =
      WITHOUT_OUTER_BLANKS.formatted("earlier.ingredient_name")
          + " = "
          + WITHOUT_OUTER_BLANKS.formatted("read.ingredient_name");

  /**
   * INV-24 (step 3 r21): the earlier request is a catastrophe about the same recipe as the
   * catastrophe request read; a catastrophe without a recipe matches none.
   */
  private static final String ABOUT_A_CATASTROPHE_OF_THE_SAME_RECIPE =
      "earlier.type = 'STEPS_TO_MITIGATE_CATASTROPHE' and read.type = 'STEPS_TO_MITIGATE_CATASTROPHE'"
          + " and earlier.recipe = read.recipe";

  /**
   * The notes of the requester's earlier requests (UUIDv7: a smaller id was created earlier) about
   * the same step, an ingredient of the same name or a catastrophe of the same recipe as the
   * request read ({@code read}, from the enclosing query).
   */
  private static final String NOTES_OF_EARLIER_REQUESTS_ABOUT_THE_SAME_STEP_INGREDIENT_OR_RECIPE =
      "select n.help_request_id, n.position, n.kind, n.text, n.written_at, n.help_id"
          + " from help_request_note n"
          + " join help_request earlier on earlier.id = n.help_request_id"
          + " where earlier.id < read.id"
          + " and earlier.requester = read.requester"
          + " and (("
          + ABOUT_THE_SAME_STEP_OF_THE_SAME_RECIPE
          + ") or ("
          + ABOUT_AN_INGREDIENT_OF_THE_SAME_NAME
          + ") or ("
          + ABOUT_A_CATASTROPHE_OF_THE_SAME_RECIPE
          + "))";

  private final JdbcClient jdbc;
  private final TransactionTemplate snapshot;

  JdbcHelpRequestQueries(JdbcClient jdbc, PlatformTransactionManager transactions) {
    this.jdbc = jdbc;
    this.snapshot = oneSnapshot(transactions);
  }

  /** ADR0016: everything one view shows is read from one snapshot, never torn. */
  private static TransactionTemplate oneSnapshot(PlatformTransactionManager transactions) {
    TransactionTemplate snapshot = new TransactionTemplate(transactions);
    snapshot.setReadOnly(true);
    snapshot.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
    return snapshot;
  }

  @Override
  public Optional<HelpRequestView> byId(HelpRequestId id, Actor reader) {
    return snapshot.execute(
        transaction ->
            mayRead(id, reader) ? readById(id, reader) : Optional.<HelpRequestView>empty());
  }

  /**
   * SEC-18 (ADR0013 addition 2026-11-27): a help request is read by its requester, by Community
   * members when it asks the Community, and by a Chef when it is addressed to them.
   */
  private static final String READABLE_BY_READER =
      """
      (h.requester = :reader
       or (:community and exists (select 1 from asked_provider a
             where a.help_request_id = h.id and a.provider_type = 'COMMUNITY'))
       or (:chef and exists (select 1 from asked_provider a
             where a.help_request_id = h.id and a.provider_type = 'CHEF'
               and a.provider = :reader)))""";

  /** The ids of the help requests the reader may read (SEC-18). */
  private static final String READABLE_REQUESTS =
      "(select h.id from help_request h where " + READABLE_BY_READER + ")";

  /** SEC-18: the reader as the parameters of {@link #READABLE_BY_READER}. */
  private static Map<String, Object> readerParameters(Actor reader) {
    return Map.of(
        "reader", reader.id().value(),
        "community", reader.roles().contains(Role.COMMUNITY),
        "chef", reader.roles().contains(Role.CHEF));
  }

  private boolean mayRead(HelpRequestId id, Actor reader) {
    return jdbc.sql(
            "select exists (select 1 from help_request h where h.id = :id and "
                + READABLE_BY_READER
                + ")")
        .param("id", id.value())
        .params(readerParameters(reader))
        .query(Boolean.class)
        .single();
  }

  @Override
  public Page<HelpRequestView> list(
      HelpRequestFilter filter, int limit, Optional<HelpRequestId> after, Actor reader) {
    return snapshot.execute(
        transaction -> {
          Page<HelpRequestId> ids =
              keysetPage(limit, count -> idsAfter(filter, after, reader, count));
          return new Page<>(readByIds(ids.items(), reader), ids.hasMore());
        });
  }

  /** ADR0016 L6: one row more than the page tells whether a next page exists. */
  private static <T> Page<T> keysetPage(int limit, IntFunction<List<T>> fetch) {
    List<T> fetched = fetch.apply(limit + 1);
    return new Page<>(fetched.stream().limit(limit).toList(), fetched.size() > limit);
  }

  /** ADR0016 L6: keyset paging, the ids the filter lets through after the cursor, oldest first. */
  private List<HelpRequestId> idsAfter(
      HelpRequestFilter filter, Optional<HelpRequestId> after, Actor reader, int count) {
    return jdbc.sql(
            "select h.id from help_request h"
                + " where (cast(:requester as uuid) is null or requester = :requester)"
                + " and (cast(:status as text) is null or status = :status)"
                + " and (cast(:type as text) is null or type = :type)"
                + " and (cast(:after as uuid) is null or id > :after)"
                // SEC-18: before the limit, so a page holds only readable requests
                + " and "
                + READABLE_BY_READER
                + " order by id limit :count")
        .param("requester", filter.requester().map(CookId::value).orElse(null))
        .param("status", filter.status().map(Enum::name).orElse(null))
        .param("type", filter.type().map(Enum::name).orElse(null))
        .param("after", after.map(HelpRequestId::value).orElse(null))
        .params(readerParameters(reader))
        .param("count", count)
        .query((rs, n) -> new HelpRequestId(rs.getObject("id", UUID.class)))
        .list();
  }

  @Override
  public Optional<Page<HelpView>> helpsOf(
      HelpRequestId id, int limit, Optional<HelpId> after, Actor reader) {
    return snapshot.execute(
        transaction -> {
          // SEC-18: a request's helps follow the request
          if (!mayRead(id, reader)) {
            return Optional.empty();
          }
          return Optional.of(keysetPage(limit, count -> helpsAfter(id, after, count)));
        });
  }

  /** ADR0016 L6: keyset paging, the Helps of the request after the cursor, oldest first. */
  private List<HelpView> helpsAfter(HelpRequestId id, Optional<HelpId> after, int count) {
    return jdbc.sql(
            HELPS
                + " where h.help_request_id = :id"
                + " and (cast(:after as uuid) is null or h.id > :after)"
                + " order by h.id limit :count")
        .param("id", id.value())
        .param("after", after.map(HelpId::value).orElse(null))
        .param("count", count)
        .query((rs, n) -> helpView(rs))
        .list();
  }

  @Override
  public Optional<HelpView> helpOf(HelpRequestId request, HelpId help, Actor reader) {
    return snapshot.execute(
        transaction -> {
          // SEC-18: a request's helps follow the request
          if (!mayRead(request, reader)) {
            return Optional.<HelpView>empty();
          }
          return jdbc.sql(HELPS + " where h.help_request_id = :id and h.id = :help")
              .param("id", request.value())
              .param("help", help.value())
              .query((rs, n) -> helpView(rs))
              .optional();
        });
  }

  @Override
  public Page<HelpView> helps(HelpFilter filter, int limit, Optional<HelpId> after, Actor reader) {
    return snapshot.execute(
        transaction -> keysetPage(limit, count -> helpsAfter(filter, after, reader, count)));
  }

  /** ADR0016 L6: keyset paging, the filtered Helps after the cursor, oldest first. */
  private List<HelpView> helpsAfter(
      HelpFilter filter, Optional<HelpId> after, Actor reader, int count) {
    return jdbc.sql(
            HELPS
                + " where (cast(:provider as uuid) is null or h.provider_person = :provider)"
                // INV-37: an answer has the type of its request
                + " and (cast(:type as text) is null or r.type = :type)"
                + " and (cast(:after as uuid) is null or h.id > :after)"
                // SEC-18: a request's helps follow the request, before the limit
                + " and h.help_request_id in "
                + READABLE_REQUESTS
                + " order by h.id limit :count")
        .params(readerParameters(reader))
        .param("provider", filter.helpProvider().map(CookId::value).orElse(null))
        .param("type", filter.type().map(Enum::name).orElse(null))
        .param("after", after.map(HelpId::value).orElse(null))
        .param("count", count)
        .query((rs, n) -> helpView(rs))
        .list();
  }

  private static HelpView helpView(ResultSet rs) throws SQLException {
    Help help =
        HelpRequestMapper.toDomain(
            new HelpRow(
                rs.getObject("id", UUID.class),
                rs.getString("provider_type"),
                rs.getObject("provider_person", UUID.class),
                rs.getString("answer_title"),
                new AnswerJson(rs.getString("answer")),
                rs.getBoolean("accepted"),
                rs.getBoolean("rejected")));
    return new HelpView(
        help.id(),
        new HelpRequestId(rs.getObject("help_request_id", UUID.class)),
        new CookId(rs.getObject("requester", UUID.class)),
        help.answerTitle(),
        new HelpProvider(help.providerType(), help.provider()),
        help.answer(),
        help.isAccepted(),
        Optional.ofNullable(rs.getString("rejection_note")));
  }

  private Optional<HelpRequestView> readById(HelpRequestId id, Actor reader) {
    return readByIds(List.of(id), reader).stream().findFirst();
  }

  /**
   * Backlog #15 (QS-03, QS-11): the requests and each kind of child row are read with one statement
   * per kind, however many requests a page holds; the views keep the order of {@code ids}.
   */
  private List<HelpRequestView> readByIds(List<HelpRequestId> ids, Actor reader) {
    if (ids.isEmpty()) {
      return List.of();
    }
    List<UUID> keys = ids.stream().map(HelpRequestId::value).toList();
    Map<HelpRequestId, List<AskedProvider>> asked = askedProviders(keys);
    Map<HelpRequestId, List<Note>> notes = notes(keys);
    Map<HelpRequestId, List<PreviousNote>> previousNotes = previousNotes(keys, reader);
    Map<HelpRequestId, List<HelpId>> acceptedHelp = acceptedHelps(keys);
    Map<HelpRequestId, HelpRequestView> views =
        jdbc
            .sql(
                "select id, requester, title, type, description, recipe, how_to_step, ingredient,"
                    + " ingredient_name, substitute_requirements, pictures, chef, review_of, occasion_name,"
                    + " occasion_at, occasion_utc_offset, occasion_guests, occasion_dietary_needs,"
                    + " occasion_budget, occasion_tastes, status"
                    + " from help_request where id in (:ids)")
            .param("ids", keys)
            .query(
                (rs, n) -> {
                  HelpRequestId id = new HelpRequestId(rs.getObject("id", UUID.class));
                  return new HelpRequestView(
                      id,
                      new CookId(rs.getObject("requester", UUID.class)),
                      rs.getString("title"),
                      HelpType.valueOf(rs.getString("type")),
                      rs.getString("description"),
                      // a catastrophe or a meal plan may name no recipe
                      reference(rs, "recipe", RecipeId::new),
                      // a request about an ingredient has no step and one about a step no
                      // ingredient
                      reference(rs, "how_to_step", HowToStepId::new),
                      reference(rs, "ingredient", IngredientId::new),
                      rs.getString("ingredient_name"),
                      rs.getString("substitute_requirements"),
                      pictures(rs),
                      reference(rs, "chef", CookId::new),
                      occasion(rs),
                      Optional.ofNullable(rs.getString("review_of")).map(URI::create),
                      asked.getOrDefault(id, List.of()),
                      HelpRequestStatus.valueOf(rs.getString("status")),
                      notes.getOrDefault(id, List.of()),
                      previousNotes.getOrDefault(id, List.of()),
                      acceptedHelp.getOrDefault(id, List.of()).stream().findFirst());
                })
            .list()
            .stream()
            .collect(Collectors.toMap(HelpRequestView::id, Function.identity()));
    return ids.stream().filter(views::containsKey).map(views::get).toList();
  }

  /** The rows of {@code sql} for the requests {@code keys}, by request, in the rows' order. */
  private <T> Map<HelpRequestId, List<T>> byRequest(
      String sql, List<UUID> keys, Map<String, Object> parameters, RowMapper<T> row) {
    Map<HelpRequestId, List<T>> rows = new LinkedHashMap<>();
    jdbc.sql(sql)
        .param("ids", keys)
        .params(parameters)
        .query(
            rs -> {
              rows.computeIfAbsent(
                      new HelpRequestId(rs.getObject("help_request_id", UUID.class)),
                      request -> new ArrayList<>())
                  .add(row.mapRow(rs, 0));
            });
    return rows;
  }

  // an absent reference column reads as no reference (null), never as an empty id
  private static <T> T reference(ResultSet rs, String column, Function<UUID, T> id)
      throws SQLException {
    UUID value = rs.getObject(column, UUID.class);
    return value == null ? null : id.apply(value);
  }

  // INV-20: a catastrophe request's pictures, in order; none for the other kinds
  private static List<URI> pictures(ResultSet rs) throws SQLException {
    return Arrays.stream((String[]) rs.getArray("pictures").getArray()).map(URI::create).toList();
  }

  // INV-27: only a meal-plan request has an Occasion, stored with the Cook's offset
  private static Occasion occasion(ResultSet rs) throws SQLException {
    if (rs.getObject("occasion_at") == null) {
      return null;
    }
    return new OccasionColumns(
            rs.getString("occasion_name"),
            rs.getObject("occasion_at", OffsetDateTime.class).toInstant(),
            rs.getString("occasion_utc_offset"),
            rs.getInt("occasion_guests"),
            Arrays.asList((String[]) rs.getArray("occasion_dietary_needs").getArray()),
            rs.getBigDecimal("occasion_budget"),
            rs.getString("occasion_tastes"))
        .toOccasion();
  }

  private Map<HelpRequestId, List<AskedProvider>> askedProviders(List<UUID> keys) {
    return byRequest(
        "select help_request_id, provider_type, provider, deadline, state from asked_provider"
            + " where help_request_id in (:ids) order by help_request_id, position",
        keys,
        Map.of(),
        (rs, n) ->
            HelpRequestMapper.toDomain(
                new AskedProviderRow(
                    rs.getString("provider_type"),
                    rs.getObject("provider", UUID.class),
                    rs.getObject("deadline", OffsetDateTime.class).toInstant(),
                    rs.getString("state"))));
  }

  private Map<HelpRequestId, List<Note>> notes(List<UUID> keys) {
    return byRequest(
        "select help_request_id, kind, text, written_at, help_id from help_request_note"
            + " where help_request_id in (:ids) order by help_request_id, position",
        keys,
        Map.of(),
        (rs, n) -> note(rs));
  }

  private Map<HelpRequestId, List<HelpId>> acceptedHelps(List<UUID> keys) {
    return byRequest(
        "select help_request_id, id from help where help_request_id in (:ids) and accepted",
        keys,
        Map.of(),
        (rs, n) -> new HelpId(rs.getObject("id", UUID.class)));
  }

  /**
   * SEC-14: of the notes of earlier requests only the most recent are shown, oldest first; SEC-18:
   * only from earlier requests the reader may read.
   */
  private Map<HelpRequestId, List<PreviousNote>> previousNotes(List<UUID> keys, Actor reader) {
    Map<String, Object> parameters = new LinkedHashMap<>(readerParameters(reader));
    parameters.put("shown", PREVIOUS_NOTES_SHOWN);
    // SEC-14 per request: the most recent notes of each request read, in one statement
    return byRequest(
        "select read.id as help_request_id, recent.help_request_id as earlier_id,"
            + " recent.kind, recent.text, recent.written_at, recent.help_id"
            + " from help_request read cross join lateral ("
            + NOTES_OF_EARLIER_REQUESTS_ABOUT_THE_SAME_STEP_INGREDIENT_OR_RECIPE
            + " and earlier.id in "
            + READABLE_REQUESTS
            + " order by n.help_request_id desc, n.position desc"
            + " limit :shown) recent"
            + " where read.id in (:ids)"
            + " order by read.id, recent.help_request_id, recent.position",
        keys,
        parameters,
        (rs, n) ->
            new PreviousNote(note(rs), new HelpRequestId(rs.getObject("earlier_id", UUID.class))));
  }

  private static Note note(ResultSet rs) throws SQLException {
    return HelpRequestMapper.toDomain(
        new NoteRow(
            rs.getString("kind"),
            rs.getString("text"),
            rs.getObject("written_at", OffsetDateTime.class).toInstant(),
            rs.getObject("help_id", UUID.class)));
  }
}
