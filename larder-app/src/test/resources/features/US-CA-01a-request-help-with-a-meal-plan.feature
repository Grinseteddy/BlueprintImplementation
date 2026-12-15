# Board B1 — Help with a meal plan. Rules and examples one to one from the Example Mapping
# (docs/cooking-assistance/design/invariants.md, US-CA-01a, after step 3 r32).
# @planned: later increment. Split part of US-CA-01 (boards-slices.md): US-CA-01a — Request a Menu from a Chef (R1, R3, R4, R5, R9); the story is quoted
# word for word from the domain knowledge graph (:Story_US_CA_01).
@B1 @US-CA-01a
Feature: As a Cook, I want to ask a Chef to propose a Menu for my Occasion, so that I get help planning and preparing my meals.

  Rule: R1 — A request covers exactly one Occasion

    @B1-S01 @INV-27 @R1.E1
    Scenario: Lena asks Marco for a Menu for "Mother-in-law visiting"
      When on Thursday at 19:00 premium Lena asks chef Marco for a Menu for "Mother-in-law visiting" on Saturday at 19:00, 4 guests, vegetarian, 60 €
      Then Marco receives the meal-plan request with the Occasion and no courses

    @B1-S01 @INV-27 @R1.E2
    Scenario: Menus for Saturday dinner and Sunday lunch are two requests
      When premium Lena asks chef Marco for a Menu for Saturday dinner and for a Menu for Sunday lunch
      Then there are two separate meal-plan requests, each with its own Occasion

    # R1.E3-R1.E5 (step 3 r38, backlog #5, user 2026-12-15): refused at the edge by the contract (400)
    @B1-S01 @INV-40 @R1.E3
    Scenario: Lena's Occasion is named "   "
      When premium Lena asks chef Marco for a Menu for an Occasion whose name is "   "
      Then the meal-plan request is refused for its occasion's name
      And no meal-plan request is sent

    @B1-S01 @INV-40 @R1.E4
    Scenario Outline: Lena's Occasion has the <field> "  "
      When premium Lena asks chef Marco for a Menu for an Occasion whose <field> is "  "
      Then the meal-plan request is refused for its occasion's <field>
      And no meal-plan request is sent

      Examples:
        | field        |
        | dietaryNeeds |
        | tastes       |

    @B1-S01 @INV-27 @R1.E5
    Scenario: Lena's Occasion has 101 guests
      When premium Lena asks chef Marco for a Menu for an Occasion with 101 guests
      Then the meal-plan request is refused for its occasion's guests
      And no meal-plan request is sent

  Rule: R3 — Only a premium Cook can request; an open request closes when premium ends

    # R3.E1, R3.E2: "upgrade offered" is the client's (it reads NOT_PREMIUM); premium is the token's claim
    # (ADR0012), so "ended yesterday" is a token without it (user, 2026-12-09).
    @B1-S01 @INV-28 @R3.E1
    Scenario: Tom on the free plan asks Marco
      When Tom, on the free plan, asks chef Marco for a Menu
      Then the meal-plan request is refused as not premium
      And no meal-plan request is sent

    @B1-S01 @INV-28 @R3.E2
    Scenario: Lena's premium ended yesterday
      When Lena, whose premium ended yesterday, asks chef Marco for a Menu
      Then the meal-plan request is refused as not premium
      And no meal-plan request is sent

    # INV-28 R3.E3: closing an open request when premium ends needs a Cook Profile contract (ADR0012 addition,
    # planned list) - not in increment 4.
    @planned @B1-S01 @INV-28 @R3.E3
    Scenario: Lena's premium ends while her request is open
      Given premium Lena has an open meal-plan request to chef Marco
      When Lena's premium ends on Tuesday
      Then the request is closed on Tuesday and Marco is told

  Rule: R4 — A Cook picks a Chef by name and can have several open requests

    @B1-S01 @INV-29 @R4.E1
    Scenario: Lena picks Marco
      When premium Lena asks chef Marco for a Menu
      Then only Marco receives the meal-plan request

    @B1-S01 @INV-29 @R4.E2
    Scenario: Lena asks Marco and Ana and accepts Marco's Menu
      Given premium Lena has asked chef Marco and chef Ana for Menus
      And Marco has answered with a Menu
      When Lena accepts Marco's Menu
      Then Marco's request is closed
      And Ana's request stays open

    @B1-S01 @INV-29 @R4.E3
    Scenario: Lena closes Ana's request herself
      Given premium Lena has asked chef Ana for a Menu
      When Lena cancels her request to Ana
      Then Ana's request is cancelled and Ana is told

    # R4.E4 (step 3 r38, backlog #5, user 2026-12-15): asking oneself could only time out (review Q-5)
    @B1-S01 @INV-36 @R4.E4
    Scenario: Lena, who is also a Chef, picks herself
      When premium Lena, who is also a chef, asks herself for a Menu
      Then the meal-plan request is refused as her own
      And no meal-plan request is sent

  # INV-30: Chef availability needs a Chef calendar contract (step 3 r32) - planned until one exists.
  Rule: R5 — Only Chefs who can answer in time can be selected, in their own time zone

    @planned @B1-S01 @INV-30 @R5.E1
    Scenario: Sam in New York can answer in time
      Given the deadline is Friday 19:00 CET and chef Sam in New York works on Thursday until 18:00 local time
      Then Sam is listed

    @planned @B1-S01 @INV-30 @R5.E2
    Scenario: Sam is away until Saturday
      Given chef Sam is away until Saturday
      Then Sam is not listed

  Rule: R9 — A new request needs at least 48 h before the Occasion

    @B1-S01 @INV-31 @R9.E1
    Scenario: Asked Thursday 19:00 for Saturday 19:00
      When on Thursday at 19:00 premium Lena asks chef Marco for a Menu for Saturday at 19:00
      Then the meal-plan request is sent with Marco's deadline Friday 19:00

    @B1-S01 @INV-31 @R9.E2
    Scenario: Asked Thursday 20:00 for Saturday 19:00
      When on Thursday at 20:00 premium Lena asks chef Marco for a Menu for Saturday at 19:00
      Then the meal-plan request is refused as too close to the Occasion
      And no meal-plan request is sent
