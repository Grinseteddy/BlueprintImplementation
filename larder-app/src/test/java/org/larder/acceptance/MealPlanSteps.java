package org.larder.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.larder.cookingassistance.domain.helprequest.CookId;
import org.larder.cookingassistance.fixtures.HelpRequests;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;

/** Steps of US-CA-01a, US-CA-01b and US-CA-01c in the domain language, through the driver. */
public class MealPlanSteps {

  private final AmqpAdmin admin;
  private final RabbitTemplate rabbit;
  private final Environment environment;
  private final AcceptanceClock clock;
  private AcceptanceDriver driver;
  private String createdQueue;
  private String providedQueue;
  private String cancelledQueue;
  private String timedOutQueue;

  /** The chefs of the examples, by name. */
  static final Map<String, CookId> CHEFS =
      Map.of(
          "Marco",
          HelpRequests.MARCO,
          "Ana",
          new CookId(UUID.fromString("39a7aed5-2e50-48c8-8aa6-f3afa9f03f75")));

  /** Lena's meal-plan request to each chef, by the chef's name. */
  private final Map<String, String> requestTo = new HashMap<>();

  /** The Help each chef gave, by the chef's name. */
  private final Map<String, String> helpBy = new HashMap<>();

  /** Lena's meal-plan requests in the order she made them; the last one is "her request". */
  private final List<String> lenasRequests = new ArrayList<>();

  private ResponseEntity<String> lastResponse;

  public MealPlanSteps(
      AmqpAdmin admin, RabbitTemplate rabbit, Environment environment, AcceptanceClock clock) {
    this.admin = admin;
    this.rabbit = rabbit;
    this.environment = environment;
    this.clock = clock;
  }

  /**
   * After the common reset: the story starts on Thursday 3 December at 18:00; boundary examples
   * (R1.E1, R9.E1) stand the clock still at their own time.
   */
  @Before(value = "@US-CA-01a or @US-CA-01b or @US-CA-01c", order = 20_000)
  public void thursdayEvening() {
    clock.moveTo(on("Thursday", "18:00"));
    driver =
        new AcceptanceDriver(
            admin, rabbit, Integer.parseInt(environment.getRequiredProperty("local.server.port")));
    createdQueue = driver.listenTo(AcceptanceDriver.CREATED);
    providedQueue = driver.listenTo(AcceptanceDriver.PROVIDED);
    cancelledQueue = driver.listenTo(AcceptanceDriver.CANCELLED);
    timedOutQueue = driver.listenTo(AcceptanceDriver.TIMED_OUT);
  }

  /** The story's days: Monday 30 November to Sunday 6 December 2026, in Berlin. */
  static Instant on(String day, String time) {
    return LocalDate.of(2026, 11, 30)
        .plusDays(DayOfWeek.valueOf(day.toUpperCase(Locale.ROOT)).ordinal())
        .atTime(LocalTime.parse(time))
        .atZone(ZoneId.of("Europe/Berlin"))
        .toInstant();
  }

  /** A request to chef Marco for a Menu for the given Occasion (JSON fragment). */
  private static String menuRequest(String occasion) {
    return menuRequest("Marco", occasion);
  }

  /** A request to the named chef for a Menu for the given Occasion (JSON fragment). */
  private static String menuRequest(String chef, String occasion) {
    return """
        {"title":"Menu for my mother-in-law","type":"MENU_PROPOSAL",
         "description":"She is vegetarian and loves Italian food","preferredProvider":["CHEF"],
         "chef":"%s","occasion":%s}"""
        .formatted(CHEFS.get(chef).value(), occasion);
  }

  /** Premium Lena asks the named chef for a Menu for Saturday dinner. */
  private void premiumLenaAsks(String chef) {
    premiumLenaAsks(chef, SATURDAY_DINNER);
  }

