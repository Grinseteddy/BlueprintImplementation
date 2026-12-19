package org.larder.cookingassistance.adapter.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Backlog #13: the runtime validator (networknt json-schema-validator 1.5.9) turns 1e400 into
 * Infinity in its multipleOf check and answers 500; the scale of a budget (INV-27) and an amount
 * (INV-12) is the domain's rule (422), never multipleOf in a spec.
 */
class SpecNumbersTest {

  @DisplayName(
      "no schema of the spec has multipleOf: the scale of numbers stays the domain's 422 (INV-27, INV-12) -- backlog #13 (multipleOf defect, security review of increment 4)")
  @ParameterizedTest
  @ValueSource(
      strings = {"api/cooking-assistance.openapi.yaml", "api/cooking-assistance.asyncapi.yaml"})
  void noNumberHasMultipleOf(String spec) throws Exception {
    JsonNode root;
    try (InputStream in = getClass().getClassLoader().getResourceAsStream(spec)) {
      root = new ObjectMapper(new YAMLFactory()).readTree(in);
    }
    List<String> found = new ArrayList<>();
    collect(root, "", found);

    assertThat(found).as(spec).isEmpty();
  }

  private static void collect(JsonNode node, String pointer, List<String> found) {
    if (node.isObject()) {
      node.fields()
          .forEachRemaining(
              field -> {
                String at = pointer + "/" + field.getKey();
                if (field.getKey().equals("multipleOf")) {
                  found.add(at);
                }
                collect(field.getValue(), at, found);
              });
    } else if (node.isArray()) {
      for (int i = 0; i < node.size(); i++) {
        collect(node.get(i), pointer + "/" + i, found);
      }
    }
  }
}
