package org.larder.cookingassistance.adapter.in.rest;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.core.read.ListAppender;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.larder.cookingassistance.application.HelpRequestNotFound;
import org.larder.cookingassistance.application.HelpRequestNotReadable;
import org.larder.cookingassistance.application.NotAuthorized;
import org.larder.cookingassistance.application.Role;
import org.larder.cookingassistance.domain.helprequest.AnswerDoesNotMatchRequest;
import org.larder.cookingassistance.domain.helprequest.AnswerTooLate;
import org.larder.cookingassistance.domain.helprequest.ChefNotAllowed;
import org.larder.cookingassistance.domain.helprequest.DeadlineNotPassed;
import org.larder.cookingassistance.domain.helprequest.DomainRejection;
import org.larder.cookingassistance.domain.helprequest.GuestsOutOfBounds;
import org.larder.cookingassistance.domain.helprequest.HelpAlreadyRejected;
import org.larder.cookingassistance.domain.helprequest.HelpNotInRequest;
import org.larder.cookingassistance.domain.helprequest.HelpRequestId;
import org.larder.cookingassistance.domain.helprequest.HelpRequestStatus;
import org.larder.cookingassistance.domain.helprequest.IngredientRequired;
import org.larder.cookingassistance.domain.helprequest.InvalidHelpRequestState;
import org.larder.cookingassistance.domain.helprequest.MenuAlreadyPending;
import org.larder.cookingassistance.domain.helprequest.NoHelpProviderChosen;
import org.larder.cookingassistance.domain.helprequest.NoSubstituteProposed;
import org.larder.cookingassistance.domain.helprequest.OwnRequest;
import org.larder.cookingassistance.domain.helprequest.PictureLinkNotSecure;
import org.larder.cookingassistance.domain.helprequest.PreparationStepRequired;
import org.larder.cookingassistance.domain.helprequest.ProviderNotAsked;
import org.larder.cookingassistance.domain.helprequest.RecipeRequired;
import org.larder.cookingassistance.domain.helprequest.RejectionNoteRequired;
import org.larder.cookingassistance.domain.helprequest.ServingsOutOfBounds;
import org.larder.cookingassistance.domain.helprequest.SubstituteRejectedBefore;
import org.larder.cookingassistance.domain.helprequest.SubstituteRequirementsRequired;
import org.larder.cookingassistance.domain.helprequest.TooManyPictures;
import org.slf4j.LoggerFactory;
import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.method.annotation.ExceptionHandlerMethodResolver;
import org.springframework.web.server.ResponseStatusException;

/**
 * The error map (OpenAPI 1.0.14 Problem codes, P11): each domain rejection -> status, code and
 * rule.
 */
class ProblemDetailsAdviceTest {

  static Stream<Arguments> rejections() {
    return Stream.of(
        Arguments.of(new ChefNotAllowed(), 422, "CHEF_NOT_ALLOWED", "INV-01"),
        Arguments.of(new NoHelpProviderChosen(), 422, "VALIDATION_FAILED", "INV-01"),
        Arguments.of(new RecipeRequired(), 422, "MISSING_FIELD", "INV-02"),
        Arguments.of(new PreparationStepRequired(), 422, "MISSING_FIELD", "INV-02"),
        Arguments.of(new TooManyPictures(), 422, "TOO_MANY_PICTURES", "INV-38"),
        Arguments.of(new PictureLinkNotSecure(), 422, "INVALID_PICTURE_LINK", "INV-38"),
        Arguments.of(
            new AnswerDoesNotMatchRequest(), 422, "ANSWER_DOES_NOT_MATCH_REQUEST", "INV-37"),
        Arguments.of(new OwnRequest(), 403, "OWN_REQUEST", "INV-36"),
        Arguments.of(new ProviderNotAsked(), 403, "PROVIDER_NOT_ASKED", "INV-01"),
        Arguments.of(
            new InvalidHelpRequestState(HelpRequestStatus.CANCELLED),
            409,
            "INVALID_STATE",
            "LIFECYCLE"),
        Arguments.of(new AnswerTooLate(), 409, "INVALID_STATE", "INV-09"),
        Arguments.of(new DeadlineNotPassed(), 409, "INVALID_STATE", "INV-09"),
        Arguments.of(new HelpAlreadyRejected(), 409, "INVALID_STATE", "INV-39"),
        Arguments.of(new HelpNotInRequest(), 404, "NOT_FOUND", "INV-05"),
        Arguments.of(new RejectionNoteRequired(), 422, "MISSING_FIELD", "INV-06"),
        Arguments.of(new GuestsOutOfBounds(), 422, "VALIDATION_FAILED", "INV-27"),
        Arguments.of(new ServingsOutOfBounds(), 422, "VALIDATION_FAILED", "INV-32"),
        Arguments.of(new MenuAlreadyPending(), 409, "INVALID_STATE", "INV-34"));
  }