  /** Premium Lena asks the named chef for a Menu for the given Occasion (JSON fragment); sent. */
  private void premiumLenaAsks(String chef, String occasion) {
    lastResponse =
        driver.postAsPremium(
            "/help-requests", HelpRequests.LENA, "cook", menuRequest(chef, occasion));
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(201);
    String id = driver.json(lastResponse).get("helpRequestId").asText();
    lenasRequests.add(id);
    requestTo.put(chef, id);
  }

  /** Starter, main and dessert, each with its recipe (R2.E1). */
  static final List<String> STARTER_MAIN_DESSERT =
      List.of(
          course(1, "Pumpkin soup", "0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a31"),
          course(2, "Mushroom risotto", "0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a32"),
          course(3, "Tiramisu", "0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a33"));

  private static String course(int step, String dish, String recipe) {
    return "{\"step\":%d,\"meal\":{\"dish\":\"%s\",\"recipe\":\"%s\"}}"
        .formatted(step, dish, recipe);
  }

  /** The named chef proposes a Menu of the given courses for Lena's request to them. */
  private ResponseEntity<String> chefProposes(String chef, List<String> courses) {
    return chefProposes(chef, courses, 4);
  }

  /** The named chef proposes a Menu of the given courses, serving the given number. */
  private ResponseEntity<String> chefProposes(String chef, List<String> courses, int servings) {
    return driver.post(
        "/help-requests/" + requestTo.get(chef) + "/helps",
        CHEFS.get(chef),
        "chef",
        """
        {"answerTitle":"An Italian evening","helpProviderType":"CHEF",
         "answer":{"answerType":"MENU_PROPOSAL","note":"Prepare the soup the day before",
         "servings":%d,"meal":"DINNER","course":[%s]}}"""
            .formatted(servings, String.join(",", courses)));
  }

  /** The named chef answers Lena's request to them with starter, main and dessert. */
  private void chefAnswers(String chef) {
    chefProposesAndIsHeard(chef, STARTER_MAIN_DESSERT);
  }

  private void chefProposesAndIsHeard(String chef, List<String> courses) {
    ResponseEntity<String> answer = chefProposes(chef, courses);
    assertThat(answer.getStatusCode().value()).as(answer.getBody()).isEqualTo(201);
    helpBy.put(chef, driver.nextMessage(providedQueue, "HelpProvided").get("helpId").asText());
  }

  /** The helps of Lena's request to the named chef, read by Lena. */
  private JsonNode helpsOfLenasRequestTo(String chef) {
    ResponseEntity<String> read =
        driver.get("/help-requests/" + requestTo.get(chef) + "/helps", HelpRequests.LENA, "cook");
    assertThat(read.getStatusCode().value()).as(read.getBody()).isEqualTo(200);
    return driver.json(read).get("items");
  }

  /** Lena reads her request to the named chef (SEC-18: she is its requester). */
  private JsonNode lenasRequestTo(String chef) {
    ResponseEntity<String> read =
        driver.get("/help-requests/" + requestTo.get(chef), HelpRequests.LENA, "cook");
    assertThat(read.getStatusCode().value()).as(read.getBody()).isEqualTo(200);
    return driver.json(read);
  }

  /** The status of Lena's request to the named chef, as she reads it. */
  private String statusOfLenasRequestTo(String chef) {
    return lenasRequestTo(chef).get("status").asText();
  }

  /** Lena posts below her request to the named chef (a decision on it); the service agrees. */
  private void lenaPostsOnHerRequestTo(String chef, String below, String body) {
    lastResponse =
        driver.post(
            "/help-requests/" + requestTo.get(chef) + below, HelpRequests.LENA, "cook", body);
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(200);
  }

  /** Lena cancels her request to the named chef. */
  private void lenaCancelsHerRequestTo(String chef) {
    lenaPostsOnHerRequestTo(chef, "/cancellation", "{}");
  }

