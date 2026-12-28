package org.larder.cookingassistance.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.larder.cookingassistance.application.Actor;
import org.larder.cookingassistance.application.HelpRequestFilter;
import org.larder.cookingassistance.application.HelpRequestView;
import org.larder.cookingassistance.application.Page;
import org.larder.cookingassistance.application.Role;
import org.larder.cookingassistance.domain.helprequest.AskedProvider;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestRepository;
import org.larder.cookingassistance.domain.helprequest.HelpRequestStatus;
import org.larder.cookingassistance.domain.helprequest.ProviderState;
import org.larder.cookingassistance.fixtures.HelpRequests;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

/** The query adapter reads one help request as one consistent snapshot (ADR0016, QS-07). */
@SpringBootTest(classes = PersistenceTestApplication.class)
@Import(PostgresTestContainer.class)
class JdbcHelpRequestQueriesIT {

  // SEC-18: the requester reads her request (reader added in step 11 of increment 4, user)
  static final Actor LENA_READING = new Actor(HelpRequests.LENA, Set.of(Role.COOK), false);

  @Autowired JdbcClient jdbc;
  @Autowired DataSource dataSource;
  @Autowired HelpRequestRepository helpRequests;

  @BeforeEach
  void emptyTables() {
    jdbc.sql("delete from outbox").update();
    jdbc.sql("delete from help_request_note").update();
    jdbc.sql("delete from help").update();
    jdbc.sql("delete from asked_provider").update();
    jdbc.sql("delete from help_request").update();
  }