  @DisplayName(
      "OWN_REQUEST -> 403 whose title names both: answering one's own request and asking oneself as the Chef -- B3-S02,B1-S01 US-CA-03,US-CA-01a INV-36 R4.E4 (step 3 r38) op provideHelp,createHelpRequest")
  @Test
  void ownRequestTitleNamesAskingOneself() {
    ResponseEntity<Object> response =
        new ProblemDetailsAdvice().handleDomainRejection(new OwnRequest());

    assertThat(((ProblemDetail) response.getBody()).getTitle())
        .isEqualTo("A cook never answers their own request nor asks themself as the Chef");
  }

  @DisplayName(
      "each of the 18 domain rejections -> its status (OWN_REQUEST, PROVIDER_NOT_ASKED 403; NOT_FOUND 404; INVALID_STATE 409; the rest 422), its code and its rule -- B3-S01,B3-S02,B3-S03,B3-S04,B3-S05,B3-S06 US-CA-03 op createHelpRequest,provideHelp,cancelHelpRequest,acceptHelp,rejectHelp; US-CA-01a/b INV-27 INV-32 INV-34 (step 3 r38)")
  @ParameterizedTest(name = "{2} -> {1}")
  @MethodSource("rejections")
  void domainRejectionsMapToStatusCodeAndRule(
      DomainRejection rejection, int status, String code, String rule) {
    ResponseEntity<Object> response = new ProblemDetailsAdvice().handleDomainRejection(rejection);

    assertThat(response.getStatusCode().value()).isEqualTo(status);
    ProblemDetail problem = (ProblemDetail) response.getBody();
    assertThat(problem.getStatus()).isEqualTo(status);
    assertThat(problem.getProperties()).containsEntry("code", code).containsEntry("rule", rule);
  }

  static Stream<Arguments> refusalsOfTheCaller() {
    return Stream.of(
        Arguments.of(new OwnRequest(), "OWN_REQUEST"),
        Arguments.of(new ProviderNotAsked(), "PROVIDER_NOT_ASKED"));
  }

  @DisplayName(
      "L3 a domain rejection that refuses the caller (403) -> one WARN line with status and code -- B3-S02 US-CA-03 OWASP-A09 QS-14 SEC-06")
  @ParameterizedTest(name = "{1}")
  @MethodSource("refusalsOfTheCaller")
  void refusalsOfTheCallerAreLogged(DomainRejection refusal, String code) {
    List<ILoggingEvent> lines =
        adviceLogLines(() -> new ProblemDetailsAdvice().handleDomainRejection(refusal));

    assertThat(lines)
        .singleElement()
        .satisfies(
            line -> {
              assertThat(line.getLevel()).isEqualTo(Level.WARN);
              assertThat(line.getFormattedMessage()).contains("403", code);
            });
  }

  @DisplayName(
      "L3 a business refusal (422, 409) -> no log line: it is the normal answer, not a security event -- B3-S02 US-CA-03 OWASP-A09 SEC-06")
  @Test
  void businessRefusalsAreNotLogged() {
    assertThat(
            adviceLogLines(
                () -> new ProblemDetailsAdvice().handleDomainRejection(new RecipeRequired())))
        .as("422")
        .isEmpty();
    assertThat(
            adviceLogLines(
                () -> new ProblemDetailsAdvice().handleDomainRejection(new AnswerTooLate())))
        .as("409")
        .isEmpty();
  }