  /** Marco's deadline, the one asked provider's: exactly the given story day and time. */
  private static void assertMarcosDeadline(JsonNode askedProviders, String day, String time) {
    assertThat(askedProviders.get(0).get("deadline").asText())
        .as("Marco's deadline")
        .isEqualTo(on(day, time).toString());
  }

  /** The Occasion of the examples that name none: Saturday 19:00, 4 guests. */
  static final String SATURDAY_DINNER =
      """
      {"name":"Saturday dinner","dateTime":"2026-12-05T19:00:00+01:00","guests":4}""";

  /** Tom, a Cook on the free plan. */
  static final CookId TOM = new CookId(UUID.fromString("0e1b9f4a-7c2d-4e8b-9a61-3f5d2c7b8e10"));

  // R1

  @When(
      "on Thursday at 19:00 premium Lena asks chef Marco for a Menu for \"Mother-in-law visiting\" on Saturday at 19:00, 4 guests, vegetarian, 60 €")
  public void lenaAsksMarcoForMotherInLawVisiting() {
    // exactly 48 h before the Occasion (INV-31 R9.E1): the boundary the example sits on
    clock.standStillAt(on("Thursday", "19:00"));
    premiumLenaAsks(
        "Marco",
        """
        {"name":"Mother-in-law visiting","dateTime":"2026-12-05T19:00:00+01:00","guests":4,
         "dietaryNeeds":["vegetarian"],"budget":60}""");
  }

  @Then("Marco receives the meal-plan request with the Occasion and no courses")
  public void marcoReceivesTheOccasion() {
    JsonNode created = driver.nextMessage(createdQueue, "HelpRequestCreated");
    assertThat(created.get("type").asText()).isEqualTo("MENU_PROPOSAL");
    assertThat(created.get("chef").asText()).isEqualTo(HelpRequests.MARCO.value().toString());
    JsonNode asked = created.get("askedProviders");
    assertThat(asked.findValuesAsText("providerType")).containsExactly("CHEF");
    assertThat(asked.get(0).get("provider").asText())
        .isEqualTo(HelpRequests.MARCO.value().toString());
    JsonNode occasion = created.get("occasion");
    assertThat(occasion.get("name").asText()).isEqualTo("Mother-in-law visiting");
    assertThat(occasion.get("dateTime").asText()).isEqualTo("2026-12-05T19:00:00+01:00");
    assertThat(occasion.get("guests").asInt()).isEqualTo(4);
    assertThat(occasion.get("dietaryNeeds").size()).isEqualTo(1);
    assertThat(occasion.get("dietaryNeeds").get(0).asText()).isEqualTo("vegetarian");
    assertThat(occasion.get("budget").decimalValue()).isEqualByComparingTo("60");
    // no courses: the request proposes nothing, the Chef does (INV-32)
    assertThat(created.findValues("course")).isEmpty();
  }

  @When(
      "premium Lena asks chef Marco for a Menu for Saturday dinner and for a Menu for Sunday lunch")
  public void lenaAsksForSaturdayDinnerAndSundayLunch() {
    premiumLenaAsks("Marco", SATURDAY_DINNER);
    premiumLenaAsks(
        "Marco",
        """
        {"name":"Sunday lunch","dateTime":"2026-12-06T12:30:00+01:00","guests":4}""");
  }

  @Then("there are two separate meal-plan requests, each with its own Occasion")
  public void twoSeparateRequests() {
    JsonNode first = driver.nextMessage(createdQueue, "HelpRequestCreated");
    JsonNode second = driver.nextMessage(createdQueue, "HelpRequestCreated");
    assertThat(List.of(first.get("helpRequestId").asText(), second.get("helpRequestId").asText()))
        .containsExactlyElementsOf(lenasRequests)
        .doesNotHaveDuplicates();
    assertThat(first.get("occasion").get("name").asText()).isEqualTo("Saturday dinner");
    assertThat(second.get("occasion").get("name").asText()).isEqualTo("Sunday lunch");
  }