  @DisplayName(
      "Jonas's answer commits while Lena's request is being read -> one snapshot: status OPEN with COMMUNITY ASKED, never ANSWERED with ASKED -- B3-S02 US-CA-03 op getHelpRequestById ADR0016")
  @Test
  void aConcurrentAnswerDoesNotTearTheView() {
    helpRequests.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY));
    DataSource answeredAfterFirstStatement =
        afterFirstStatement(
            () -> {
              HelpRequest lenas = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
              HelpRequests.communityMemberExplainsStep4(
                  lenas, HelpRequests.HELP_ID, HelpRequests.JONAS);
              helpRequests.save(lenas);
            });
    JdbcHelpRequestQueries queries =
        new JdbcHelpRequestQueries(
            JdbcClient.create(answeredAfterFirstStatement),
            new DataSourceTransactionManager(answeredAfterFirstStatement));

    HelpRequestView view = queries.byId(HelpRequests.HELP_REQUEST_ID, LENA_READING).orElseThrow();

    assertThat(view.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(view.askedProviders())
        .extracting(AskedProvider::state)
        .containsExactly(ProviderState.ASKED);
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().status())
        .as("the answer did commit meanwhile")
        .isEqualTo(HelpRequestStatus.ANSWERED);
  }

  /** The data source, running another writer once, right after the first statement executed. */
  private DataSource afterFirstStatement(Runnable anotherWriter) {
    AtomicBoolean done = new AtomicBoolean();
    return proxy(
        DataSource.class,
        (source, method, args) -> {
          Object result = invoke(method, dataSource, args);
          if (!(result instanceof Connection connection)) {
            return result;
          }
          return proxy(
              Connection.class,
              (c, m, a) -> {
                Object made = invoke(m, connection, a);
                if (!(made instanceof PreparedStatement statement)) {
                  return made;
                }
                return proxy(
                    PreparedStatement.class,
                    (s, sm, sa) -> {
                      Object executed = invoke(sm, statement, sa);
                      if (sm.getName().startsWith("execute") && done.compareAndSet(false, true)) {
                        anotherWriter.run();
                      }
                      return executed;
                    });
              });
        });
  }

  @DisplayName(
      "T15c a page of 20 of Lena's requests -> read with at most 6 statements, however many rows the page holds -- B3-S03 US-CA-03 ADR0016 QS-03 QS-11 backlog #15 op listHelpRequests")
  @Test
  void aPageIsReadWithAFixedNumberOfStatements() {
    for (int n = 1; n <= 20; n++) {
      helpRequests.save(
          HelpRequest.requestHelpWithPreparationStep(
              new HelpRequestId(UUID.fromString("01a1b1cd-8a80-7000-8000-%012d".formatted(n))),
              HelpRequests.LENA,
              "How do I keep the sauce from splitting?",
              "Step 4 of my Hollandaise keeps splitting",
              HelpRequests.HOLLANDAISE,
              HelpRequests.STEP_4,
              Set.of(HelpProviderType.COMMUNITY),
              HelpRequests.FRIDAY_18_00));
    }
    AtomicInteger statements = new AtomicInteger();
    DataSource counted = afterStatement(Integer.MAX_VALUE, () -> {}, statements);
    JdbcHelpRequestQueries queries =
        new JdbcHelpRequestQueries(
            JdbcClient.create(counted), new DataSourceTransactionManager(counted));

    Page<HelpRequestView> page =
        queries.list(
            new HelpRequestFilter(Optional.empty(), Optional.empty(), Optional.empty()),
            20,
            Optional.empty(),
            LENA_READING);

    assertThat(page.items()).hasSize(20);
    assertThat(statements.get()).isLessThanOrEqualTo(6);
  }

  /** The data source, running another writer once, right after the n-th statement executed. */
  private DataSource afterStatement(int n, Runnable anotherWriter) {
    return afterStatement(n, anotherWriter, new AtomicInteger());
  }

  /** As above, counting the executed statements into {@code executed}. */
  private DataSource afterStatement(int n, Runnable anotherWriter, AtomicInteger executed) {
    return proxy(
        DataSource.class,
        (source, method, args) -> {
          Object result = invoke(method, dataSource, args);
          if (!(result instanceof Connection connection)) {
            return result;
          }
          return proxy(
              Connection.class,
              (c, m, a) -> {
                Object made = invoke(m, connection, a);
                if (!(made instanceof PreparedStatement statement)) {
                  return made;
                }
                return proxy(
                    PreparedStatement.class,
                    (st, sm, sa) -> {
                      Object done = invoke(sm, statement, sa);
                      if (sm.getName().startsWith("execute") && executed.incrementAndGet() == n) {
                        anotherWriter.run();
                      }
                      return done;
                    });
              });
        });
  }

  private static Object invoke(Method method, Object target, Object[] args) throws Throwable {
    try {
      return method.invoke(target, args);
    } catch (InvocationTargetException e) {
      throw e.getCause();
    }
  }

  @DisplayName(
      "S1 Lena's cancel with a note commits while her request is being read -> one snapshot: status OPEN with no notes and the same Helps, or CANCELLED with the cancellation note, never torn -- B3-S03 US-CA-03 INV-08 op getHelpRequestById ADR0016")
  @Test
  void notesAndHelpsComeFromTheSameSnapshot() {
    helpRequests.save(HelpRequests.lenaAsksAboutStep4(HelpProviderType.COMMUNITY));
    // the cancel commits between the notes read and the request read: a torn view would show
    // CANCELLED without the note
    DataSource cancelledAfterTheNotes =
        afterStatement(
            2,
            () -> {
              HelpRequest lenas = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
              lenas.cancel(Optional.of("an ice cube saved it"), HelpRequests.FRIDAY_18_10);
              helpRequests.save(lenas);
            });
    JdbcHelpRequestQueries queries =
        new JdbcHelpRequestQueries(
            JdbcClient.create(cancelledAfterTheNotes),
            new DataSourceTransactionManager(cancelledAfterTheNotes));

    HelpRequestView view = queries.byId(HelpRequests.HELP_REQUEST_ID, LENA_READING).orElseThrow();

    assertThat(view.status()).isEqualTo(HelpRequestStatus.OPEN);
    assertThat(view.notes()).isEmpty();
    assertThat(view.acceptedHelp()).isEmpty();
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().status())
        .as("the cancel did commit meanwhile")
        .isEqualTo(HelpRequestStatus.CANCELLED);
  }

  @DisplayName(
      "Lena's catastrophe request without a recipe is read -> no recipe in the view, not an empty RecipeId -- B4-S01 US-CA-04 INV-19 op getHelpRequestById (backlog #12)")
  @Test
  void aCatastropheWithoutRecipeIsReadWithoutRecipe() {
    helpRequests.save(
        HelpRequests.lenaAsksAboutBurntChicken(
            Optional.empty(), List.of(), HelpProviderType.GRANDMA_AVATAR));
    JdbcHelpRequestQueries queries =
        new JdbcHelpRequestQueries(
            JdbcClient.create(dataSource), new DataSourceTransactionManager(dataSource));

    HelpRequestView view = queries.byId(HelpRequests.HELP_REQUEST_ID, LENA_READING).orElseThrow();

    assertThat(view.recipe()).isNull();
  }

  private static <T> T proxy(Class<T> type, InvocationHandler handler) {
    return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
  }
}