  static Stream<Arguments> refusedCommands() {
    return Stream.of(
        Arguments.of(new NotAuthorized("Provide help", Role.COMMUNITY), "NOT_AUTHORIZED"),
        Arguments.of(NotAuthorized.requesterOnly("Cancel help request"), "NOT_REQUESTER"));
  }

  @DisplayName(
      "L4 a command the caller may not issue (403) -> one WARN line with status and code -- B3-S03 US-CA-03 OWASP-A09 QS-14 SEC-06")
  @ParameterizedTest(name = "{1}")
  @MethodSource("refusedCommands")
  void refusedCommandsAreLogged(NotAuthorized refusal, String code) {
    List<ILoggingEvent> lines =
        adviceLogLines(() -> new ProblemDetailsAdvice().handleNotAuthorized(refusal));

    assertThat(lines)
        .singleElement()
        .satisfies(
            line -> {
              assertThat(line.getLevel()).isEqualTo(Level.WARN);
              assertThat(line.getFormattedMessage()).contains("403", code);
            });
  }

  @DisplayName(
      "L5 a write on a help request the caller may not read (404) -> the same NOT_FOUND body as an unknown id and one WARN line with status and code, without the id; an unknown id -> no log line -- B3-S02 US-CA-03 ADR0013 OWASP-A09 QS-14 SEC-06 SEC-26 SEC-27")
  @Test
  void anUnreadableRequestIsLoggedLikeARefusal() {
    HelpRequestId id = new HelpRequestId(UUID.fromString("0193a1b2-c3d4-7e5f-8a6b-7c8d9e0f1a2b"));
    List<ResponseEntity<Object>> answers = new ArrayList<>();

    List<ILoggingEvent> unreadable =
        adviceLogLines(() -> answers.add(handled(new HelpRequestNotReadable(id))));
    List<ILoggingEvent> unknown =
        adviceLogLines(() -> answers.add(handled(new HelpRequestNotFound(id))));

    assertThat(answers.get(0).getStatusCode().value()).isEqualTo(404);
    assertThat(answers.get(0).getBody()).isEqualTo(answers.get(1).getBody());
    assertThat(unreadable)
        .singleElement()
        .satisfies(
            line -> {
              assertThat(line.getLevel()).isEqualTo(Level.WARN);
              assertThat(line.getFormattedMessage()).isEqualTo("Refused: 404 NOT_READABLE");
            });
    assertThat(unknown).isEmpty();
  }