  // R3

  @When("Tom, on the free plan, asks chef Marco for a Menu")
  public void tomAsksMarco() {
    lastResponse = driver.post("/help-requests", TOM, "cook", menuRequest(SATURDAY_DINNER));
  }

  @When("Lena, whose premium ended yesterday, asks chef Marco for a Menu")
  public void lenaWithoutPremiumAsksMarco() {
    lastResponse =
        driver.post("/help-requests", HelpRequests.LENA, "cook", menuRequest(SATURDAY_DINNER));
  }

  @Then("the meal-plan request is refused as not premium")
  public void refusedAsNotPremium() {
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(422);
    assertThat(driver.json(lastResponse).get("code").asText()).isEqualTo("NOT_PREMIUM");
  }

  // R1.E3-R1.E5 (step 3 r38)

  @When("premium Lena asks chef Marco for a Menu for an Occasion whose {word} is {string}")
  public void lenaAsksWithABlankOccasionText(String field, String text) {
    String name = "name".equals(field) ? text : "Saturday dinner";
    String other =
        switch (field) {
          case "name" -> "";
          case "dietaryNeeds" -> ",\"dietaryNeeds\":[\"%s\"]".formatted(text);
          default -> ",\"%s\":\"%s\"".formatted(field, text);
        };
    lenaAsksMarcoFor(
        """
        {"name":"%s","dateTime":"2026-12-05T19:00:00+01:00","guests":4%s}"""
            .formatted(name, other));
  }

  @When("premium Lena asks chef Marco for a Menu for an Occasion with {int} guests")
  public void lenaAsksForGuests(int guests) {
    lenaAsksMarcoFor(
        """
        {"name":"Saturday dinner","dateTime":"2026-12-05T19:00:00+01:00","guests":%d}"""
            .formatted(guests));
  }

  private void lenaAsksMarcoFor(String occasion) {
    lastResponse =
        driver.postAsPremium("/help-requests", HelpRequests.LENA, "cook", menuRequest(occasion));
  }

  @Then("the meal-plan request is refused for its occasion's {word}")
  public void refusedForTheOccasions(String field) {
    // INV-40, INV-27: refused by the contract before the domain, naming the property
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(400);
    assertThat(lastResponse.getBody())
        .contains("\"code\":\"VALIDATION_FAILED\"", "/occasion/" + field);
  }

  @Then("no meal-plan request is sent")
  public void noMealPlanRequestIsSent() {
    driver.noMessage(createdQueue);
  }

  // R4

  @When("premium Lena asks chef Marco for a Menu")
  public void lenaAsksMarco() {
    premiumLenaAsks("Marco");
  }

  @Then("only Marco receives the meal-plan request")
  public void onlyMarcoReceivesIt() {
    JsonNode asked = driver.nextMessage(createdQueue, "HelpRequestCreated").get("askedProviders");
    assertThat(asked).hasSize(1);
    assertThat(asked.get(0).get("providerType").asText()).isEqualTo("CHEF");
    assertThat(asked.get(0).get("provider").asText())
        .isEqualTo(HelpRequests.MARCO.value().toString());
  }

  @Given("premium Lena has asked chef Marco and chef Ana for Menus")
  public void lenaHasAskedMarcoAndAna() {
    premiumLenaAsks("Marco");
    premiumLenaAsks("Ana");
  }

  @Given("premium Lena has asked chef Ana for a Menu")
  public void lenaHasAskedAna() {
    premiumLenaAsks("Ana");
  }

  @Given("Marco has answered with a Menu")
  public void marcoHasAnswered() {
    chefAnswers("Marco");
  }

  @When("Lena accepts Marco's Menu")
  public void lenaAcceptsMarcosMenu() {
    lenaPostsOnHerRequestTo("Marco", "/helps/" + helpBy.get("Marco") + "/acceptance", null);
  }

