# Board B1 — Help with a meal plan. Rules and examples one to one from the Example Mapping
# (docs/cooking-assistance/design/invariants.md, US-CA-01b, after step 3 r32).
# @planned: later increment. Split part of US-CA-01 (boards-slices.md): US-CA-01b — Answer and decide (R2, R6, R7); the story is quoted
# word for word from the domain knowledge graph (:Story_US_CA_01).
@B1 @US-CA-01b
Feature: As a Cook, I want to ask a Chef to propose a Menu for my Occasion, so that I get help planning and preparing my meals.

  Rule: R2 — The Chef proposes the courses and a recipe for each; Chefs never handle substitutions

    @B1-S02 @INV-32 @R2.E1
    Scenario: Marco proposes starter, main and dessert
      Given premium Lena has asked chef Marco for a Menu
      When Marco proposes starter, main and dessert, each with a recipe
      Then Lena's request holds a Menu of 3 courses with 3 recipes

    @B1-S02 @INV-32 @R2.E2
    Scenario: Marco proposes main and dessert only
      Given premium Lena has asked chef Marco for a Menu
      When Marco proposes main and dessert only
      Then Lena's request holds a valid 2-course Menu

    # R2.E3: a substitute request naming a chef is refused, nothing goes to Marco; the separate request to
    # the Community or the Grandma Avatar is Lena's own (user, 2026-12-09).
    @B1-S02 @INV-32 @R2.E3
    Scenario: A crème fraîche substitute is never asked of Marco
      When Lena asks chef Marco for a crème fraîche substitute
      Then Lena's substitute request to Marco is refused
      And nothing goes to Marco

    @B1-S02 @INV-32 @R2.E4
    Scenario: Marco proposes 11 courses
      Given premium Lena has asked chef Marco for a Menu
      When Marco proposes 11 courses
      Then the Menu is refused
      And Lena's request holds no Menu

    # R2.E5 (step 3 r38, backlog #5, user 2026-12-15)
    @B1-S02 @INV-32 @R2.E5
    Scenario: Marco's Menu serves 101
      Given premium Lena has asked chef Marco for a Menu
      When Marco proposes a Menu serving 101
      Then the Menu is refused
      And Lena's request holds no Menu

  Rule: R6 — A Chef can review any Menu from the Grandma Avatar

    @B1-S01 @INV-33 @R6.E1
    Scenario: Lena asks Marco to review Grandma's "Lasagne and salad"
      When premium Lena asks chef Marco to review Grandma's Menu "Lasagne and salad"
      Then Marco receives the meal-plan request with Grandma's Menu attached

    # INV-33 R6.E2: offering the review option is the client's (step 6 F3) - the service cannot show it;
    # confirmed step 3 r37 (user, 2026-12-15): the service does not check reviewOf against Grandma's Menus.
    @planned @B1-S01 @INV-33 @R6.E2
    Scenario: Lena has no Grandma Menu
      Given Lena has no Grandma Menu
      Then the review option is not offered

  Rule: R7 — An Answer is the complete Menu; the Cook accepts, rejects or leaves it

    @B3-S04 @INV-34 @R7.E1
    Scenario: Lena accepts Marco's Menu
      Given Marco has answered Lena's meal-plan request with a Menu
      When Lena accepts Marco's Menu
      Then Lena's meal-plan request is closed

    # R7.E2: the time-out (B3-S06) is what must not fire once a Menu is there (user, 2026-12-09).
    @B3-S06 @INV-34 @R7.E2
    Scenario: Lena never responds
      Given Marco has answered Lena's meal-plan request with a Menu
      When Lena never responds until after the Occasion
      Then the Menu stays with Lena and nothing expires

    @B3-S05 @INV-34 @R7.E3
    Scenario: Lena rejects on Wednesday 18:00
      Given Marco has answered on Tuesday Lena's meal-plan request for Saturday 19:00
      When Lena rejects Marco's Menu on Wednesday at 18:00
      Then the request stays open and Marco may answer again until Friday 18:00

    # INV-34 R7.E4, R7.E5: passing a request on to another Chef goes with INV-30 (step 6 F1) - planned.
    @planned @B3-S05 @INV-34 @R7.E4
    Scenario: Lena rejects and passes it to Ana
      Given Marco has answered Lena's meal-plan request with a Menu
      When Lena rejects it and passes it to chef Ana
      Then Ana gets the request and does not see Marco's Menu

    @planned @B3-S05 @INV-34 @R7.E5
    Scenario: Lena tries to pass it to Sam, away next week
      Given Marco has answered Lena's meal-plan request with a Menu
      When Lena tries to pass it to chef Sam, away next week
      Then Sam is not offered

    @B3-S05 @INV-34 @INV-35 @R7.E6
    Scenario: Lena rejects on Friday 21:00 with the Occasion on Saturday 19:00
      Given Marco has answered on Tuesday Lena's meal-plan request for Saturday 19:00
      When Lena rejects Marco's Menu on Friday at 21:00
      Then the request is cancelled because no time is left before the Occasion
      And Lena is told that no time is left

    @B3-S03 @INV-34 @R7.E7
    Scenario: Lena cancels before any answer
      Given premium Lena has asked chef Marco for a Menu
      When Lena cancels her request before any answer
      Then the request is withdrawn and Marco is told

    # R7.E8 (step 3 r38, backlog #5, user 2026-12-15): a Chef answers again only after a rejection (O-12)
    @B1-S02 @INV-34 @R7.E8
    Scenario: Marco sends a second Menu before Lena decides
      Given Marco has answered Lena's meal-plan request with a Menu
      When Marco sends a second Menu
      Then Marco's second Menu is refused and his first waits for Lena's decision