  /** The advice's answer to {@code thrown}, through the handler Spring would pick. */
  private static ResponseEntity<Object> handled(Exception thrown) {
    ProblemDetailsAdvice advice = new ProblemDetailsAdvice();
    Method handler =
        new ExceptionHandlerMethodResolver(ProblemDetailsAdvice.class).resolveMethod(thrown);
    try {
      Object answer =
          handler.getParameterCount() == 0
              ? handler.invoke(advice)
              : handler.invoke(advice, thrown);
      @SuppressWarnings("unchecked")
      ResponseEntity<Object> response = (ResponseEntity<Object>) answer;
      return response;
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  @DisplayName(
      "T17 unexpected error whose message and cause repeat what Lena wrote -> 500 INTERNAL_ERROR; the ERROR line names both types with their frames, no message text -- B3-S01 US-CA-03 ADR0019 ADR0020 QS-12 backlog #17")
  @Test
  void anUnexpectedErrorIsLoggedWithoutItsMessages() {
    RuntimeException unexpected =
        new RuntimeException(
            "title Lena's tiramisu, lena@example.org",
            new IllegalStateException("Key (title)=(Lena's tiramisu)"));
    List<ResponseEntity<Object>> responses = new ArrayList<>();

    List<ILoggingEvent> lines =
        adviceLogLines(
            () -> responses.add(new ProblemDetailsAdvice().handleUnexpected(unexpected)));

    assertThat(responses.get(0).getStatusCode().value()).isEqualTo(500);
    ILoggingEvent line = lines.stream().filter(l -> l.getLevel() == Level.ERROR).findFirst().get();
    assertThat(line.getFormattedMessage() + textOf(line.getThrowableProxy()))
        .doesNotContain("Lena")
        .doesNotContain("lena@example.org");
    IThrowableProxy logged = line.getThrowableProxy();
    assertThat(logged.getMessage()).isEqualTo(RuntimeException.class.getName());
    assertThat(logged.getCause().getMessage()).isEqualTo(IllegalStateException.class.getName());
    assertThat(logged.getStackTraceElementProxyArray()[0].getStackTraceElement())
        .isEqualTo(unexpected.getStackTrace()[0]);
  }

  @DisplayName(
      "T17c unexpected error whose cause chain loops back to itself -> 500 INTERNAL_ERROR; the ERROR line names each type once -- B3-S01 US-CA-03 ADR0020 backlog #17")
  @Test
  void aCyclicCauseChainIsLoggedOnce() {
    RuntimeException unexpected = new RuntimeException("first");
    IllegalStateException cause = new IllegalStateException("second", unexpected);
    unexpected.initCause(cause);
    List<ResponseEntity<Object>> responses = new ArrayList<>();

    List<ILoggingEvent> lines =
        adviceLogLines(
            () -> responses.add(new ProblemDetailsAdvice().handleUnexpected(unexpected)));

    assertThat(responses.get(0).getStatusCode().value()).isEqualTo(500);
    IThrowableProxy logged =
        lines.stream()
            .filter(l -> l.getLevel() == Level.ERROR)
            .findFirst()
            .get()
            .getThrowableProxy();
    assertThat(logged.getMessage()).isEqualTo(RuntimeException.class.getName());
    assertThat(logged.getCause().getMessage()).isEqualTo(IllegalStateException.class.getName());
    assertThat(logged.getCause().getCause()).isNull();
  }

  /** Every message along a logged exception's cause chain. */
  private static String textOf(IThrowableProxy logged) {
    StringBuilder text = new StringBuilder();
    for (IThrowableProxy at = logged; at != null; at = at.getCause()) {
      text.append(' ').append(at.getMessage());
    }
    return text.toString();
  }

  /** The advice's log lines while {@code handling} runs. */
  private static List<ILoggingEvent> adviceLogLines(Runnable handling) {
    ListAppender<ILoggingEvent> lines = new ListAppender<>();
    lines.start();
    Logger adviceLog = (Logger) LoggerFactory.getLogger(ProblemDetailsAdvice.class);
    adviceLog.addAppender(lines);
    try {
      handling.run();
    } finally {
      adviceLog.detachAppender(lines);
    }
    return lines.list;
  }

  @DisplayName(
      "no database connection (CannotGetJdbcConnectionException) -> 503 SERVICE_UNAVAILABLE Problem, no detail -- B3-S01 US-CA-03 QS-05 (step 9 r1 from step 12, DatabaseOutageIT)")
  @Test
  void missingDatabaseConnectionIsServiceUnavailable() {
    ResponseEntity<Object> response = new ProblemDetailsAdvice().handleDatabaseUnavailable();

    ProblemDetail problem = (ProblemDetail) response.getBody();
    assertThat(response.getStatusCode().value()).isEqualTo(503);
    assertThat(problem.getProperties()).containsEntry("code", "SERVICE_UNAVAILABLE");
    assertThat(problem.getDetail()).isNull();
  }

  @DisplayName(
      "no connection for a transaction (CannotCreateTransactionException) -> handled as a missing database connection, 503 -- B3-S01 US-CA-03 QS-05 (step 9 r1 from step 12, DatabaseOutageIT)")
  @Test
  void noConnectionForATransactionIsServiceUnavailable() {
    Method handler =
        new ExceptionHandlerMethodResolver(ProblemDetailsAdvice.class)
            .resolveMethod(new CannotCreateTransactionException("Could not open JDBC Connection"));

    assertThat(handler).isNotNull();
    assertThat(handler.getName()).isEqualTo("handleDatabaseUnavailable");
  }

  @DisplayName(
      "a failed rollback after a lost connection (TransactionSystemException over DataAccessResourceFailureException) -> 503 SERVICE_UNAVAILABLE -- B3-S01 US-CA-03 QS-05 (step 9 r1 from step 12, DatabaseOutageIT)")
  @Test
  void failedRollbackAfterALostConnectionIsServiceUnavailable() {
    TransactionSystemException rollbackFailed =
        new TransactionSystemException("JDBC rollback failed");
    rollbackFailed.initApplicationException(
        new DataAccessResourceFailureException("Read timed out"));

    ResponseEntity<Object> response =
        new ProblemDetailsAdvice().handleTransactionSystem(rollbackFailed);

    assertThat(response.getStatusCode().value()).isEqualTo(503);
    assertThat(((ProblemDetail) response.getBody()).getProperties())
        .containsEntry("code", "SERVICE_UNAVAILABLE");
  }

  @DisplayName(
      "any other TransactionSystemException -> 500 INTERNAL_ERROR, as before -- B3-S01 US-CA-03 edge (step 9 r1 from step 12)")
  @Test
  void otherTransactionFailureIsAnInternalError() {
    ResponseEntity<Object> response =
        new ProblemDetailsAdvice()
            .handleTransactionSystem(new TransactionSystemException("commit failed"));

    assertThat(response.getStatusCode().value()).isEqualTo(500);
    assertThat(((ProblemDetail) response.getBody()).getProperties())
        .containsEntry("code", "INTERNAL_ERROR");
  }

  private static ProblemDetail frameworkError(Exception error) throws Exception {
    ResponseEntity<Object> response =
        new ProblemDetailsAdvice()
            .handleException(error, new ServletWebRequest(new MockHttpServletRequest()));
    return (ProblemDetail) response.getBody();
  }

  @DisplayName(
      "Spring's own 500 (conversion not supported) -> 500 INTERNAL_ERROR Problem, type .../internal-error -- B3-S01,B3-S02 US-CA-03 edge")
  @Test
  void frameworkServerErrorIsAnInternalError() throws Exception {
    ProblemDetail problem =
        frameworkError(new ConversionNotSupportedException("x", Integer.class, null));

    assertThat(problem.getStatus()).isEqualTo(500);
    assertThat(problem.getProperties()).containsEntry("code", "INTERNAL_ERROR");
    assertThat(problem.getType()).hasToString("https://larder.org/problems/internal-error");
  }

  @DisplayName(
      "Spring's own 503 (async request timed out) -> 503 SERVICE_UNAVAILABLE \"Service unavailable\", as the container's 503 -- backlog #9 P3 (step 4 r39)")
  @Test
  void frameworkServiceUnavailableKeepsItsEntry() throws Exception {
    ProblemDetail problem = frameworkError(new AsyncRequestTimeoutException());

    assertThat(problem.getStatus()).isEqualTo(503);
    assertThat(problem.getProperties()).containsEntry("code", "SERVICE_UNAVAILABLE");
    assertThat(problem.getTitle()).isEqualTo("Service unavailable");
  }

  @DisplayName(
      "Spring's own 404, 413 or 414 that no handler names -> the container's entry: NOT_FOUND \"Resource not found\", PAYLOAD_TOO_LARGE with its sentence title, ERROR \"The request could not be handled\" -- backlog #9 (step 4 r39, one error map)")
  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "404 | NOT_FOUND         | Resource not found",
        "413 | PAYLOAD_TOO_LARGE | The request body is larger than 1 MB",
        "414 | ERROR             | The request could not be handled"
      })
  void frameworkErrorsFollowTheContainersMap(int status, String code, String title)
      throws Exception {
    ProblemDetail problem =
        frameworkError(new ResponseStatusException(HttpStatusCode.valueOf(status)));

    assertThat(problem.getStatus()).isEqualTo(status);
    assertThat(problem.getProperties()).containsEntry("code", code);
    assertThat(problem.getTitle()).isEqualTo(title);
  }

