package org.larder.cookingassistance.adapter.in.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.larder.cookingassistance.application.fakes.InMemoryHelpRequestRepository;
import org.larder.cookingassistance.domain.helprequest.AskedProvider;
import org.larder.cookingassistance.domain.helprequest.HelpProviderType;
import org.larder.cookingassistance.domain.helprequest.HelpRequest;
import org.larder.cookingassistance.domain.helprequest.HelpType;
import org.larder.cookingassistance.fixtures.HelpRequests;
import org.larder.cookingassistance.fixtures.TestSigningKeys;
import org.larder.cookingassistance.fixtures.TestTokens;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Operations of tag Help Requests (createHelpRequest, getHelpRequestById) through the real web
 * layer, real resource-server security and the step 8 use cases with contract-checked fakes (no
 * database).
 */
@WebMvcTest
@Import({RestTestConfiguration.class, SecurityConfiguration.class, TestSigningKeys.class})
class HelpRequestsControllerTest {

  static final String ID = HelpRequests.HELP_REQUEST_ID.value().toString();
  static final String LENA_AS_COOK =
      TestTokens.forCook(HelpRequests.LENA).roles("cook").scope("help:write").bearer();
  static final String LENA_AS_PREMIUM_COOK =
      TestTokens.forCook(HelpRequests.LENA)
          .roles("cook")
          .premium(true)
          .scope("help:write")
          .bearer();
  static final String LENAS_MEAL_PLAN_REQUEST =
      """
      {
        "title": "Menu for my mother-in-law",
        "type": "MENU_PROPOSAL",
        "description": "She is vegetarian and loves Italian food",
        "preferredProvider": ["CHEF"],
        "chef": "5d1c9e2a-7b3f-4c8d-9e0a-1b2c3d4e5f60",
        "occasion": {
          "name": "Mother-in-law visiting",
          "dateTime": "2026-12-05T19:00:00+01:00",
          "guests": 4,
          "dietaryNeeds": ["vegetarian"],
          "budget": 60
        }
      }
      """;
  static final String LENAS_REQUEST =
      """
      {
        "title": "Sauce splits",
        "type": "PREPARATION_STEP_EXPLANATION",
        "description": "My hollandaise splits at step 4",
        "recipe": "%s",
        "howToStep": "%s",
        "preferredProvider": ["COMMUNITY"]
      }
      """
          .formatted(HelpRequests.HOLLANDAISE.value(), HelpRequests.STEP_4.value());

  static final String LENAS_INGREDIENT_REQUEST =
      """
      {
        "title": "No creme fraiche",
        "type": "INGREDIENT_SUBSTITUTE",
        "description": "The shop has none",
        "recipe": "%s",
        "ingredient": "%s",
        "ingredientName": "creme fraiche",
        "substituteRequirements": "200 g, not available",
        "preferredProvider": ["COMMUNITY"]
      }
      """
          .formatted(HelpRequests.TOMATO_SOUP.value(), HelpRequests.CREME_FRAICHE.value());

  static final String LENAS_CATASTROPHE_REQUEST =
      """
      {
        "title": "My roast chicken is burnt",
        "type": "STEPS_TO_MITIGATE_CATASTROPHE",
        "description": "The skin is black on one side",
        "recipe": "%s",
        "pictures": [
          "https://img.larder.example/burnt-chicken-1.jpg",
          "https://img.larder.example/burnt-chicken-2.jpg"
        ],
        "preferredProvider": ["COMMUNITY", "GRANDMA_AVATAR"]
      }
      """
          .formatted(HelpRequests.ROAST_CHICKEN.value());

  @Autowired MockMvc mvc;
  @Autowired InMemoryHelpRequestRepository helpRequests;

  @BeforeEach
  void noHelpRequestIsStored() {
    helpRequests.clear();
  }