  @Then("Marco's request is closed")
  public void marcosRequestIsClosed() {
    assertThat(statusOfLenasRequestTo("Marco")).isEqualTo("CLOSED");
  }

  @Then("Ana's request stays open")
  public void anasRequestStaysOpen() {
    assertThat(statusOfLenasRequestTo("Ana")).isEqualTo("OPEN");
  }

  @When("Lena cancels her request to Ana")
  public void lenaCancelsAnasRequest() {
    lenaCancelsHerRequestTo("Ana");
  }

  @Then("Ana's request is cancelled and Ana is told")
  public void anasRequestIsCancelledAndAnaIsTold() {
    assertThat(statusOfLenasRequestTo("Ana")).isEqualTo("CANCELLED");
    JsonNode cancelled = driver.nextMessage(cancelledQueue, "HelpRequestCancelled");
    assertThat(cancelled.get("helpRequest").asText()).isEqualTo(requestTo.get("Ana"));
    assertThat(cancelled.get("reason").asText()).isEqualTo("COOK");
    assertThat(cancelled.get("askedProviders").get(0).get("provider").asText())
        .isEqualTo(CHEFS.get("Ana").value().toString());
  }

  // R9

  @When("on Thursday at {int}:00 premium Lena asks chef Marco for a Menu for Saturday at 19:00")
  public void lenaAsksOnThursdayFor(int hour) {
    // R9.E1 sits exactly on the 48 h boundary (INV-31)
    clock.standStillAt(on("Thursday", "%02d:00".formatted(hour)));
    lastResponse =
        driver.postAsPremium(
            "/help-requests", HelpRequests.LENA, "cook", menuRequest(SATURDAY_DINNER));
  }

  @Then("the meal-plan request is sent with Marco's deadline Friday 19:00")
  public void sentWithDeadlineFriday1900() {
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(201);
    assertMarcosDeadline(
        driver.nextMessage(createdQueue, "HelpRequestCreated").get("askedProviders"),
        "Friday",
        "19:00");
  }

  @Then("the meal-plan request is refused as too close to the Occasion")
  public void refusedAsTooClose() {
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(422);
    assertThat(driver.json(lastResponse).get("code").asText()).isEqualTo("OCCASION_TOO_CLOSE");
  }

  // US-CA-01b R2

  @Given("premium Lena has asked chef Marco for a Menu")
  public void lenaHasAskedMarco() {
    premiumLenaAsks("Marco");
  }

  @When("Marco proposes starter, main and dessert, each with a recipe")
  public void marcoProposesThreeCourses() {
    chefProposesAndIsHeard("Marco", STARTER_MAIN_DESSERT);
  }

  @Then("Lena's request holds a Menu of 3 courses with 3 recipes")
  public void aMenuOfThreeCourses() {
    JsonNode courses = helpsOfLenasRequestTo("Marco").get(0).get("answer").get("course");
    assertThat(courses).hasSize(3);
    assertThat(courses.findValuesAsText("recipe")).hasSize(3).doesNotHaveDuplicates();
  }

  @When("Marco proposes main and dessert only")
  public void marcoProposesMainAndDessert() {
    chefProposesAndIsHeard("Marco", STARTER_MAIN_DESSERT.subList(1, 3));
  }

  @Then("Lena's request holds a valid 2-course Menu")
  public void aTwoCourseMenu() {
    assertThat(statusOfLenasRequestTo("Marco")).isEqualTo("ANSWERED");
    assertThat(helpsOfLenasRequestTo("Marco").get(0).get("answer").get("course")).hasSize(2);
  }