  @DisplayName(
      "Spring's own 400 (missing request parameter) -> 400 VALIDATION_FAILED Problem -- B3-S01,B3-S02 US-CA-03 edge")
  @Test
  void frameworkBadRequestIsAValidationFailure() throws Exception {
    ProblemDetail problem =
        frameworkError(new MissingServletRequestParameterException("limit", "Integer"));

    assertThat(problem.getStatus()).isEqualTo(400);
    assertThat(problem.getProperties()).containsEntry("code", "VALIDATION_FAILED");
  }

  @DisplayName(
      "the generated DTO's bean validation refuses title (must not be null) -> 400 VALIDATION_FAILED, detail names the field and its violation -- B3-S01 US-CA-03 op createHelpRequest (backlog #10)")
  @Test
  void beanValidationFailureNamesTheViolation() throws Exception {
    ResponseEntity<Object> response =
        beanValidationRefused(new FieldError("helpRequest", "title", "must not be null"));

    ProblemDetail problem = (ProblemDetail) response.getBody();
    assertThat(response.getStatusCode().value()).isEqualTo(400);
    assertThat(problem.getProperties()).containsEntry("code", "VALIDATION_FAILED");
    assertThat(problem.getDetail()).isEqualTo("title: must not be null");
  }

  @DisplayName(
      "bean validation refuses title and description -> detail names both, sorted by field, joined with '; ' -- B3-S01 US-CA-03 op createHelpRequest (backlog #10)")
  @Test
  void beanValidationFailuresAreNamedInFieldOrder() throws Exception {
    ResponseEntity<Object> response =
        beanValidationRefused(
            new FieldError("helpRequest", "title", "must not be null"),
            new FieldError("helpRequest", "description", "size must be between 1 and 4000"));

    assertThat(((ProblemDetail) response.getBody()).getDetail())
        .isEqualTo("description: size must be between 1 and 4000; title: must not be null");
  }

