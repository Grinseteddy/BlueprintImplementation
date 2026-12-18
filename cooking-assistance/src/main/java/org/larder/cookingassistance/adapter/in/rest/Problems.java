package org.larder.cookingassistance.adapter.in.rest;

import java.net.URI;
import java.util.Locale;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

/** Problem Details (RFC 9457) with the API's domain code; the type is the code in kebab case. */
final class Problems {

  private static final String CODE = "code";

  private Problems() {}

  static ProblemDetail of(HttpStatus status, String code, String title) {
    ProblemDetail problem = ProblemDetail.forStatus(status);
    problem.setType(URI.create(typeOf(code)));
    problem.setTitle(title);
    problem.setProperty(CODE, code);
    return problem;
  }

  /** The Problem's type: the code in kebab case under the API's problem namespace. */
  static String typeOf(String code) {
    return "https://larder.org/problems/" + code.toLowerCase(Locale.ROOT).replace('_', '-');
  }

  /** The response answering the Problem under its status, with the given headers. */
  static ResponseEntity<Object> response(
      HttpStatus status, String code, String title, HttpHeaders headers) {
    return ResponseEntity.status(status).headers(headers).body(of(status, code, title));
  }

  /** Whether the Problem already carries the API's domain code. */
  static boolean carriesCode(ProblemDetail problem) {
    return problem.getProperties() != null && problem.getProperties().containsKey(CODE);
  }
}