  @When("Lena asks chef Marco for a crème fraîche substitute")
  public void lenaAsksMarcoForASubstitute() {
    lastResponse =
        driver.postAsPremium(
            "/help-requests",
            HelpRequests.LENA,
            "cook",
            """
            {"title":"Creme fraiche in tomato soup","type":"INGREDIENT_SUBSTITUTE",
             "description":"The shop has none","recipe":"%s","ingredient":"%s",
             "ingredientName":"creme fraiche","substituteRequirements":"200 g",
             "preferredProvider":["CHEF"],"chef":"%s"}"""
                .formatted(
                    HelpRequests.TOMATO_SOUP.value(),
                    HelpRequests.CREME_FRAICHE.value(),
                    HelpRequests.MARCO.value()));
  }

  @Then("Lena's substitute request to Marco is refused")
  public void ingredientRequestIsRefused() {
    // the schema's else branch: only a menu request may name a chef -> 400 (step 9)
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(400);
    assertThat(driver.json(lastResponse).get("code").asText()).isEqualTo("VALIDATION_FAILED");
  }

  @Then("nothing goes to Marco")
  public void nothingGoesToMarco() {
    driver.noMessage(createdQueue);
  }

  @When("Marco proposes 11 courses")
  public void marcoProposesElevenCourses() {
    List<String> eleven = new ArrayList<>();
    for (int step = 1; step <= 11; step++) {
      eleven.add(course(step, "Course " + step, "0d6f1a2b-3c4d-4e5f-8a6b-7c8d9e0f1a31"));
    }
    lastResponse = chefProposes("Marco", eleven);
  }

  @Then("the Menu is refused")
  public void menuIsRefused() {
    // INV-32: at most 10 courses, refused by the contract (maxItems) before the domain
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(400);
    assertThat(driver.json(lastResponse).get("code").asText()).isEqualTo("VALIDATION_FAILED");
  }

  @Then("Lena's request holds no Menu")
  public void noMenu() {
    assertThat(helpsOfLenasRequestTo("Marco")).isEmpty();
  }

  @When("Marco proposes a Menu serving {int}")
  public void marcoProposesServing(int servings) {
    lastResponse = chefProposes("Marco", STARTER_MAIN_DESSERT, servings);
  }

  // US-CA-01a R4.E4 (step 3 r38)

  @When("premium Lena, who is also a chef, asks herself for a Menu")
  public void lenaAsksHerself() {
    lastResponse =
        driver.postAsPremium(
            "/help-requests",
            HelpRequests.LENA,
            "cook,chef",
            menuRequest(SATURDAY_DINNER)
                .replace(
                    CHEFS.get("Marco").value().toString(), HelpRequests.LENA.value().toString()));
  }

  @Then("the meal-plan request is refused as her own")
  public void refusedAsHerOwn() {
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(403);
    assertThat(driver.json(lastResponse).get("code").asText()).isEqualTo("OWN_REQUEST");
  }

  // US-CA-01b R7.E8 (step 3 r38)

  @When("Marco sends a second Menu")
  public void marcoSendsASecondMenu() {
    lastResponse = chefProposes("Marco", STARTER_MAIN_DESSERT);
  }

  @Then("Marco's second Menu is refused and his first waits for Lena's decision")
  public void secondMenuRefused() {
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(409);
    assertThat(driver.json(lastResponse).get("code").asText()).isEqualTo("INVALID_STATE");
    assertThat(helpsOfLenasRequestTo("Marco")).hasSize(1);
  }

  // US-CA-01b R6

  /** The link to Grandma's Menu "Lasagne and salad" (a Help of an earlier request of Lena's). */
  static final String GRANDMAS_LASAGNE_AND_SALAD =
      "https://larder.example/help-requests/01a1db25-0a00-7000-8000-00000000c0de/helps/01a1db25-0a00-7000-8000-00000000c0df";

  @When("premium Lena asks chef Marco to review Grandma's Menu \"Lasagne and salad\"")
  public void lenaAsksMarcoToReview() {
    lastResponse =
        driver.postAsPremium(
            "/help-requests",
            HelpRequests.LENA,
            "cook",
            menuRequest(SATURDAY_DINNER)
                .replace(
                    "\"preferredProvider\"",
                    "\"reviewOf\":\"" + GRANDMAS_LASAGNE_AND_SALAD + "\",\"preferredProvider\""));
    assertThat(lastResponse.getStatusCode().value()).as(lastResponse.getBody()).isEqualTo(201);
  }

