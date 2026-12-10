# Independent review — Cooking Assistance increment 4 (Board B1)

Step 13, US-CA-01a/b/c, slices B1-S01 and B1-S02, with the shared B3-S03 to B3-S06 extended for meal plans, and SEC-18 read access. Moderator: the orchestrating session. Reviewers were separate agents in fresh contexts, read-only; the inspectors did not open the ledger or the journals.

## 1. Reverse check (documents against code)
- Run at the end of step 12 (read-only agent): 15 findings, resolved there by the user (see the step 12 journal). Entry criterion met: no open drift.
- Scoped, after the rework of this step (read-only agent, Sonnet, by reading): 41 claims; 12 drifts, all document corrections (user, 2026-12-10):
  - SEC-18 reading rule for earlier notes missing in INV-07, INV-15, INV-24, the design brief (notes row), OpenAPI `previousNotes` and the ADR0013 addition (#1–#6) → step 3 r35, step 2 revision, step 4 r34, ADR0013 addition sentence.
  - INV-35 "nobody is asked again when no time is left" missing in INV-35, OpenAPI `rejectHelp`, AsyncAPI channel text, message summary and `helpRequest` (#7–#11), and the step 2 texts (brief transitions and state diagram, boards-slices B3-S05, #12) → step 3 r35, step 4 r34, step 2 revision, step 1 wording.
  - Matching: INV-33 / `reviewOf` 7, enum values and events 4, spec versions and CHANGELOG 3, test trace tokens 14. Open none.

## 2. Fagan inspection
- Package: the diff `b305dd1..HEAD` (merge of increment 3; local `origin/main`, GitHub not reachable from the sandbox), 104 files without ledger and journals; the approved artifacts (boards and slices, design brief, invariants with the B1 Example Mapping up to r33 and its readiness, OpenAPI 1.0.21, AsyncAPI 1.0.17, CHANGELOG, ADR0006–0021, SADR0008, quality scenarios), step 12's coverage report and the planned list.
- Two inspectors, Sonnet, `fagan-code-inspector`, in parallel: domain (1 major, 5 minor, 6 questions), architecture (2 major, 3 minor, 7 questions). Merged to two majors and nine minors. Spec ↔ code: no mismatch found.
- Not inspected: generated code; parts of the larger test bodies (HelpRequestMealPlanTest, HelpRequestQueryIT, MealPlanSteps) beyond titles, traces and samples (architecture inspector); persistence and messaging mappers (domain inspector).

| # | Sev | From | Defect | Decision |
|---|---|---|---|---|
| M-1 | major | A-1 | `previousNotes` showed the notes of a Cook's earlier requests without checking that the reader may read them (SEC-18): a Community member saw a note from an earlier Grandma-only request | reworked: step 11 test-first (M-1a Red, Green, trial); two approved tests read as the requester (user) |
| M-2 | major | A-2, D-5 | `reviewOf` had to be an https link — a rule in no approved artifact, refused with `INVALID_PICTURE_LINK`, no length bound | document as is (user): step 3 r34 INV-33 (https, at most 2048 characters, refused like a picture link); step 4 r34 descriptions only (not breaking); length test-first in step 6 |
| m-3 | minor | D-1 | R7.E3 "Marco may answer again until Fri 18:00" never exercised | reworked: domain test (green on activation, trial) |
| m-4 | minor | D-2 | R4.E2 "Ana's request stays open" cannot fail at domain level | reworked: retitled as a design property (separate aggregates); the acceptance scenario shows it end to end (user) |
| m-5 | minor | D-3 | INV-35's boundary (rejection exactly at Occasion − 24 h) not pinned | reworked: domain test (green on activation, trial) |
| m-6 | minor | D-4 | three test titles cited wrong IDs | reworked: traces corrected |
| m-7 | minor | D-6, arch Q-2 | with no time left, HelpRejected carried a Chef asked again with a deadline already past | reworked (user: don't re-arm): step 6 test-first; AsyncAPI description (step 4 r34) |
| m-8 | minor | A-3 | `NoCourseProposed` comment read as contradicting the spec | reworked: comment |
| m-9 | minor | A-4 | no test of another Chef reading Marco's helps (SEC-18) | reworked: HelpQueryIT test (green on activation, trial) |
| m-10 | minor | A-5 | the documented load command did not name the premium and chef tokens | reworked: CLAUDE.md |
| m-11 | minor | arch Q-6 | `HelpRequestTimedOut.suggestedProviders` written as `[]` | rejected: `[]` is the approved increment-1 behavior (R8.E3, "not absent"), valid per the spec |

Questions, answered by the author or decided by the user:
- Domain Q-1 → m-7; Q-2 → M-2; Q-3 → m-4; Q-4: R3.E2 rests on the token's claim like R3.E1 (user, 2026-12-09); Q-5: a Cook addressing a meal-plan request to themself → planned (step 3 open question); Q-6: the suggestion half of R8.E3 is planned with INV-30.
- Architecture Q-1: writes reveal a request's existence (422 PROVIDER_NOT_ASKED, 403 NOT_REQUESTER) → planned (step 14); Q-2 → m-7; Q-3: ADR0014's exception for INV-40 was the user's decision of 2026-11-27; Q-4: a meal plan asks a Chef only (INV-01), Grandma's Menus reach the service only as a `reviewOf` link, so a Grandma Menu message is dead-lettered by design; Q-5: QS-01 counts the showable examples, the planned ones are listed (step 12); Q-6 → m-11; Q-7: the Chef stored twice and the unmeasured SEC-18 filter cost stay with QS-11 and the planned `list()` item.

## 3. Rework
- M-1: `HelpRequestQueryIT.previousNotesLeaveOutRequestsTheReaderMayNotRead` Red ("[previousNotes] expected: null"); Green: `readById` and `previousNotes` take the reader, earlier requests limited to `READABLE_REQUESTS`; trial (condition removed) fails only M-1a. The first Red run did not count (Docker disk full; build cache pruned with the user's consent).
- M-2: `HelpRequestMealPlanTest.aReviewOfLinkIsAtMost2048Characters` Red ("Expecting code to raise a throwable"); Green: `PictureLinkTooLong` for a `reviewOf` longer than 2048; trial fails only the new test.
- m-7: `aRejectionWithNoTimeLeftAsksNobodyAgain` Red (Marco ASKED with a past deadline); Green: `reject` asks again only when time is left; trial (always re-arm) fails only the new test.
- m-3, m-5, m-9: green on activation as predicted; trials matched (m-3 with the existing re-ask deadline tests of all types).
- Refactor agent (rework group): one link rule `PictureLinks.ensureSecureAndShortEnough` for pictures (INV-38) and `reviewOf` (INV-33), `ensureReviewOfLinkedLikeAPicture`; tests byte-identical; kept by the user.
- Full `verify` after the rework: green (cooking-assistance 705 fast + 250 ITs, larder-app 14 fast + 128 ITs with 9 skipped; 396 s). After the document corrections: Spectral clean, fast suite green, intent coverage without gaps.

## 4. Follow-up
- Re-inspection by a fresh inspector (Sonnet, not one of the first two), changed units only: M-1, M-2, m-3 to m-10 resolved; one new minor:
  - R-1: no approved document stated that earlier notes come only from requests the reader may read → document corrections together with reverse-check drifts #5, #6 (ADR0013 addition, OpenAPI `previousNotes`).
- Exit: no accepted major defect open.

## 5. Counts
- Inspection: major 2 (accepted 2: 1 code, 1 document plus code), minor 9 (accepted 8, rejected 1); questions 13, all answered or planned.
- Follow-up: major 0, minor 1 (document correction).
- Reverse check after the rework: 41 claims, 12 drifts corrected, open none.
- Planned list additions: writes reveal a request's existence (step 14); a Cook addressing a meal-plan request to themself (step 3 open question).
