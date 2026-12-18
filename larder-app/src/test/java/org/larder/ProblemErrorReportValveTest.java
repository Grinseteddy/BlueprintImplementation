package org.larder;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Backlog #9 gaps 4 and 6 (P1-P3, transport-error titles): an error Tomcat answers itself carries
 * the same code, title and type as the module's error map.
 */
class ProblemErrorReportValveTest {

  @DisplayName(
      "a status the container answers itself -> the error map's code and sentence title, the type its code in kebab case under https://larder.org/problems/; 503 SERVICE_UNAVAILABLE, other 5xx INTERNAL_ERROR, a status without an entry ERROR -- backlog #9 P1-P3 (step 4 r39)")
  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "400 | VALIDATION_FAILED      | The request does not match the API contract",
        "404 | NOT_FOUND              | Resource not found",
        "405 | METHOD_NOT_ALLOWED     | The method is not allowed for this resource",
        "406 | NOT_ACCEPTABLE         | The requested media type is not offered",
        "413 | PAYLOAD_TOO_LARGE      | The request body is larger than 1 MB",
        "415 | UNSUPPORTED_MEDIA_TYPE | The content type is not supported",
        "500 | INTERNAL_ERROR         | Unexpected error",
        "502 | INTERNAL_ERROR         | Unexpected error",
        "503 | SERVICE_UNAVAILABLE    | Service unavailable",
        "414 | ERROR                  | The request could not be handled",
        "431 | ERROR                  | The request could not be handled",
        "499 | ERROR                  | The request could not be handled"
      })
  void aContainerErrorIsTheErrorMapsProblem(int status, String code, String title)
      throws Exception {
    JsonNode problem =
        new ObjectMapper().readTree(ProblemErrorReports.ProblemErrorReportValve.problem(status));

    assertThat(problem.get("code").asText()).isEqualTo(code);
    assertThat(problem.get("title").asText()).isEqualTo(title);
    assertThat(problem.get("status").asInt()).isEqualTo(status);
    assertThat(problem.get("type").asText())
        .isEqualTo(
            "https://larder.org/problems/" + code.toLowerCase(Locale.ROOT).replace('_', '-'));
  }
}