  @Then("Marco receives the meal-plan request with Grandma's Menu attached")
  public void marcoReceivesGrandmasMenu() {
    JsonNode created = driver.nextMessage(createdQueue, "HelpRequestCreated");
    assertThat(created.get("chef").asText()).isEqualTo(HelpRequests.MARCO.value().toString());
    JsonNode asked = created.get("askedProviders");
    assertThat(asked.findValuesAsText("providerType")).containsExactly("CHEF");
    assertThat(asked.get(0).get("provider").asText())
        .isEqualTo(HelpRequests.MARCO.value().toString());
    assertThat(created.get("reviewOf").asText()).isEqualTo(GRANDMAS_LASAGNE_AND_SALAD);
  }

  // US-CA-01b R7

  @Given("Marco has answered Lena's meal-plan request with a Menu")
  public void marcoHasAnsweredLenasRequest() {
    premiumLenaAsks("Marco");
    chefAnswers("Marco");
  }

  @Given("Marco has answered on Tuesday Lena's meal-plan request for Saturday 19:00")
  public void marcoHasAnsweredOnTuesday() {
    clock.moveTo(on("Tuesday", "10:00"));
    premiumLenaAsks("Marco");
    chefAnswers("Marco");
  }

  @Then("Lena's meal-plan request is closed")
  public void lenasRequestIsClosed() {
    assertThat(statusOfLenasRequestTo("Marco")).isEqualTo("CLOSED");
  }

  @When("Lena never responds until after the Occasion")
  public void lenaNeverResponds() {
    clock.moveTo(on("Sunday", "12:00"));
  }

  @Then("the Menu stays with Lena and nothing expires")
  public void nothingExpires() {
    driver.noMessage(timedOutQueue);
    assertThat(statusOfLenasRequestTo("Marco")).isEqualTo("ANSWERED");
    assertThat(helpsOfLenasRequestTo("Marco")).hasSize(1);
  }

  @When("Lena rejects Marco's Menu on {word} at {int}:{int}")
  public void lenaRejectsMarcosMenuOn(String day, int hour, int minute) {
    // the new deadline counts from the rejection: exactly the stated time (R7.E3, R8.E7)
    clock.standStillAt(on(day, "%02d:%02d".formatted(hour, minute)));
    lenaPostsOnHerRequestTo(
        "Marco",
        "/helps/" + helpBy.get("Marco") + "/rejection",
        "{\"note\":\"Too much meat for her\"}");
  }

  @Then("the request stays open and Marco may answer again until Friday 18:00")
  public void staysOpenUntilFriday1800() {
    JsonNode request = lenasRequestTo("Marco");
    assertThat(request.get("status").asText()).isEqualTo("OPEN");
    assertMarcosDeadline(request.get("askedProviders"), "Friday", "18:00");
    assertThat(request.get("askedProviders").get(0).get("state").asText()).isEqualTo("ASKED");
  }

  @Then("the request is cancelled because no time is left before the Occasion")
  public void cancelledNoTimeLeft() {
    assertThat(statusOfLenasRequestTo("Marco")).isEqualTo("CANCELLED");
  }

  @Then("Lena is told that no time is left")
  public void lenaIsTold() {
    JsonNode cancelled = driver.nextMessage(cancelledQueue, "HelpRequestCancelled");
    assertThat(cancelled.get("helpRequest").asText()).isEqualTo(requestTo.get("Marco"));
    assertThat(cancelled.get("helpRequester").asText())
        .isEqualTo(HelpRequests.LENA.value().toString());
    assertThat(cancelled.get("reason").asText()).isEqualTo("NO_TIME_LEFT");
  }

