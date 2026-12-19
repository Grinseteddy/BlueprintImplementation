package org.larder.cookingassistance.adapter.messaging;

import com.fasterxml.jackson.core.JsonPointer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The approved AsyncAPI spec as consumers and the relay read it: component schemas (JSON Schema
 * draft-07, the base of the AsyncAPI schema format; formats asserted).
 */
public final class AsyncApiContract {

  private static final String SPEC = "api/cooking-assistance.asyncapi.yaml";
  private static final String ONE_OF = "/oneOf/";

  private final JsonNode spec = readSpec();
  private final JsonSchemaFactory factory =
      JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
  private final SchemaValidatorsConfig config =
      SchemaValidatorsConfig.builder().formatAssertionsEnabled(true).build();
  private final Map<String, JsonSchema> schemas = new ConcurrentHashMap<>();

  /** The address of the channel that carries the message with this name. */
  public Optional<String> channelAddressOf(String messageName) {
    for (JsonNode channel : spec.get("channels")) {
      for (JsonNode message : channel.path("messages")) {
        if (messageName.equals(spec.at(pointer(message)).path("name").asText())) {
          return Optional.of(channel.get("address").asText());
        }
      }
    }
    return Optional.empty();
  }

  /** The name of the component schema of the payload of the message with this name. */
  public Optional<String> payloadSchemaOf(String messageName) {
    for (JsonNode message : spec.path("components").path("messages")) {
      if (messageName.equals(message.path("name").asText())) {
        String payload = pointer(message.get("payload"));
        return Optional.of(payload.substring(payload.lastIndexOf('/') + 1));
      }
    }
    return Optional.empty();
  }

  private static String pointer(JsonNode reference) {
    return reference.get("$ref").asText().substring(1);
  }

  /** The violations of a node against a component schema; empty if it matches. */
  public List<String> violations(String schemaName, JsonNode node) {
    return schema(schemaName).validate(node).stream().map(ValidationMessage::getMessage).toList();
  }

  /**
   * Backlog #13: whether the node breaks the schema only by enum values it does not know yet; a
   * tolerant reader ignores such a message instead of refusing it as broken.
   */
  public boolean validExceptUnknownEnumValues(String schemaName, JsonNode node) {
    JsonSchema schema = schema(schemaName);
    Set<ValidationMessage> violations = schema.validate(node);
    return hasUnknownKind(violations) || validWithKnownValues(schema, node, violations);
  }

  // an unknown kind (a discriminator value no branch of its oneOf has): its shape is unknown too
  private boolean hasUnknownKind(Set<ValidationMessage> violations) {
    Map<String, Set<String>> failedBranches = new HashMap<>();
    for (ValidationMessage violation : violations) {
      String path = violation.getEvaluationPath().toString();
      int branch = path.lastIndexOf(ONE_OF);
      if ("const".equals(violation.getType()) && branch >= 0) {
        String rest = path.substring(branch + ONE_OF.length());
        failedBranches
            .computeIfAbsent(path.substring(0, branch), oneOf -> new HashSet<>())
            .add(rest.substring(0, rest.indexOf('/')));
      }
    }
    return failedBranches.entrySet().stream()
        .anyMatch(failed -> failed.getValue().size() == branchesOf(failed.getKey()));
  }

  // unknown enum values: the node is valid once a known value stands in place of each
  private boolean validWithKnownValues(
      JsonSchema schema, JsonNode node, Set<ValidationMessage> violations) {
    JsonNode repaired = node.deepCopy();
    boolean unknownValues = false;
    for (ValidationMessage violation : violations) {
      if ("enum".equals(violation.getType())) {
        replace(
            repaired, violation.getInstanceLocation().toString(), violation.getSchemaNode().get(0));
        unknownValues = true;
      }
    }
    return unknownValues && schema.validate(repaired).isEmpty();
  }

  // the number of branches of the oneOf an evaluation path names, following its $refs
  private int branchesOf(String evaluationPath) {
    JsonNode at = spec;
    for (String segment : (evaluationPath + "/oneOf").substring(1).split("/")) {
      at = "$ref".equals(segment) ? spec.at(pointer(at)) : at.path(segment);
    }
    return at.size();
  }

  // puts a known value where the message has an unknown one
  private static void replace(JsonNode root, String location, JsonNode known) {
    JsonPointer at = JsonPointer.compile(location);
    JsonNode parent = root.at(at.head());
    if (parent instanceof ObjectNode object) {
      object.set(at.last().getMatchingProperty(), known);
    } else if (parent instanceof ArrayNode array) {
      array.set(at.last().getMatchingIndex(), known);
    }
  }

  private JsonSchema schema(String schemaName) {
    return schemas.computeIfAbsent(
        schemaName,
        name ->
            factory.getSchema(
                SchemaLocation.of("classpath:" + SPEC + "#/components/schemas/" + name), config));
  }

  private static JsonNode readSpec() {
    try (InputStream in = AsyncApiContract.class.getClassLoader().getResourceAsStream(SPEC)) {
      return new ObjectMapper(new YAMLFactory()).readTree(in);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
