# Board B1 — Help with a meal plan. Rules and examples one to one from the Example Mapping
# (docs/cooking-assistance/design/invariants.md, US-CA-01c, after step 3 r32).
# @planned: later increment. Split part of US-CA-01 (boards-slices.md): US-CA-01c — Deadlines and resets (R8); the story is quoted
# word for word from the domain knowledge graph (:Story_US_CA_01).
@B1 @US-CA-01c
Feature: As a Cook, I want to ask a Chef to propose a Menu for my Occasion, so that I get help planning and preparing my meals.

  Rule: R8 — First request times out after 48 h or 24 h before the Occasion, whichever is earlier; every reset gives 48 h

    @B3-S06 @INV-35 @R8.E1
    Scenario: Asked Monday 18:00
      When on Monday at 18:00 premium Lena asks chef Marco for a Menu for an Occasion a week later
      Then Marco's deadline is Wednesday 18:00

    @B3-S06 @INV-35 @R8.E2
    Scenario: Asked Thursday 10:00 for Saturday 19:00
      When on Thursday at 10:00 premium Lena asks chef Marco for a Menu for Saturday at 19:00
      Then Marco's deadline is Friday 19:00

    # R8.E3, time-out part active (backlog #2, user 2026-12-14); "Ana suggested" stays planned below (INV-30)
    @B3-S06 @INV-35 @R8.E3
    Scenario: Marco silent until Wednesday 18:00 — the request times out
      Given on Monday at 18:00 premium Lena has asked chef Marco for a Menu for an Occasion a week later
      When Marco stays silent until Wednesday 18:00
      Then Lena's meal-plan request times out

    # R8.E3 planned (user, 2026-12-09): "Ana suggested" waits for INV-30 (step 6 F2); strict Cucumber fails a pending step.
    @planned @B3-S06 @INV-35 @INV-30 @R8.E3
    Scenario: Marco silent until Wednesday 18:00
      Given on Monday at 18:00 premium Lena has asked chef Marco for a Menu for an Occasion a week later
      When Marco stays silent until Wednesday 18:00
      Then Lena's meal-plan request times out
      And chef Ana is suggested

    # INV-34/35 R8.E4, R8.E5: taking another Chef after a time-out is passing the request on (INV-30, step 6 F1).
    @planned @B3-S06 @INV-35 @R8.E4
    Scenario: Lena takes Ana on Wednesday 18:00
      Given Lena's request to Marco has timed out
      When Lena takes chef Ana on Wednesday at 18:00
      Then Ana's deadline is Friday 18:00

    @planned @B3-S06 @INV-35 @R8.E5
    Scenario: Lena takes Ana on Friday 19:00
      Given Lena's request to Marco has timed out
      When Lena takes chef Ana on Friday at 19:00
      Then the request is cancelled because no time is left and Lena is told

    @B3-S06 @INV-35 @R8.E6
    Scenario: Marco answers Wednesday 17:58
      Given on Monday at 18:00 premium Lena has asked chef Marco for a Menu for an Occasion a week later
      When Marco answers with a Menu on Wednesday at 17:58
      Then the answer counts and the request does not time out

    @B3-S05 @INV-35 @R8.E7
    Scenario: Lena rejects Marco's Menu Thursday 20:00, Occasion Saturday 19:00
      Given Marco has answered on Tuesday Lena's meal-plan request for Saturday 19:00
      When Lena rejects Marco's Menu on Thursday at 20:00
      Then Marco's new deadline is Friday 19:00, not Saturday 20:00