  @When("Lena cancels her request before any answer")
  public void lenaCancelsBeforeAnyAnswer() {
    lenaCancelsHerRequestTo("Marco");
  }

  @Then("the request is withdrawn and Marco is told")
  public void withdrawnAndMarcoIsTold() {
    assertThat(statusOfLenasRequestTo("Marco")).isEqualTo("CANCELLED");
    JsonNode cancelled = driver.nextMessage(cancelledQueue, "HelpRequestCancelled");
    assertThat(cancelled.get("reason").asText()).isEqualTo("COOK");
    assertThat(cancelled.get("askedProviders").get(0).get("provider").asText())
        .isEqualTo(HelpRequests.MARCO.value().toString());
  }

  // US-CA-01c R8

  /** An Occasion a week after Monday 30 November: Monday 7 December, 19:00. */
  static final String A_WEEK_LATER =
      """
      {"name":"Dinner a week later","dateTime":"2026-12-07T19:00:00+01:00","guests":4}""";

  private void premiumLenaAsksOnMondayAt1800ForAWeekLater() {
    // the first deadline counts from the request: exactly the stated time (R8.E1)
    clock.standStillAt(on("Monday", "18:00"));
    premiumLenaAsks("Marco", A_WEEK_LATER);
  }

  @When("on Monday at 18:00 premium Lena asks chef Marco for a Menu for an Occasion a week later")
  public void lenaAsksOnMondayForAWeekLater() {
    premiumLenaAsksOnMondayAt1800ForAWeekLater();
  }

  @Given(
      "on Monday at 18:00 premium Lena has asked chef Marco for a Menu for an Occasion a week later")
  public void lenaHasAskedOnMondayForAWeekLater() {
    premiumLenaAsksOnMondayAt1800ForAWeekLater();
    driver.nextMessage(createdQueue, "HelpRequestCreated");
  }

  @Then("Marco's deadline is {word} {int}:{int}")
  public void marcosDeadlineIs(String day, int hour, int minute) {
    assertMarcosDeadline(
        driver.nextMessage(createdQueue, "HelpRequestCreated").get("askedProviders"),
        day,
        "%02d:%02d".formatted(hour, minute));
  }

  @When("Marco stays silent until Wednesday 18:00")
  public void marcoStaysSilent() {
    clock.moveTo(on("Wednesday", "18:00").plusSeconds(5));
  }

  @Then("Lena's meal-plan request times out")
  public void lenasRequestTimesOut() {
    JsonNode timedOut = driver.nextMessage(timedOutQueue, "HelpRequestTimedOut");
    assertThat(timedOut.get("helpRequest").asText()).isEqualTo(requestTo.get("Marco"));
    assertThat(timedOut.get("timedOutProviders").size()).isEqualTo(1);
    assertThat(timedOut.get("timedOutProviders").get(0).asText()).isEqualTo("CHEF");
  }

  @Then("chef Ana is suggested")
  public void anaIsSuggested() {
    // R8.E3 partly: naming another Chef waits for INV-30 (Chef availability, step 6 F2)
    throw new PendingException("INV-30 planned: suggesting another Chef needs Chef availability");
  }

  @When("Marco answers with a Menu on Wednesday at 17:58")
  public void marcoAnswersAt1758() {
    clock.moveTo(on("Wednesday", "17:58"));
    chefAnswers("Marco");
  }

  @Then("the answer counts and the request does not time out")
  public void theAnswerCounts() {
    clock.moveTo(on("Wednesday", "18:00").plusSeconds(5));
    driver.noMessage(timedOutQueue);
    assertThat(statusOfLenasRequestTo("Marco")).isEqualTo("ANSWERED");
  }

  @Then("Marco's new deadline is Friday 19:00, not Saturday 20:00")
  public void marcosNewDeadlineIsCapped() {
    assertMarcosDeadline(lenasRequestTo("Marco").get("askedProviders"), "Friday", "19:00");
  }
}