  @DisplayName(
      "bean validation refuses a title -> detail does not repeat the rejected value -- B3-S01 US-CA-03 op createHelpRequest OWASP-A09 (backlog #10)")
  @Test
  void beanValidationDetailDoesNotRepeatTheRejectedValue() throws Exception {
    ResponseEntity<Object> response =
        beanValidationRefused(
            new FieldError(
                "helpRequest",
                "title",
                "secret text",
                false,
                null,
                null,
                "size must be between 1 and 3"));

    assertThat(((ProblemDetail) response.getBody()).getDetail())
        .isEqualTo("title: size must be between 1 and 3")
        .doesNotContain("secret text");
  }

  /** The advice's answer when the generated DTO's bean validation reports {@code errors}. */
  private static ResponseEntity<Object> beanValidationRefused(FieldError... errors)
      throws Exception {
    BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "helpRequest");
    for (FieldError error : errors) {
      result.addError(error);
    }
    MethodParameter body = new MethodParameter(String.class.getMethod("valueOf", Object.class), 0);
    return new ProblemDetailsAdvice()
        .handleMethodArgumentNotValid(
            new MethodArgumentNotValidException(body, result),
            new HttpHeaders(),
            HttpStatus.BAD_REQUEST,
            new ServletWebRequest(new MockHttpServletRequest()));
  }

  @DisplayName(
      "IngredientRequired and SubstituteRequirementsRequired -> 422 MISSING_FIELD, rule INV-11; NoSubstituteProposed -> 422 VALIDATION_FAILED, rule INV-12; SubstituteRejectedBefore -> 422 SUBSTITUTE_REJECTED_BEFORE, rule INV-15 -- B2-S01,B2-S02 US-CA-02 error map")
  @Test
  void theRejectionsOfIncrementTwoAreMapped() {
    assertMapped(new IngredientRequired(), 422, "MISSING_FIELD", "INV-11");
    assertMapped(new SubstituteRequirementsRequired(), 422, "MISSING_FIELD", "INV-11");
    assertMapped(new NoSubstituteProposed(), 422, "VALIDATION_FAILED", "INV-12");
    assertMapped(new SubstituteRejectedBefore(), 422, "SUBSTITUTE_REJECTED_BEFORE", "INV-15");
  }

  private static void assertMapped(
      DomainRejection rejection, int status, String code, String rule) {
    ResponseEntity<Object> response = new ProblemDetailsAdvice().handleDomainRejection(rejection);

    assertThat(response.getStatusCode().value()).isEqualTo(status);
    assertThat(((ProblemDetail) response.getBody()).getProperties())
        .containsEntry("code", code)
        .containsEntry("rule", rule);
  }
}
