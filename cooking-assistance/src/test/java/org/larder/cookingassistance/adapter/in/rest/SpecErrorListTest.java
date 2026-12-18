package org.larder.cookingassistance.adapter.in.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Backlog #9 (step 4 r39): the spec names every code a client can get, per operation and in the
 * Problem's code list (gaps 1-3 of the error contract).
 */
class SpecErrorListTest {

  private static JsonNode spec;

  @BeforeAll
  static void readSpec() throws Exception {
    try (InputStream in =
        SpecErrorListTest.class
            .getClassLoader()
            .getResourceAsStream("api/cooking-assistance.openapi.yaml")) {
      spec = new ObjectMapper(new YAMLFactory()).readTree(in);
    }
  }

  @DisplayName(
      "each operation's description names the 422 codes the service answers once the schema has passed: createHelpRequest MISSING_FIELD (blank substitute requirements, INV-11), provideHelp 422 VALIDATION_FAILED (an amount finer than 3 decimals, INV-12), rejectHelp 422 MISSING_FIELD (a blank note, INV-06) -- backlog #9 gaps 2-3 (step 4 r39)")
  @ParameterizedTest
  @CsvSource({
    "createHelpRequest, MISSING_FIELD",
    "provideHelp, 422 VALIDATION_FAILED",
    "rejectHelp, 422 MISSING_FIELD"
  })
  void anOperationNamesItsRuleViolations(String operationId, String named) {
    assertThat(descriptionOf(operationId)).as(operationId).contains(named);
  }

  @DisplayName(
      "the Problem's code list says VALIDATION_FAILED is 400 for a body that breaks the schema and 422 for a domain rule, and names ERROR (a status the error map has no entry for) -- backlog #9 gaps 1, 3 (step 4 r39)")
  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"VALIDATION_FAILED[^.]*400[^.]*422", "(?<![A-Z_])ERROR(?![A-Z_])"})
  void theCodeListExplainsItsCodes(String regex) {
    String codes = spec.at("/components/schemas/Problem/properties/code/description").asText();

    assertThat(codes).containsPattern(regex);
  }

  private static String descriptionOf(String operationId) {
    List<String> descriptions = new ArrayList<>();
    spec.get("paths")
        .forEach(
            path ->
                path.forEach(
                    operation -> {
                      if (operationId.equals(operation.path("operationId").asText())) {
                        descriptions.add(operation.get("description").asText());
                      }
                    }));
    assertThat(descriptions).as(operationId).hasSize(1);
    return descriptions.get(0);
  }
}
