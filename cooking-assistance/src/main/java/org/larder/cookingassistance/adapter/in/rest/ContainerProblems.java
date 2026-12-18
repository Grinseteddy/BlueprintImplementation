package org.larder.cookingassistance.adapter.in.rest;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * The error map for statuses the servlet container answers before Spring sees the request (the
 * host's error report valve): the same codes, titles and types as the module's own answers (backlog
 * #9, P1-P3, step 4 r39).
 */
public final class ContainerProblems {

  private static final String ERROR = "ERROR";
  private static final String ERROR_TITLE = "The request could not be handled";

  private ContainerProblems() {}

  /**
   * The Allow header of a 405 the container answers itself: the methods the spec declares for the
   * path, as for OPTIONS (ADR0019, backlog #9).
   */
  public static String allowFor(String requestPath) {
    return String.join(", ", Spec.CONTRACT.methodsDeclaredFor(requestPath));
  }

  /** The spec, read once on the first container 405. */
  private static final class Spec {
    private static final OpenApiContract CONTRACT = new OpenApiContract();
  }

  /** The Problem as JSON for a status the container answers itself. */
  public static String json(int status) {
    NamedProblem named = namedFor(status);
    String code = named == null ? ERROR : named.name();
    String title = named == null ? ERROR_TITLE : named.title();
    return "{\"type\":\"%s\",\"title\":\"%s\",\"status\":%d,\"code\":\"%s\"}"
        .formatted(Problems.typeOf(code), title, status, code);
  }

  /** The same entry as a Spring response, for an error no handler of the module names. */
  static ResponseEntity<Object> response(HttpStatus status, HttpHeaders headers) {
    NamedProblem named = namedFor(status.value());
    return named == null
        ? Problems.response(status, ERROR, ERROR_TITLE, headers)
        : named.response(status, headers);
  }

  // 503 keeps its own entry; any other server error is an internal error; no entry: ERROR
  private static NamedProblem namedFor(int status) {
    return switch (status) {
      case 400 -> NamedProblem.VALIDATION_FAILED;
      case 404 -> NamedProblem.NOT_FOUND;
      case 405 -> NamedProblem.METHOD_NOT_ALLOWED;
      case 406 -> NamedProblem.NOT_ACCEPTABLE;
      case 413 -> NamedProblem.PAYLOAD_TOO_LARGE;
      case 415 -> NamedProblem.UNSUPPORTED_MEDIA_TYPE;
      case 503 -> NamedProblem.SERVICE_UNAVAILABLE;
      default -> status >= 500 ? NamedProblem.INTERNAL_ERROR : null;
    };
  }
}