  @DisplayName(
      "Lena (cook, help:write) posts a PSE request to COMMUNITY -> 201 {helpRequestId: generated id, helpRequestLink: .../help-requests/<id>} matching HelpRequestLink; the stored request has Lena as requester and her title, recipe, step and provider -- B3-S01 US-CA-03 op createHelpRequest")
  @Test
  void lenaRequestsHelpWithAPreparationStep() throws Exception {
    MvcResult result =
        mvc.perform(
                post("/help-requests")
                    .header(AUTHORIZATION, LENA_AS_COOK)
                    .header("version", "1.0.2")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(LENAS_REQUEST))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.helpRequestId").value(ID))
            .andExpect(jsonPath("$.helpRequestLink").value("http://localhost/help-requests/" + ID))
            .andReturn();

    SpecSchemas.assertMatches(result.getResponse().getContentAsString(), "HelpRequestLink");
    HelpRequest stored = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    assertThat(stored.requester()).isEqualTo(HelpRequests.LENA);
    assertThat(stored.title()).isEqualTo("Sauce splits");
    assertThat(stored.recipe()).isEqualTo(HelpRequests.HOLLANDAISE);
    assertThat(stored.howToStep()).isEqualTo(HelpRequests.STEP_4);
    assertThat(stored.askedProviderTypes()).containsExactly(HelpProviderType.COMMUNITY);
  }

  @DisplayName(
      "Lena's request sent with Host evil.example:8443 -> helpRequestLink starts with the public base URL http://localhost -- B3-S01 US-CA-03 OWASP-API8 op createHelpRequest")
  @Test
  void linksIgnoreTheRequestHost() throws Exception {
    mvc.perform(
            post("/help-requests")
                .with(
                    request -> {
                      request.setServerName("evil.example");
                      request.setServerPort(8443);
                      return request;
                    })
                .header("Host", "evil.example:8443")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.helpRequestLink").value("http://localhost/help-requests/" + ID));
  }

  @DisplayName(
      "body over 1 MB (1 MB of padding plus the request) -> 413 PAYLOAD_TOO_LARGE Problem, nothing saved -- B3-S01 US-CA-03 OWASP-API4 ADR0019 op createHelpRequest")
  @Test
  void bodyOverOneMegabyteIsTooLarge() throws Exception {
    String padded =
        "{\"padding\": \""
            + "x".repeat(1024 * 1024)
            + "\","
            + LENAS_REQUEST.substring(LENAS_REQUEST.indexOf('{') + 1);

    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(padded))
        .andExpect(status().isPayloadTooLarge())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("PAYLOAD_TOO_LARGE"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "title missing -> 400 VALIDATION_FAILED, nothing saved -- B3-S01 US-CA-03 op createHelpRequest")
  @Test
  void missingTitleIsRejected() throws Exception {
    String withoutTitle = LENAS_REQUEST.replace("\"title\": \"Sauce splits\",", "");

    expectValidationFailed(withoutTitle);
  }

  private void expectValidationFailed(String body) throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "title missing -> the 400 VALIDATION_FAILED names the violation in detail -- B3-S01 US-CA-03 op createHelpRequest")
  @Test
  void validationFailureNamesTheViolation() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST.replace("\"title\": \"Sauce splits\",", "")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value(containsString("title")));
  }

  @DisplayName(
      "type \"COOKIE\" -> 400 VALIDATION_FAILED, nothing saved -- B3-S01 US-CA-03 op createHelpRequest")
  @Test
  void invalidTypeIsRejected() throws Exception {
    expectValidationFailed(LENAS_REQUEST.replace("\"PREPARATION_STEP_EXPLANATION\"", "\"COOKIE\""));
  }

  @DisplayName(
      "PSE without howToStep -> 400 VALIDATION_FAILED, nothing saved (if/then checked) -- B3-S01 US-CA-03 INV-02 op createHelpRequest")
  @Test
  void preparationStepWithoutHowToStepIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_REQUEST.replace("\"howToStep\": \"%s\",".formatted(HelpRequests.STEP_4.value()), ""));
  }

  @DisplayName(
      "recipe that is not a UUID (\"not-a-uuid\") -> 400 VALIDATION_FAILED, nothing saved -- B3-S01 US-CA-03 op createHelpRequest")
  @Test
  void recipeThatIsNoUuidIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_REQUEST.replace(HelpRequests.HOLLANDAISE.value().toString(), "not-a-uuid"));
  }

  @DisplayName(
      "PSE with preferredProvider [CHEF] -> 400 VALIDATION_FAILED, nothing saved (schema else branch) -- B3-S01 US-CA-03 INV-01 op createHelpRequest")
  @Test
  void chefForAPreparationStepIsRejected() throws Exception {
    expectValidationFailed(LENAS_REQUEST.replace("[\"COMMUNITY\"]", "[\"CHEF\"]"));
  }

  @DisplayName(
      "no version header -> 400 VALIDATION_FAILED, nothing saved -- B3-S01 US-CA-03 op createHelpRequest")
  @Test
  void missingVersionHeaderIsRejected() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "empty body -> 400 VALIDATION_FAILED, nothing saved -- B3-S01 US-CA-03 op createHelpRequest")
  @Test
  void emptyBodyIsRejected() throws Exception {
    expectValidationFailed("");
  }

  @DisplayName(
      "no token -> 401 UNAUTHENTICATED Problem -- B3-S01 US-CA-03 ADR0012 op createHelpRequest")
  @Test
  void noTokenIsUnauthenticated() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "token for audience recipe-catalog -> 401 UNAUTHENTICATED -- B3-S01 US-CA-03 ADR0012 op createHelpRequest")
  @Test
  void tokenForAnotherAudienceIsUnauthenticated() throws Exception {
    expectUnauthenticated(
        TestTokens.forCook(HelpRequests.LENA)
            .roles("cook")
            .scope("help:write")
            .audience("recipe-catalog")
            .bearer());
  }

  @DisplayName(
      "token from issuer https://other.example -> 401 UNAUTHENTICATED -- B3-S01 US-CA-03 ADR0012 op createHelpRequest")
  @Test
  void tokenFromAnotherIssuerIsUnauthenticated() throws Exception {
    expectUnauthenticated(
        TestTokens.forCook(HelpRequests.LENA)
            .roles("cook")
            .scope("help:write")
            .issuer("https://other.example")
            .bearer());
  }

  @DisplayName(
      "Lena's valid token presented as DPoP with a valid DPoP proof -> 401 UNAUTHENTICATED Problem, nothing saved -- B3-S01 US-CA-03 CVE-2026-41707 ADR0012 op createHelpRequest")
  @Test
  void dPoPSchemeIsUnauthenticated() throws Exception {
    TestTokens lena =
        TestTokens.forCook(HelpRequests.LENA)
            .roles("cook")
            .scope("help:write")
            .boundTo(TestTokens.proofKey());

    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, lena.dPoP())
                .header("DPoP", lena.dPoPProof("POST", "http://localhost/help-requests"))
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  private void expectUnauthenticated(String bearer) throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, bearer)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "expired token -> 401 UNAUTHENTICATED -- B3-S01 US-CA-03 ADR0012 op createHelpRequest")
  @Test
  void expiredTokenIsUnauthenticated() throws Exception {
    expectUnauthenticated(
        TestTokens.forCook(HelpRequests.LENA)
            .roles("cook")
            .scope("help:write")
            .expiresAt(Instant.now().minusSeconds(300))
            .bearer());
  }

  @DisplayName(
      "correctly signed token without exp -> 401 UNAUTHENTICATED, nothing saved -- B3-S01 US-CA-03 OWASP-API2 ADR0012 op createHelpRequest")
  @Test
  void tokenWithoutExpiryIsUnauthenticated() throws Exception {
    expectUnauthenticated(
        TestTokens.forCook(HelpRequests.LENA)
            .roles("cook")
            .scope("help:write")
            .withoutExpiry()
            .bearer());
  }

  @DisplayName(
      "token whose sub is not a UUID -> 401 UNAUTHENTICATED -- B3-S01 US-CA-03 ADR0012 op createHelpRequest")
  @Test
  void subjectThatIsNoUuidIsUnauthenticated() throws Exception {
    expectUnauthenticated(TestTokens.forSubject("lena").roles("cook").scope("help:write").bearer());
  }

  @DisplayName(
      "scope help:read only -> 403 INSUFFICIENT_SCOPE, nothing saved -- B3-S01 US-CA-03 ADR0013 op createHelpRequest")
  @Test
  void readScopeCannotRequestHelp() throws Exception {
    expectForbidden(
        TestTokens.forCook(HelpRequests.LENA).roles("cook").scope("help:read").bearer(),
        "INSUFFICIENT_SCOPE");
  }

  private void expectForbidden(String bearer, String code) throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, bearer)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST))
        .andExpect(status().isForbidden())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value(code));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "actor without role cook -> 403 NOT_AUTHORIZED, nothing saved -- B3-S01 US-CA-03 ADR0013 op createHelpRequest")
  @Test
  void actorWithoutCookRoleIsRefused() throws Exception {
    expectForbidden(
        TestTokens.forCook(HelpRequests.LENA).roles("community").scope("help:write").bearer(),
        "NOT_AUTHORIZED");
  }

  @DisplayName(
      "token without a roles claim -> 403 NOT_AUTHORIZED, nothing saved -- B3-S01 US-CA-03 ADR0012 ADR0013 op createHelpRequest")
  @Test
  void tokenWithoutRolesIsRefused() throws Exception {
    expectForbidden(
        TestTokens.forCook(HelpRequests.LENA).withoutRoles().scope("help:write").bearer(),
        "NOT_AUTHORIZED");
  }

  @DisplayName(
      "token with roles cook and admin -> 201; the unknown role grants nothing -- B3-S01 US-CA-03 ADR0013 op createHelpRequest")
  @Test
  void unknownRoleIsIgnored() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(
                    AUTHORIZATION,
                    TestTokens.forCook(HelpRequests.LENA)
                        .roles("cook", "admin")
                        .scope("help:write")
                        .bearer())
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST))
        .andExpect(status().isCreated());
  }

  @DisplayName(
      "use case throws RuntimeException(\"connection refused for user larder\") -> 500 INTERNAL_ERROR, body does not contain the message -- B3-S01 US-CA-03 op createHelpRequest")
  @Test
  void unexpectedErrorHidesItsMessage() throws Exception {
    helpRequests.interleave(
        () -> {
          throw new RuntimeException("connection refused for user larder");
        });

    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_REQUEST))
        .andExpect(status().isInternalServerError())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
        .andExpect(content().string(not(containsString("connection refused"))));
  }

  @DisplayName(
      "valid INGREDIENT_SUBSTITUTE request by Lena -> 201 with the link; a request with recipe, ingredient and requirements is saved (replaces the 501 placeholder) -- B2-S01 US-CA-02 INV-11 R2.E1 op createHelpRequest")
  @Test
  void validIngredientRequestIsCreated() throws Exception {
    MvcResult result =
        mvc.perform(
                post("/help-requests")
                    .header(AUTHORIZATION, LENA_AS_COOK)
                    .header("version", "1.0.2")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(LENAS_INGREDIENT_REQUEST))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.helpRequestId").value(ID))
            .andReturn();

    SpecSchemas.assertMatches(result.getResponse().getContentAsString(), "HelpRequestLink");
    HelpRequest stored = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    assertThat(stored.type()).isEqualTo(HelpType.INGREDIENT_SUBSTITUTE);
    assertThat(stored.recipe()).isEqualTo(HelpRequests.TOMATO_SOUP);
    assertThat(stored.ingredient()).isEqualTo(HelpRequests.CREME_FRAICHE);
    assertThat(stored.substituteRequirements()).isEqualTo("200 g, not available");
  }

  @DisplayName(
      "INGREDIENT_SUBSTITUTE without ingredient -> 400 VALIDATION_FAILED, nothing saved -- B2-S01 US-CA-02 INV-11 op createHelpRequest")
  @Test
  void ingredientRequestWithoutIngredientIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_INGREDIENT_REQUEST.replace(
            "\"ingredient\": \"" + HelpRequests.CREME_FRAICHE.value() + "\",", ""));
  }

  @DisplayName(
      "INGREDIENT_SUBSTITUTE without substituteRequirements -> 400 VALIDATION_FAILED, nothing saved -- B2-S01 US-CA-02 INV-11 S2 op createHelpRequest")
  @Test
  void ingredientRequestWithoutRequirementsIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_INGREDIENT_REQUEST.replace(
            "\"substituteRequirements\": \"200 g, not available\",", ""));
  }

  @DisplayName(
      "INGREDIENT_SUBSTITUTE with a howToStep -> 400 VALIDATION_FAILED, nothing saved -- B2-S01 US-CA-02 INV-11 op createHelpRequest")
  @Test
  void ingredientRequestWithAStepIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_INGREDIENT_REQUEST.replace(
            "\"substituteRequirements\"",
            "\"howToStep\": \"" + HelpRequests.STEP_4.value() + "\", \"substituteRequirements\""));
  }

  @DisplayName(
      "INGREDIENT_SUBSTITUTE with pictures -> 400 VALIDATION_FAILED, nothing saved -- B2-S01 US-CA-02 pictures no op createHelpRequest")
  @Test
  void ingredientRequestWithPicturesIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_INGREDIENT_REQUEST.replace(
            "\"substituteRequirements\"",
            "\"pictures\": [\"https://larder.org/media/images/photo-1\"], \"substituteRequirements\""));
  }

  @DisplayName(
      "INGREDIENT_SUBSTITUTE naming the Chef -> 400 VALIDATION_FAILED, nothing saved (schema else branch) -- B2-S01 US-CA-02 INV-10 R1.E4 op createHelpRequest")
  @Test
  void ingredientRequestToAChefIsRefused() throws Exception {
    expectValidationFailed(LENAS_INGREDIENT_REQUEST.replace("[\"COMMUNITY\"]", "[\"CHEF\"]"));
  }

  @DisplayName(
      "INGREDIENT_SUBSTITUTE by an actor without role cook -> 403 NOT_AUTHORIZED, nothing saved -- B2-S01 US-CA-02 ADR0013 op createHelpRequest")
  @Test
  void ingredientRequestWithoutCookRoleIsRefused() throws Exception {
    String chefOnly =
        TestTokens.forCook(HelpRequests.LENA).roles("chef").scope("help:write").bearer();

    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, chefOnly)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_INGREDIENT_REQUEST))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("NOT_AUTHORIZED"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "a valid ingredient request with ingredientName \"creme fraiche\" -> 201; the request is saved with the name \"creme fraiche\" -- B2-S01 US-CA-02 INV-11 op createHelpRequest")
  @Test
  void theIngredientNameReachesTheRequest() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_INGREDIENT_REQUEST))
        .andExpect(status().isCreated());

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID))
        .hasValueSatisfying(
            stored -> assertThat(stored.ingredientName()).isEqualTo("creme fraiche"));
  }

  @DisplayName(
      "INGREDIENT_SUBSTITUTE without ingredientName -> 400 VALIDATION_FAILED, nothing saved -- B2-S01 US-CA-02 INV-11 op createHelpRequest")
  @Test
  void ingredientRequestWithoutANameIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_INGREDIENT_REQUEST.replace("\"ingredientName\": \"creme fraiche\",", ""));
  }

  @DisplayName(
      "an empty ingredientName (minLength) -> 400 VALIDATION_FAILED, nothing saved -- B2-S01 US-CA-02 INV-11 op createHelpRequest")
  @Test
  void anEmptyIngredientNameIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_INGREDIENT_REQUEST.replace(
            "\"ingredientName\": \"creme fraiche\"", "\"ingredientName\": \"\""));
  }

  @DisplayName(
      "an ingredientName of only spaces or zero-width spaces -> 400 VALIDATION_FAILED from the spec's non-blank pattern, naming /ingredientName, nothing saved -- B2-S01 US-CA-02 INV-11 (backlog #9, step 4 r39) op createHelpRequest")
  @ParameterizedTest
  @ValueSource(strings = {"   ", "\\u200B\\u200B"})
  void aBlankIngredientNameBreaksTheContract(String jsonEscapedBlank) throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    LENAS_INGREDIENT_REQUEST.replace(
                        "\"ingredientName\": \"creme fraiche\"",
                        "\"ingredientName\": \"" + jsonEscapedBlank + "\"")))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
        .andExpect(jsonPath("$.detail").value(containsString("/ingredientName")));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "PREPARATION_STEP_EXPLANATION with ingredientName -> 400 VALIDATION_FAILED, nothing saved -- B3-S01 US-CA-03 INV-02 op createHelpRequest")
  @Test
  void aPreparationStepWithAnIngredientNameIsRejected() throws Exception {
    expectValidationFailed(
        LENAS_REQUEST.replace(
            "\"preferredProvider\"", "\"ingredientName\": \"egg yolk\", \"preferredProvider\""));
  }

  @DisplayName(
      "valid STEPS_TO_MITIGATE_CATASTROPHE request by Lena (recipe Roast chicken, pictures [burnt-chicken-1, burnt-chicken-2], preferredProvider [COMMUNITY, GRANDMA_AVATAR]) -> 201 with the link; a catastrophe request with the recipe, the pictures in order and both providers is saved (replaces the 501 placeholder) -- B4-S01 US-CA-04 R1.E2 INV-19 INV-20 op createHelpRequest")
  @Test
  void catastropheRequestIsCreated() throws Exception {
    MvcResult result =
        mvc.perform(
                post("/help-requests")
                    .header(AUTHORIZATION, LENA_AS_COOK)
                    .header("version", "1.0.2")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(LENAS_CATASTROPHE_REQUEST))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.helpRequestId").value(ID))
            .andReturn();

    SpecSchemas.assertMatches(result.getResponse().getContentAsString(), "HelpRequestLink");
    HelpRequest stored = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    assertThat(stored.type()).isEqualTo(HelpType.STEPS_TO_MITIGATE_CATASTROPHE);
    assertThat(stored.recipe()).isEqualTo(HelpRequests.ROAST_CHICKEN);
    assertThat(stored.pictures()).isEqualTo(HelpRequests.BURNT_CHICKEN_PHOTOS);
    assertThat(stored.askedProviders())
        .extracting(AskedProvider::providerType)
        .containsExactlyInAnyOrder(HelpProviderType.COMMUNITY, HelpProviderType.GRANDMA_AVATAR);
  }

  @DisplayName(
      "STEPS_TO_MITIGATE_CATASTROPHE without recipe and without pictures -> 201; the request is saved with no recipe and no pictures -- B4-S01 US-CA-04 R2.E3 INV-19 op createHelpRequest")
  @Test
  void catastropheWithoutRecipeOrPicturesIsCreated() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "title": "My souffle collapsed",
                      "type": "STEPS_TO_MITIGATE_CATASTROPHE",
                      "description": "It fell flat when I opened the oven",
                      "preferredProvider": ["GRANDMA_AVATAR"]
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.helpRequestId").value(ID));

    HelpRequest stored = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    assertThat(stored.type()).isEqualTo(HelpType.STEPS_TO_MITIGATE_CATASTROPHE);
    assertThat(stored.recipe()).isNull();
    assertThat(stored.pictures()).isEmpty();
  }

  @DisplayName(
      "STEPS_TO_MITIGATE_CATASTROPHE with an ingredient -> 400 VALIDATION_FAILED, nothing saved (if/then checked) -- B4-S01 US-CA-04 INV-19 op createHelpRequest")
  @Test
  void catastropheWithAnIngredientIsRefused() throws Exception {
    expectValidationFailed(
        LENAS_CATASTROPHE_REQUEST.replace(
            "\"preferredProvider\"",
            "\"ingredient\": \"%s\", \"preferredProvider\""
                .formatted(HelpRequests.CREME_FRAICHE.value())));
  }

  @DisplayName(
      "STEPS_TO_MITIGATE_CATASTROPHE with 11 pictures -> 400 VALIDATION_FAILED, nothing saved (maxItems 10) -- B4-S01 US-CA-04 INV-20 INV-38 op createHelpRequest")
  @Test
  void catastropheWithElevenPicturesIsRefused() throws Exception {
    String elevenPictures =
        IntStream.rangeClosed(1, 11)
            .mapToObj(i -> "\"https://img.larder.example/burnt-chicken-" + i + ".jpg\"")
            .collect(Collectors.joining(", ", "\"pictures\": [", "],"));

    expectValidationFailed(
        LENAS_CATASTROPHE_REQUEST.replaceFirst("(?s)\"pictures\": \\[.*?\\],", elevenPictures));
  }

  @DisplayName(
      "STEPS_TO_MITIGATE_CATASTROPHE with a picture http://img.larder.example/burnt.jpg -> 400 VALIDATION_FAILED, nothing saved (pattern ^https://) -- B4-S01 US-CA-04 INV-38 SEC-07 op createHelpRequest")
  @Test
  void catastropheWithAnHttpPictureIsRefused() throws Exception {
    expectValidationFailed(
        LENAS_CATASTROPHE_REQUEST.replaceFirst(
            "(?s)\"pictures\": \\[.*?\\],",
            "\"pictures\": [\"http://img.larder.example/burnt.jpg\"],"));
  }

  @DisplayName(
      "STEPS_TO_MITIGATE_CATASTROPHE with a picture link of 2049 characters -> 400 VALIDATION_FAILED, nothing saved (maxLength 2048) -- B4-S01 US-CA-04 INV-38 OWASP-API4 op createHelpRequest")
  @Test
  void catastropheWithAnOverlongPictureLinkIsRefused() throws Exception {
    String prefix = "https://img.larder.example/";

    expectValidationFailed(
        LENAS_CATASTROPHE_REQUEST.replaceFirst(
            "(?s)\"pictures\": \\[.*?\\],",
            "\"pictures\": [\"" + prefix + "a".repeat(2049 - prefix.length()) + "\"],"));
  }

  @DisplayName(
      "STEPS_TO_MITIGATE_CATASTROPHE naming the Chef -> 400 VALIDATION_FAILED, nothing saved (schema else branch) -- B4-S01 US-CA-04 INV-18 R1.E4 op createHelpRequest")
  @Test
  void catastropheNamingTheChefIsRefused() throws Exception {
    expectValidationFailed(
        LENAS_CATASTROPHE_REQUEST.replace("[\"COMMUNITY\", \"GRANDMA_AVATAR\"]", "[\"CHEF\"]"));
  }

  @DisplayName(
      "STEPS_TO_MITIGATE_CATASTROPHE by an actor without role cook -> 403 NOT_AUTHORIZED, nothing saved -- B4-S01 US-CA-04 ADR0013 op createHelpRequest")
  @Test
  void catastropheByAnActorWithoutCookRoleIsRefused() throws Exception {
    String chefOnly =
        TestTokens.forCook(HelpRequests.LENA).roles("chef").scope("help:write").bearer();

    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, chefOnly)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_CATASTROPHE_REQUEST))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("NOT_AUTHORIZED"));
    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  // increment 4: B1-S01 Request help meal plan (US-CA-01a/b)

  @DisplayName(
      "valid MENU_PROPOSAL request by premium Lena (Chef Marco, Occasion 'Mother-in-law visiting' 2026-12-05T19:00+01:00, 4 guests, [vegetarian], budget 60) -> 201 with the link; the saved request is MENU_PROPOSAL with Chef Marco and the Occasion, offset +01:00 kept -- B1-S01 US-CA-01a R1.E1 op createHelpRequest")
  @Test
  void mealPlanRequestIsCreated() throws Exception {
    MvcResult result =
        mvc.perform(
                post("/help-requests")
                    .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
                    .header("version", "1.0.2")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(LENAS_MEAL_PLAN_REQUEST))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.helpRequestId").value(ID))
            .andReturn();

    SpecSchemas.assertMatches(result.getResponse().getContentAsString(), "HelpRequestLink");
    HelpRequest stored = helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow();
    assertThat(stored.type()).isEqualTo(HelpType.MENU_PROPOSAL);
    assertThat(stored.chef()).isEqualTo(HelpRequests.MARCO);
    assertThat(stored.occasion()).isEqualTo(HelpRequests.MOTHER_IN_LAW_VISITING);
  }

  @DisplayName(
      "MENU_PROPOSAL with reviewOf Grandma's Menu link -> 201; the saved request keeps the link -- B1-S01 US-CA-01b INV-33 R6.E1 op createHelpRequest")
  @Test
  void mealPlanRequestKeepsTheReviewOfLink() throws Exception {
    String grandmasMenu =
        "https://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df";

    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    LENAS_MEAL_PLAN_REQUEST.replace(
                        "\"preferredProvider\"",
                        "\"reviewOf\": \"" + grandmasMenu + "\",\n  \"preferredProvider\"")))
        .andExpect(status().isCreated());

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID).orElseThrow().reviewOf())
        .contains(URI.create(grandmasMenu));
  }

  @DisplayName(
      "MENU_PROPOSAL by Lena without the premium claim -> 422 NOT_PREMIUM with rule INV-28, nothing saved -- B1-S01 US-CA-01a INV-28 ADR0012 op createHelpRequest")
  @Test
  void mealPlanRequestWithoutPremiumIs422() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_MEAL_PLAN_REQUEST))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("NOT_PREMIUM"))
        .andExpect(jsonPath("$.rule").value("INV-28"));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "MENU_PROPOSAL for an Occasion in 23 h -> 422 OCCASION_TOO_CLOSE with rule INV-31, nothing saved -- B1-S01 US-CA-01a INV-31 op createHelpRequest")
  @Test
  void mealPlanRequestTooCloseIs422() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    LENAS_MEAL_PLAN_REQUEST.replace(
                        "2026-12-05T19:00:00+01:00", "2026-11-07T17:00:00+01:00")))
        .andExpect(status().isUnprocessableEntity())
        .andExpect(jsonPath("$.code").value("OCCASION_TOO_CLOSE"))
        .andExpect(jsonPath("$.rule").value("INV-31"));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "MENU_PROPOSAL with budget 1e400 or 100000.01 -> 400 VALIDATION_FAILED from the spec's maximum; 60.125 (finer than a cent) -> 422 VALIDATION_FAILED with rule INV-27; nothing saved -- B1-S01 US-CA-01a INV-27 (step 3 r36) op createHelpRequest OWASP-API4 SEC-25")
  @Test
  void mealPlanRequestWithABudgetOutOfBoundsIsRefused() throws Exception {
    for (String budget : List.of("1e400", "100000.01")) {
      mvc.perform(postLenasMealPlanWithBudget(budget))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }
    mvc.perform(postLenasMealPlanWithBudget("60.125"))
        .andExpect(status().isUnprocessableEntity())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
        .andExpect(jsonPath("$.rule").value("INV-27"));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  private static MockHttpServletRequestBuilder postLenasMealPlanWithBudget(String budget) {
    return post("/help-requests")
        .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
        .header("version", "1.0.2")
        .contentType(MediaType.APPLICATION_JSON)
        .content(LENAS_MEAL_PLAN_REQUEST.replace("\"budget\": 60", "\"budget\": " + budget));
  }

  @DisplayName(
      "MENU_PROPOSAL without occasion -> 400 VALIDATION_FAILED, nothing saved (spec if/then) -- B1-S01 US-CA-01a INV-27 op createHelpRequest")
  @Test
  void mealPlanRequestWithoutOccasionIs400() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "title": "Menu for my mother-in-law",
                      "type": "MENU_PROPOSAL",
                      "description": "She is vegetarian and loves Italian food",
                      "preferredProvider": ["CHEF"],
                      "chef": "5d1c9e2a-7b3f-4c8d-9e0a-1b2c3d4e5f60"
                    }
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "MENU_PROPOSAL without chef -> 400 VALIDATION_FAILED, nothing saved (spec if/then) -- B1-S01 US-CA-01a INV-29 op createHelpRequest")
  @Test
  void mealPlanRequestWithoutChefIs400() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    LENAS_MEAL_PLAN_REQUEST.replace(
                        "\"chef\": \"5d1c9e2a-7b3f-4c8d-9e0a-1b2c3d4e5f60\",", "")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "MENU_PROPOSAL with title '   ' -> 400 VALIDATION_FAILED, nothing saved (spec pattern, INV-40) -- B1-S01 US-CA-01a INV-40 op createHelpRequest")
  @Test
  void mealPlanRequestWithABlankTitleIs400() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    LENAS_MEAL_PLAN_REQUEST.replace(
                        "\"title\": \"Menu for my mother-in-law\"", "\"title\": \"   \"")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "MENU_PROPOSAL with a title of only NBSP, zero-width space + BOM, em space or ideographic space -> 400 VALIDATION_FAILED naming /title, nothing saved (spec pattern, INV-40) -- B1-S01 US-CA-01a INV-40 (step 3 r39) op createHelpRequest")
  @ParameterizedTest
  @ValueSource(strings = {"\\u00A0\\u00A0", "\\u200B\\uFEFF", "\\u2003", "\\u3000"})
  void mealPlanRequestWithATitleOfUnicodeBlanksIs400(String jsonEscapedBlank) throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    LENAS_MEAL_PLAN_REQUEST.replace(
                        "\"title\": \"Menu for my mother-in-law\"",
                        "\"title\": \"" + jsonEscapedBlank + "\"")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
        .andExpect(jsonPath("$.detail").value(containsString("/title")));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "MENU_PROPOSAL by an actor without role cook (premium chef) -> 403 NOT_AUTHORIZED, nothing saved -- B1-S01 US-CA-01a ADR0013 op createHelpRequest")
  @Test
  void mealPlanRequestByANonCookIs403() throws Exception {
    String premiumChef =
        TestTokens.forCook(HelpRequests.LENA)
            .roles("chef")
            .premium(true)
            .scope("help:write")
            .bearer();

    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, premiumChef)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LENAS_MEAL_PLAN_REQUEST))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("NOT_AUTHORIZED"));

    assertThat(helpRequests.findById(HelpRequests.HELP_REQUEST_ID)).isEmpty();
  }

  @DisplayName(
      "MENU_PROPOSAL whose Occasion gives no dietaryNeeds -> 201; the saved Occasion has no dietary needs (absent in the request, no items) -- B1-S01 US-CA-01a INV-27 op createHelpRequest (added after refactoring, user 2026-12-08)")
  @Test
  void mealPlanRequestWithoutDietaryNeedsIsCreated() throws Exception {
    mvc.perform(
            post("/help-requests")
                .header(AUTHORIZATION, LENA_AS_PREMIUM_COOK)
                .header("version", "1.0.2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    LENAS_MEAL_PLAN_REQUEST.replace("\"dietaryNeeds\": [\"vegetarian\"],", "")))
        .andExpect(status().isCreated());

    assertThat(
            helpRequests
                .findById(HelpRequests.HELP_REQUEST_ID)
                .orElseThrow()
                .occasion()
                .dietaryNeeds())
        .isEmpty();
  }
}
