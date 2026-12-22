# Traceability report — Cook Assistance (Cooking Assistance)

Closing report of the `blueprint-service-implementation` run, step 15, 2026-12-12. Sources: the ledger
(`implementation-log.md`), the journals in `ledger/`, the review and security reports in `reviews/`,
the intent-coverage reports in `coverage/`, the design documents, the ADR index and the spec CHANGELOG.
Counts are copied from those sources; where a source states a count, that count is used.

## 1. Scope and artifacts used

| Step | Artifact | Source |
|---|---|---|
| 0 | Start, working mode, delivery | user answers; EXACT Coding vendored into `.claude/skills/` at commit 88fb3f9, autonomy **full-hitl**; refactor agent `.claude/agents/refactor.md` at 88fb3f9 |
| 1 | Boards, slices, user stories, slice plan, walking skeleton | domain knowledge graph `Requirements/FullGraphWithEventStormingDetailAndExampleMapping.ttl` + board photos; architecture decision graph `larder-adr.ttl` (uploaded); → `design/boards-slices.md` |
| 2 | Design brief (one aggregate: Help Request, Help as entity, D1–D6) | reuse of step 1 + graph → `design/design-brief.md` |
| 3 | Invariants INV-01…INV-40, Example Mapping per board | graph (`Art_ExMap_US_CA_01…04`) checked against the photos → `design/invariants.md`, `example-mapping/readiness.md` |
| 4 | OpenAPI and AsyncAPI | uploaded (Chapter12 ClaudeFable51), revised per P1–P14 → `api/cooking-assistance.openapi.yaml`, `api/cooking-assistance.asyncapi.yaml`; OpenAPI 1.0.0 → 1.0.23, AsyncAPI 1.0.0 → 1.0.19 (`api/CHANGELOG.md`) |
| 5 | Quality scenarios QS-01…QS-16, ADR0006–ADR0021, SADR0008 | `larder-adr.ttl` held no quality nodes → generated from answers to the step 5 questions → `design/quality-scenarios.md`, `adr/` |

- Method: EXACT Coding (Predictive TDD), one behavior per activation, a prediction before every check,
  a trial for every test green on activation and every new gate; refactoring in an isolated `refactor`
  agent per group with test snapshots; reviews in separate read-only agents.
- Code: repository root `BlueprintImplementation`, modules `cooking-assistance` (hexagonal: `domain`,
  `application`, `adapter.in.rest`, `adapter.in.messaging`, `adapter.out.persistence`,
  `adapter.out.messaging`) and `larder-app` (host, acceptance tests); plus `load-tests` (profile `load`).
- Shape: a module of the Larder monolith (ADR0001/AP0001, ADR0007), backend only; micro-UI → later run.
- Ledger `docs/cooking-assistance/implementation-log.md`; journals `docs/cooking-assistance/ledger/journal-inc<k>-step<n>.md`,
  `journal-inc4-gate.md`, `journal-step15.md`.

## 2. Increments in the order they ran

| Inc | Board | Stories | Slices | Approved |
|---|---|---|---|---|
| 0 | Walking skeleton | US-CA-03 | B3-S01 + B3-S02 | 2026-11-02 |
| 1 | B3 — Help with a preparation step | US-CA-03 | B3-S02 extended, B3-S03 (cancel), B3-S04 (accept), B3-S05 (reject), B3-S06 (time-out) | 2026-11-08 |
| 2 | B2 — Help with ingredient substitution | US-CA-02 | B2-S01, B2-S02; B3-S03…S06 reused | 2026-11-12 |
| 3 | B4 — Help with a catastrophe | US-CA-04 | B4-S01, B4-S02; B3-S06 time-out per side; B3-S03…S05 reused | 2026-11-26 |
| 4 | B1 — Help with a meal plan | US-CA-01a, 01b, 01c | B1-S01, B1-S02; B3-S03…S06 extended for meal plans; SEC-18 read access; INV-40 | 2026-12-12 |

Walking skeleton (inc 0) proved end to end on PostgreSQL 16 + RabbitMQ 3.13: domain, persistence +
outbox, application, REST in, Grandma consumer (dead letter after 5 deliveries), relay with publisher
confirms, query side, `larder-app` host, acceptance (13 scenarios), contract, architecture, correlation.
Decisions proven: ADR0006–0008, 0010, 0011, 0012/0013 (scopes, provider asked), 0014, 0015 (order,
stable id, consumer dead letter), 0016. Not reached then (built in inc 1): relay backoff and dead letter,
four further events, requester-only rules, log content, backlog metric, security logging, list GETs.
Contradicted and fixed at the skeleton review: ADR0019 tools not wired (→ CI jobs), ADR0018 Spectral not
in `verify` (→ added, gate trial), ADR0009 own database user unproven (→ D1–D4 test-first).

## 3. User stories and Example Mapping per board

| Story | Board | Examples done | State | Planned (handed on) |
|---|---|---|---|---|
| US-CA-03 | B3 | 25/25 | done | — |
| US-CA-02 | B2 | 24/24 | done | — |
| US-CA-04 | B4 | 23/23 (incl. S1.E1, S1.E2 added in step 15) | done | — |
| US-CA-01a | B1 | 9/12 | accepted as partial | R3.E3 (premium end, INV-28); R5.E1, R5.E2 (INV-30) |
| US-CA-01b | B1 | 10/13 | accepted as partial | R6.E2 (review option is the client's); R7.E4, R7.E5 (INV-30) |
| US-CA-01c | B1 | 4/7 | accepted as partial | R8.E3–R8.E5 (INV-30) |

QS-01 share at inc 4: 93 of 93 showable examples have an acceptance scenario (100 %); 9 B1 examples planned.

| Board | Rules | Examples | Red cards | State |
|---|---|---|---|---|
| B3 | 8 + 4 added (INV-36–39) | 21 + 4 | Q1 (notes for the same step of the same recipe) answered 2026-11-02 | ready, built inc 0–1 |
| B2 | 7 | 24 | Q1 (both silent → only told), pictures (no) answered 2026-11-08; Q-D1…Q-D3 of the inc 1 review answered at the inc 2 gate | ready, built inc 2 |
| B4 | 9 + 1 added (INV-40, every board) | 21 + 2 (S1.E1, S1.E2, step 15) | Q1 (only a request that asks the Community notifies it) answered 2026-11-12 | ready, built inc 3 |
| B1 | 9 | 32 (R2.E4, R8.E7 added) | Q1 (Cook judges the Menu), Q2 (48 h reset capped at Occasion − 24 h), course bound 1..10, Occasion as fields — answered 2026-11-27 (step 3 r27–r30) | ready, built inc 4 |

Open red cards: none. Open questions raised later are in §11 and §12.

## 4. Traceability matrix

Rule → board → story → examples → slice → board element → spec element → main class → tests → increment → state.
HR = `domain/helprequest/HelpRequest`. Test levels: A acceptance, Ad adapter, Ap application, D domain,
O other. A plain number is the count of passing tests tracing the rule (all levels).

| Rule | Board | Story | Examples | Slice | Board el. | Spec | Main class / method | Tests | Inc | State |
|---|---|---|---|---|---|---|---|---|---|---|
| INV-01 | B3 | 03 | R1.E1–E4 | B3-S01 (+S02) | Req | create, provide | HR.ensureProvidersMayBeAsked, ensureProviderWasAsked; ChefNotAllowed, NoHelpProviderChosen, ProviderNotAsked | 19 A Ad Ap D O | 0 | complete |
| INV-02 | B3 | 03 | R2.E1–E3 | B3-S01 | Req | create | HR.ensureOneStepOfOneRecipe | 14 A Ad Ap D | 0 | complete |
| INV-03 | B3 | 03 | R3.E1 | B3-S01 | Req | create (schema 400) | none (schema only, by design) | 1 A | 0 | complete, no D test |
| INV-04 | B3 | 03 | R4.E1, E3 | B3-S02 | Prov | provide | HR.provideHelp | 8 A Ad D | 0 | complete |
| INV-05 | B3 | 03 | R4.E2–E4 | B3-S04 | Acc | accept | HR.accept; HelpNotInRequest | 16 A Ad Ap D | 1 | complete |
| INV-06 | B3 | 03 | R5.E1–E2 | B3-S05 | Rej | reject | HR.reject, askAgain; RejectionNoteRequired | 26 | 1 | complete |
| INV-07 | B3 | 03 | R6.E1 | read model | — | getHelpRequestById previousNotes | JdbcHelpRequestQueries | 18 | 1 (SEC-18 in 4) | complete |
| INV-08 | B3 | 03 | R7.E1–E2 | B3-S03 | Canc | cancel | HR.cancel | 21 | 1 | complete |
| INV-09 | B3 | 03 | R8.E1–E4 | B3-S06 | TO | timeout, provide | HR.timeOut; AnswerTooLate | 27 | 1 | complete |
| INV-10 | B2 | 02 | R1.E1–E4 | B2-S01 | Req | create | HR.requestHelpWithIngredient | 15 | 2 | complete |
| INV-11 | B2 | 02 | R2.E1–E3 | B2-S01 | Req | create | HR.ensureOneIngredientOfOneRecipe | 36 | 2 | complete |
| INV-12 | B2 | 02 | R3.E1–E3 | B2-S02 | Prov | provide | HR.ensureSomethingProposed | 84 | 2 | complete |
| INV-13 | B2 | 02 | R3.E4–E5 | B3-S04 | Acc | accept | HR.accept | 8 | 2 | complete |
| INV-14 | B2 | 02 | R4.E1–E3 | B3-S05 | Rej | reject | HR.askAgain | 8 | 2 | complete |
| INV-15 | B2 | 02 | R5.E1–E3 | B2-S02 / B3-S05 | Prov, Rej | provide, reject, notes | HR.ensureNotRejectedBefore | 23 | 2 | complete |
| INV-16 | B2 | 02 | R6.E1–E2 | B3-S03 | Canc | cancel | HR.cancel | 7 | 2 | complete |
| INV-17 | B2 | 02 | R7.E1–E4 | B3-S06 | TO | timeout | HR.timeOut, AnswerTime | 14 | 2 | complete |
| INV-18 | B4 | 04 | R1.E1–E4 | B4-S01 | Req | create | HR.requestHelpWithCatastrophe | 14 | 3 | complete |
| INV-19 | B4 | 04 | R2.E1–E4 | B4-S01 | Req | create | HR | 25 | 3 | complete |
| INV-20 | B4 | 04 | R3.E1 | B4-S01 | Req | create | HR, OutboxEventMapper | 21 | 3 | complete |
| INV-21 | B4 | 04 | R4.E1 | policy → Notification | — | publishHelpRequestCreated | none | 1 A | 3 | partial (own part only) |
| INV-22 | B4 | 04 | R5.E1–E2 | B3-S04 | Acc | accept | HR.accept | 8 | 3 | complete |
| INV-23 | B4 | 04 | R6.E1–E2 | B3-S05 | Rej | reject | HR.askAgain | 6 | 3 | complete |
| INV-24 | B4 | 04 | R7.E1 | read model | — | notes | JdbcHelpRequestQueries | 5 A Ad | 3 | complete, no D test |
| INV-25 | B4 | 04 | R8.E1 | B3-S03 | Canc | cancel | HR.cancel | 2 | 3 | complete |
| INV-26 | B4 | 04 | R9.E1–E5 | B3-S06 | TO | timeout | HR.timeOutSidesDueAt | 37 | 3 | complete |
| INV-27 | B1 | 01a | R1.E1–E2 | B1-S01 | Req meal plan | create | HR.requestHelpWithMealPlan, ensureBudgetWithinBounds | 19 | 4 | complete |
| INV-28 | B1 | 01a | R3.E1–E3 | B1-S01 | Req | create | HR.ensurePremium; NotPremium | 6 | 4 | partial (R3.E3 planned) |
| INV-29 | B1 | 01a | R4.E1–E3 | B1-S01 (+S02) | Req | create, provide | HR.ensureChefPicked | 22 | 4 | complete |
| INV-30 | B1 | 01a | R5.E1–E2 | B1-S01 | Req | CHEF_UNAVAILABLE planned | comment only | 0 | planned | missing (planned) |
| INV-31 | B1 | 01a | R9.E1–E2 | B1-S01 | Req | create | HR.ensureOccasionFarEnough | 10 | 4 | complete |
| INV-32 | B1 | 01b | R2.E1–E4 | B1-S02 | Prov | provide | HR.ensureEveryCourseHasARecipe; MenuProposal | 23 | 4 | complete |
| INV-33 | B1 | 01b | R6.E1 (E2 client) | B1-S01 | Req | create (reviewOf) | HR.ensureReviewOfLinkedLikeAPicture | 11 | 4 | complete |
| INV-34 | B1 | 01b | R7.E1–E7 | B3-S04 / S05 / S03 | Acc, Rej, Canc | accept, reject, cancel | HR.accept, reject | 15 | 4 | partial (E4, E5 planned) |
| INV-35 | B1 | 01c | R8.E1–E7 | B3-S06 / S05 | TO, Rej | timeout, reject, cancel NO_TIME_LEFT | HR.noTimeLeftBeforeTheOccasion | 18 | 4 | partial (E3–E5 planned) |
| INV-36 | B3 | 03 | S3.E1 | B3-S02 | Prov | provide | HR.ensureNotOwnRequest | 5 | 0 | complete |
| INV-37 | B3 (+B2, B4, B1) | 03 | S3.E2 | B3-S02 | Prov | provide | HR.ensureAnswerMatchesRequest | 24 | 0 | complete |
| INV-38 | B3 (+B4) | 03 | S3.E3 | B3-S02, B4-S01 | Prov, Req | provide, create | PictureLinks | 31 | 0 (B4: 3) | complete |
| INV-39 | B3 | 03 | S3.E4 | B3-S04 / S05 | Acc, Rej | accept, reject | HR.ensureNotRejected | 14 | 1 | complete |
| INV-40 | all (listed under B4) | 04 | S1.E1–E2 | all S01, S02 | Req, Prov | create, provide | HR.ensureTextGiven; TextRequired | 23 + 2 A (step 15) | 4 | complete |

Totals by the rows above: 40 rules — 35 complete (INV-03 and INV-24 without a domain-level test, by
construction), 4 partial (INV-21 own part only, the policy lives in the Notification context; INV-28,
INV-34, INV-35 with planned examples), 1 missing/planned (INV-30). (Agent C's first draft in step 15 counted 33
complete and 6 partial; this table is the verified version after D1 and the corrections.) Partial and
missing rules are in §11 items 1–3 and 7.

## 5. Quality matrix

| QS | Topic | ADRs | Verification | Result |
|---|---|---|---|---|
| QS-01 | Testability | 0006, 0008, 0009, 0011, 0016, 0017, SADR0008 | intent-coverage gate + JaCoCo | met: 100 % examples automated; domain lines 554/555 |
| QS-02 | Modularity | 0006, 0007, 0008 | ArchitectureRulesTest | met |
| QS-03 | Response time | — | `load.yml` Gatling | met, indicative: inc 4 local p95 12–36 ms, 0 of 2,757 failed; PR #11 gatling green; production: open verification (owner operations) |
| QS-04 | Broker outage | 0015, 0017 | BrokerOutageIT | met on Testcontainers; indicative for production |
| QS-05 | Database outage | 0009, 0017 | DatabaseOutageIT | met on test containers |
| QS-06 | Availability, RTO/RPO | none | — | open verification, owner operations (backup/HA of the shared Larder DB) |
| QS-07 | Read-your-writes | 0016 | HelpQueryIT, HelpRequestQueryIT, JdbcHelpRequestQueriesIT | met |
| QS-08 | Event timeliness | 0015 | OutboxTimelinessIT | met, indicative p95 0.89 s |
| QS-09 | Time-out timeliness | 0011, 0021 | TimeOutTimelinessIT | met; two instances indicative |
| QS-10 | Contention | 0010, 0015, 0021, SADR0008 | ConcurrentAnswersIT | indicative |
| QS-11 | Capacity | 0009 | `load.yml` seeded | met, indicative: recent page p95 46 ms |
| QS-12 | Erasure on Cook deregistered | 0012, 0013, 0019 | no slice | not verified → later run |
| QS-13 | Audit trail | 0012, 0013, 0019 | no slice | not verified → later run |
| QS-14 | Monitoring | 0015, 0020 | CorrelationIT, OutboxBacklogMetricIT, ManagementPortIT | metrics and correlation met; alert routing open verification (owner operations); OutboxBacklogMetricIT flaky 2/~11 runs on PR #10 |
| QS-15 | Compatibility | 0014, 0018 | `compatibility.yml` / spec-diff (oasdiff) | met |
| QS-16 | Build time | 0006, 0018 | `verify` job time | met: 5 min 47 s on PR #8; local 383–416 s in step 14 |

## 6. Reverse check (step 15, full)

Method:
- Script `tools/reverse-check/reverse_check.py` — mechanical structural claims of the documents against
  the code: story and example ids (`invariants.md` against the feature files and the intent inventory),
  states and events (brief lifecycle against domain code and AsyncAPI messages), enum values (both specs
  against hand-written Java enums), Problem codes (OpenAPI against codes the code produces), backticked
  column names (ADRs and design documents against a migrated database). Prints a drift table, exit 1 on
  any drift. Usage: `reverse_check.py <repository root> <inventory.yaml> [<columns file: table.column per line>]`.
- Schema: throwaway `postgres:16-alpine`, V1…V11 applied into `cooking_assistance` (56 columns in 6 tables).
- Three read-only agents, in parallel: A states/transitions, names, prose columns, unmatched enums;
  B user stories and slice plan; C traceability and quality matrix drafts.

| Checked by | Item | Count |
|---|---|---|
| script | story and example ids | 303 |
| script | states and events | 10 |
| script | enums | 14 |
| script | Problem codes | 22 |
| script | columns | 17 |
| agents | names | 34 |
| agents | columns (prose) | 16 |
| agents | enums (unmatched by the script) | 4 |
| agents | states | 13 |
| agents | slices | 12 |
| agents | rules | 40 |
| agents | scenarios | 102 |

Drift and resolution (user decisions 2026-12-12):

| Drift | Kind | Resolution |
|---|---|---|
| D1 | defect: US-CA-04 S1.E1, S1.E2 on the map, traced by domain tests only, no scenario, not in the inventory | step 12, test-first: two scenarios (Rule S1 in the US-CA-04 feature, 4 steps in CatastropheSteps, inventory S1.E1/E2); green on activation as predicted; trial (title pattern removed from HelpRequestCreate, regenerated) failed exactly S1.E1 with 422 instead of 400, as predicted; spec restored |
| D2–D8, D10 | document drift (story↔slice links, slice/command fields narrower than the traces, brief lifecycle and names, columns, readiness counts) | document corrections, owning steps 1, 2, 3, 5 (brief, boards-slices, invariants, readiness, ADR0016); code untouched |
| D9 | scenarios carrying a second `@INV` the rule did not list (R7.E6 INV-35, R8.E3 INV-30, US-CA-04 R3.E1 INV-38) | "also shown by" lines in `invariants.md` (Example Mapping change, user consent); tags unchanged |

Scoped re-check of the corrections (read-only agent): 3 major (answerType only absent in the domain;
brief :49/:69; brief §9 story↔slice table) and 6 minor follow-ups — all corrected; Example Mapping
unchanged; Mermaid valid. INV-40 moved under B4/US-CA-04 (text unchanged); INV-37 also from B1-S02.
Open drift: none. Final script run: 0 drift, exit 0.

Prediction mismatches (journal-step15), stated plainly:
- Script run 1: predicted < 15 drift rows, actual 94 — 88 from the script taking the map's id prefix
  US-CA-01 instead of the heading US-CA-01a/b/c, 5 from comparing narrowed payload status enums for
  equality, 2 real (D1). A defect in the script; fixed on the user's instruction; run 2 gave exactly the
  2 real rows, as predicted.
- Script rerun after the corrections: predicted 0, actual 4 — two "also shown by" citations read as
  definitions, two brief §3 Event cells holding two events / none. Again a parser defect; fixed; rerun 0.
- D1 activation mechanics: `-Dcucumber.filter.tags` did not reach the failsafe fork, so all 105
  scenarios ran (96 green, 9 @planned skipped). Accepted by the user.
- Agent B claimed no test names S1.E1/E2; wrong (HelpRequestCatastropheTest traces both).
- Full verify after D1 and the corrections: predicted exit 0, actual exit 1 — S1.E1 got a bare 400.
  The trial's spec had been restored with `mv` (old mtime), so Maven kept the trial's copy without the
  title pattern in `target/classes`; source and documents were unchanged. After `touch`, verify exit 0
  (719 + 250, 14 + 130 with 9 skipped) and intent coverage no gaps, S1.E1/E2 at acceptance and domain
  level — as predicted.

## 7. Review summary (step 13, Fagan inspection)

| Inc | Inspectors (model) | Major | Minor | Questions | Reworked / corrected | Rejected | Deferred | Re-inspection |
|---|---|---|---|---|---|---|---|---|
| 0 | 1, architecture (Sonnet) | 1 | 7 | 5 | D-01 (test-first), D-02, D-06 | D-08 (stable v3 message id, ADR0015) | D-03, D-04, D-05, D-07 (D-07 resolved with SEC-02) | Fable: D-01, D-06 fixed; D-02 partial → R-01 fixed test-first; R-02 deferred |
| 1 | 2, domain + architecture (Sonnet) | 3 | 15 | 5 | 10 (A-1 traceparent V6, A-2, A-3, D-1, D-3, D-4, A-5, A-8, A-9, A-12) | 5 (D-5, D-6, A-7, A-10, A-11) | 3 (D-2 with Q-D1, A-4 log line, A-6) | Fable: 11 fixed, A-9 partial; new N-1 major + 4 minor; N-1, N-5, N-6 reworked |
| 2 | 2, domain + architecture (Sonnet) | 2 | 8 | 5 | 7 (D-1, A-1, D-3, D-4, A-2, A-4 reworked; D-2 document) | 0 | 3 (A-3, A-5, A-6) | Sonnet: no new major; R-1 reworked, R-2 rejected |
| 3 | 2, domain + architecture (Sonnet), merged | 1 | 6 | 10 | 4 (M-1 document correction; m-2, m-3, m-4 reworked) | 3 (m-5, m-6, m-7) | 0 | Sonnet: R-1, R-2 reworked |
| 4 | 2, domain + architecture (Sonnet), merged | 2 | 9 | 13 | 10 (M-1 SEC-18 on `previousNotes`, step 11 test-first; M-2 INV-33 document; m-3…m-10) | 1 (m-11: `[]` is the approved inc 1 behavior) | 0 | Sonnet: R-1 minor (document) |

Each increment also had a reverse check before or after the inspection (inc 0: 19 drifts; inc 1: 8 + 8;
inc 2: 11 at step 12; inc 3: 12 at step 12 + 3 scoped; inc 4: 15 at step 12 + 12 scoped); every drift
ended as a document correction, a test-first defect fix or a planned item. Majors were never left open.

## 8. Security summary (step 14, OWASP API Top 10:2023 + Top 10:2025)

Reviewer and re-tester: separate agents (Fable), reviewer mode; 20/20 categories with a verdict in every increment.

| Inc | Findings (id · severity · category) | Fixed (test-first) | Accepted | Deferred | Re-test |
|---|---|---|---|---|---|
| 0 | SEC-01 high API4; SEC-02 medium API5; SEC-03 medium API2; SEC-04 medium A06/API8; SEC-05 medium API8; SEC-06 medium A09; SEC-07 medium API10; SEC-08 low API10; SEC-09 low A10; SEC-10 low API8; SEC-11 low A03; re-test: SEC-12 low A10, SEC-13 low API8 | 01–05, 07–10, 12, 13 (SEC-09 partial at re-test, completed) | — | SEC-06 → inc 1; SEC-11 → checkpoint (SHA-pinned actions, Boot patch) | ≈ 200 HTTP, 13 AMQP |
| 1 | SEC-14 medium API4; SEC-06 medium A09 (carried); SEC-15 low API9; SEC-16 low API8; SEC-17 low A07; SEC-18 low A06; re-test: SEC-19 low A09 | SEC-06, 14, 15, 16, 19 | SEC-17 (ADR0012 addition, owner Annegret Junker) | SEC-18 → inc 4 | 161 HTTP, 10 AMQP, all fixed |
| 2 | SEC-20 high API4; SEC-21 medium A08; SEC-22 low API10; SEC-23 low A03 | SEC-20, 21, 22 (amount ≤ 10,000, 3 decimals; OpenAPI 1.0.16, AsyncAPI 1.0.12; gate exception) | — | SEC-23 (hashes/locks, load tests outside the scan) | 52 HTTP, 10 AMQP, no new finding |
| 3 | SEC-24 medium API4 (picture/image links unbounded) | SEC-24 (≤ 2048 characters, PictureLinkTooLong; OpenAPI 1.0.19, AsyncAPI 1.0.15) | — | — | 37 HTTP, 5 AMQP, no new finding |
| 4 | SEC-25 medium API4 (budget unbounded); SEC-26 low API1 (writes reveal existence); re-test: SEC-27 low A09 (unreadable writes unlogged); SEC-18 resolved end to end (71 probes) | SEC-25, 26, 27, SEC-18 | SEC-17 unchanged | SEC-23 unchanged | 78 probes, 0 AMQP |

Totals over the run (each id once, incl. re-test findings): critical 0, high 2, medium 10, low 15. Open: SEC-23
(deferred, §11 item 18). Accepted risks: SEC-17 and the `#` bind on `grandma-avatar` (ADR0012).
Tools: Dependency-Check, SpotBugs + FindSecBugs (SECURITY at Medium), Schemathesis, gitleaks, oasdiff; ZAP not set up.

## 9. Quality summary

| Result | Scenarios |
|---|---|
| Met | QS-01, QS-02, QS-05 (test containers), QS-07, QS-09, QS-15, QS-16; QS-14 metrics and correlation |
| Met, indicative | QS-03 (local and CI load), QS-04 (Testcontainers), QS-08 (p95 0.89 s), QS-10, QS-11 |
| Open verification (owner operations) | QS-03 in production, QS-06 (availability, RTO 1 h, RPO 5 min), QS-14 alert routing |
| Not verified (no slice) | QS-12 (erasure on Cook deregistered), QS-13 (audit trail) → later run |

Known risk: OutboxBacklogMetricIT failed in 2 of ~11 full runs on PR #10 (cause not confirmed; diagnostics in the test).

## 10. Delivery summary

| Inc | PRs | CI | Merge |
|---|---|---|---|
| design | #1 | — | merged 2026-10-31 by the user |
| 0 | #2; #3 (NVD cache, Tomcat/pgjdbc/Log4j patches, DPoP refused) | #2 verify green, Dependency-Check red (NVD secret missing); #3 all checks green | both merged 2026-11-02 |
| 1 | #4 (steps 6–12), #5 (step 13), #6 (step 14) | green on #6 (verify, Schemathesis, Dependency-Check, SpotBugs + FindSecBugs) | merged 2026-11-08 |
| 2 | #7 (steps 6–11), #8 (step 12), #9 (steps 13–14) | all green on #8 and #9 (verify ×2, schemathesis, gatling, spec-diff, Dependency-Check, SpotBugs) | merged 2026-11-12 (e9fcdf0) |
| 3 | #10 | all green (verify ×2 after a runner Maven-download re-run; schemathesis after step 9 r2; gatling, spec-diff, Dependency-Check, SpotBugs) | merged 2026-11-26 (b305dd1) |
| 4 | #11 at 21a55af | all green (verify ×2, schemathesis, gatling, spec-diff, Dependency-Check, SpotBugs) after two CI-only fixes: Hypothesis pin 6.170.17 (cf3a7c6), `spring.test.context.cache.pause=never` (21a55af) | merged 2026-12-12 (266f2b6, at cba1fd3) |
| step 15 | #12 (the four step 15 commits, plus CI: Maven of the wrapper cached, its download retried with backoff and HTTP status) | all green at 660ef83 after re-runs of runner Maven-download failures (Dependency-Check, verify on push, gatling plugin metadata) | merged 2026-12-13 (b339467) |

Definition of Done: met in every increment, with one waiver recorded at inc 0 (2026-11-02, user):
"all hooks pass" — the pre-commit hooks stay uninstalled by the user's choice; the same checks run in
`verify` and CI. The waiver stands for the whole run.

## 11. Later-run backlog

Planned list closed in step 15 (user 2026-12-12): every open item handed on to a later run, accepted as known gaps.

| # | Item | Origin | Kind | Owner | Why open |
|---|---|---|---|---|---|
| 1 | INV-28 premium end closes an open meal-plan request (@planned 01a R3.E3); Cook Profile contract | inc 4 gate | feature | later run step 1/4 | waits for the Cook Profile contract; confirmed 2026-12-14 (user): no profile manager yet, premium stays the token claim (ADR0012), premium-end events come with the profile manager |
| 2 | INV-30 Chef availability/time zone; `nextChef` (501, O-15); meal plan to any UUID (O-13); @planned 01a R5.E1–E2, 01b R7.E4–E5, 01c R8.E3–E5; no active Menu time-out scenario | inc 4 | feature | later run step 1 | no Chef calendar contract; partly done 2026-12-14 (user): active scenario for the Menu time-out (R8.E3 time-out part; "Ana suggested" stays planned), OpenAPI 1.0.24 says nextChef is planned and answered 501 (O-15); the rest waits for a Chef directory |
| 3 | @planned 01b R6.E2 (review option is the client's); R6.E1 asserts `reviewOf`, not Marco as recipient | inc 4 | open question / test hygiene | step 3 | done 2026-12-15 (user): R6.E2 stays planned as the client's, step 3 r37 (the service does not check `reviewOf`); R6.E1 now asserts Marco as the only Chef asked |
| 4 | QS-12 (Cook deregistered, erasure) and QS-13 (audit trail) — no slice | inc 1–2 | feature | later run step 1 | confirmed planned 2026-12-15 (user): QS-12 waits for the Cook Profile's "Cook deregistered" (L7, as #1); QS-13 stays a known gap without slice, ADR or example — later run steps 1, 3 and 5 |
| 5 | O-9 blank Occasion texts; O-10 guests/servings bounds; a Cook addressing a meal plan to themself; O-12 second Menu before a rejection | inc 4 | open question | step 3 | done 2026-12-15 (user): step 3 r38 — Occasion name/tastes when given and each dietary need non-blank (INV-40), guests and servings 1..100 (INV-27, INV-32), asking oneself 403 OWN_REQUEST (INV-36), one pending Menu per Chef 409 (INV-34); OpenAPI 1.0.25, AsyncAPI 1.0.20 |
| 6 | Text normalisation: O-1/INV-15 and O-8/INV-40 accept NBSP/zero-width; PostgreSQL `trim` vs Java `strip()` | inc 2–4 | open question → defect risk | user, then test-first | done 2026-12-16 (user 2026-12-15): step 3 r39 — blank = Unicode spaces (NBSP included) and zero-width/word joiner/BOM for INV-40, INV-11, INV-12, INV-06 and D-3; INV-15 S3 strips the same outer blanks in the domain and the read side's SQL (one class, `Text.BLANK_CHARACTER`); OpenAPI 1.0.26, AsyncAPI 1.0.21 (pattern without `\s`); `oasdiff-err-ignore.txt` empty. Not taken: PostgreSQL `lower` vs Java `toLowerCase(ROOT)` on special letters |
| 7 | O-11 HelpRequestCreated broadcasts the Occasion (dietary needs); O-4 picture links unresolved; Notification message types | inc 3–4 | open question | step 5 + Notification context | deferred 2026-12-17 (user): waits for a Notification contract; until then HelpRequestCreated keeps carrying the Occasion (dietary needs) to every subscriber (O-11) and picture links stay unresolved (O-4) |
| 8 | Unbound send channel holds later messages; relay ERROR flood (O-14) | inc 1–4 | defect risk / ops | step 5 (ADR0015) or operations | done 2026-12-18 (user): an unroutable publish counts as sent (published_at, last_error names the channel, not held back, replay by runbook); one WARN per row without stack trace, DEBUG after (ADR0015 addition, README) |
| 9 | Error contract gaps: NoHelpProviderChosen code; `provideHelp` 422 VALIDATION_FAILED unlisted; 7 unlisted codes; container problems P1–P3; Tomcat `Allow` on 405; transport-error titles | inc 0–2 | open question | step 4 | done 2026-12-18 (user 2026-12-17): VALIDATION_FAILED stays for domain 422s, said in `Problem.code`; 422 codes listed per operation; blank `ingredientName` and substitute names refused by the contract (400; step 3 r40, step 4 r39: OpenAPI 1.0.27, AsyncAPI 1.0.22, two QS-15 exception lines); one error table for Spring and the container (`ContainerProblems`: sentence titles, 406, 503 SERVICE_UNAVAILABLE, ERROR), container 405 `Allow` from the spec (ADR0019 addition). The original "7 unlisted codes" were never enumerated; recomputed |
| 10 | 400 from the generated DTO's bean validation has no detail | inc 4 step 9 | defect risk | step 9, test-first | done 2026-12-14 (test-first: ProblemDetailsAdviceTest T10a–T10c; detail "field: message", sorted, without the rejected value) |
| 11 | AnswerMessageMapper writes `images []` (house rule: absent) | inc 4 step 10 | defect | step 10, test-first | done 2026-12-13 (test-first: OutboxEventMapperTest T11a/T11b; OptionalArrays in adapter.out.persistence) |
| 12 | `readById` builds `new RecipeId(...)` unconditionally; mitigation recipe as Optional | inc 2–3 | defect risk | steps 6, 7, 11 | done 2026-12-14 (test-first: JdbcHelpRequestQueriesIT T12a, RecipeIdTest T12b; absent recipe stays null like chef — Optional not taken, user) |
| 13 | Wire/spec types: budget as Double on the wire, read side renders 100000.00 as 100000.0 (O-18); networknt `multipleOf` defect; closed enums; AsyncAPI 3.1.0 vs Modelina | inc 1–4 | open question / tooling | step 4 | done 2026-12-19 (user 2026-12-18): the read side keeps the cents (O-18 was the probe client; HelpRequestQueryIT pins 60.50 and 100000.00), the event's double accepted; `multipleOf` stays out (SpecNumbersTest); Grandma's messages with an unknown enum value or answer kind are ignored (ACK, INFO), not dead-lettered — the spec's tolerant-reader promise (ADR0015 addition); AsyncAPI stays 3.0.0 (see Accepted) |
| 14 | QS-15 major-version route with 6 months' deprecation; remove the INV-40 lines from `oasdiff-err-ignore.txt` with the next spec change; oasdiff R-1, R-2 | inc 2–4 | tooling | steps 4, 5, 12 | accepted 2026-12-19 (user, triage): no breaking change planned, so no major-version route yet; the QS-15 ignore lines leave with the next spec change as the standing rule says |
| 15 | Read-side cost: `listHelpRequests` ~5 queries per row; notes per request unbounded; per-Cook earlier-notes scan | inc 1–4 | defect risk QS-03/QS-11 | step 11 | done 2026-12-22 (user): measured first — 1+5n statements per page, all indexed; `limit=100` p95 244 ms missed QS-03 (200 ms), `limit=20` 46 ms; a page is now read with 6 statements (rows plus one per kind of child row, earlier notes per request through a lateral join, SEC-14 kept): p95 11 ms at 100, 8 ms at 20 (probe, test infrastructure). HelpRequestQueryIT T15a/T15b, JdbcHelpRequestQueriesIT T15c. Notes cap not taken: a request's own notes grow only by rejections |
| 16 | Poller limits: claim batch starvation; fake `findDueForTimeOut` order vs PostgreSQL | inc 0–1 | defect risk QS-09 | steps 7/8 | accepted 2026-12-19 (user, triage): starvation needs volumes we do not have; the fake's order is a test-only difference |
| 17 | Logging/tracing: framework 500s, personal data in 500 stack traces, Grandma consumer dead-letter line, reconnect noise, MDC items, retry logs full exception, consumer retry without backoff | inc 0–1 | defect risk QS-14 | steps 9/10 | done 2026-12-20 (user): the 500 handler and the Grandma consumer's retry WARN log types and stack frames of the cause chain, no messages; a looping cause chain logs each exception once (`MessageWithheld`, ProblemDetailsAdviceTest T17a/T17c, GrandmaHelpProvidedConsumerTest T17b; ADR0020 addition); the other points accepted |
| 18 | Security hardening: ZAP in CI; SEC-23 (load tests outside the scan; pip/npx without hashes/locks — one Hypothesis pin added at the inc 4 checkpoint); actions on Node 20; RFC 9728 metadata details; no maximum token lifetime; firewall 401 vs 400; OPTIONS on unknown path; 16 SpotBugs Medium; NVD download time | inc 0–2 | security / tooling | checkpoint / user | accepted 2026-12-19 (user, triage): CI and tooling polish, nothing severe in the OWASP reviews; token lifetime belongs to the identity provider |
| 19 | Jackson 3 migration partly done; json-schema-validator 1.5.9 | inc 0 | tooling | checkpoint | accepted 2026-12-19 (user, triage): finished when a library upgrade forces it |
| 20 | Unit tests for OpenApiUndeclaredHandlerRefusal, interceptor order, RequiredEnvironment; DatabaseSettingsTest `hasFailed()`; blank broker credentials | inc 0 | test hygiene | steps 9/12 | dropped 2026-12-19 (user, triage): the integration tests cover these classes |
| 21 | OutboxTimelinessIT and load simulation send version 1.0.15; shared step helpers; private fixtures; spec chef example id vs Marco; `mayRead` vs SQL `READABLE_BY_READER` drift test; INV-03, INV-21, INV-24 without domain test | inc 1–4 | test hygiene | step 12 | dropped 2026-12-19 (user, triage): INV-03, INV-21, INV-24 covered at application and acceptance level; the load simulation's version goes along with a later PR |
| 22 | Unexplained slow/flaky runs (455 s context start; > 10 min Maven run; RabbitMQ start timeouts; OutboxBacklogMetricIT 2/~11) | inc 1–4 | test hygiene | step 12 | done 2026-12-19 (user): cause outside the repo — three crash-looping containers of another project on the same Docker host (about 650 % CPU); `verify` 935 s with 6 failures and 8 errors in AcceptanceIT, 411 s all green with them stopped, 12 test containers in both runs; docs only (ADR0017 addition, README) |
| 23 | Optional refactors (one REST AnswerMapper; NOT_AUTHORIZED once; `absentWhenEmpty`; chef Optional in view; exception messages carry ids; unused 5-arg `Help.reconstitute`; …) | inc 0–4 | refactor | refactor agent | dropped 2026-12-19 (user, triage): cosmetic; an `end-refactor` pass if a final cleanup is wanted |
| 24 | Operations: dead-letter replay tool; outbox poller `LARDER_*` variables not in README; Hikari timeouts; QS-03 production, QS-06, QS-14 alert routing; manual security run on main | inc 0–1 | ops | operations | handed off 2026-12-19 (user, triage): operations decides; only the poller's `LARDER_*` variables in the README are ours and go along with a later PR |
| 25 | Upstream wording: graph R5.E2/R7 and Ex_EM01_R7_E6/R8_E5 differ; Recipe Catalog L3; Grandma Avatar names | inc 0–4 | open question | user / other owners | handed off 2026-12-19 (user, triage): other owners, nothing to build here |
| 26 | Noted only: O-16, O-17, O-20, O-21 | inc 4 | note | — | closed 2026-12-19 (user, triage): noted for information only |
| 27 | `load.yml` calls `gatling:test` by its prefix, which Maven resolves from plugin-group metadata on Maven Central; refused metadata failed the load job on PR #12 before any load ran. Call `io.gatling:gatling-maven-plugin:test` (version from `load-tests/pom.xml`), also in README and CLAUDE.md | PR #12 CI, 2026-12-13 | tooling (CI) | user / a later run | done 2026-12-13 (load.yml, README, CLAUDE.md; PR after #14) |
| 28 | `verify.yml` runs on `push` and `pull_request`, so every commit of a PR branch runs `verify` twice (twice the Maven Central downloads; the push run failed alone on PR #12). Limit `push` to `main` | PR #12 CI, 2026-12-13 | tooling (CI) | user / a later run | done 2026-12-13 (verify.yml, README, ADR0018 addition; PR after #14) |

Added in step 15 (code, comment-only): `// slice:` trace comments in domain event classes are narrower
than the traces (HelpRequested, HelpProvided without B1; HelpRequestTimedOut without US-CA-04,
US-CA-01) — refactor agent of a later step.

Accepted, not open: SEC-17 (ADR0012, owner Annegret Junker); `#` bind on `grandma-avatar` (ADR0012);
published amount as a double (user); the published budget as a double too (user 2026-12-18, #13: the
event says 60.5 for 60.50; the REST read side keeps the cents); no `multipleOf` in either spec while
networknt json-schema-validator 1.5.9 turns 1e400 into Infinity there (user 2026-12-18, #13: the
scale stays the domain's 422, SpecNumbersTest guards it); AsyncAPI 3.0.0, not 3.1.0, while Modelina
5.10.1 lists 3.0.0 as its newest version (user 2026-12-18, #13; one Spectral info line).

Resolved since planned: original scope → inc 0–4; V2 child rows; optional recipe in HelpRequestCreated;
GET scope rule; `LARDER_JWKS_URI`; consumer dead letter; rejection category NOT_REQUESTER; relay
retry/backoff/dead letter; publisher confirms; traceparent (V6); keyset paging and `previousNotes`
(ADR0016); NoBrokerFallbackIT; Schemathesis CI; SEC-06; SHA-pinned actions, Dependency-Check, SpotBugs;
Spring Boot 4.1.2; INV-01 Chef; 15-arg `reconstitute` retired; unknown `answerType` refused; ADR0021
poller; SEC-18 (inc 4); O-1 → INV-40; O-2 → r32; O-7 → INV-39; SEC-24 ignore lines removed;
PictureLinks; writes reveal existence → SEC-26.

## 12. Open questions by owning step

| Owner | Questions (backlog item) |
|---|---|
| Step 1 (later run) | INV-28 premium end with the Cook Profile contract (1); INV-30 Chef availability, time zone, `nextChef` (2); slices for QS-12 and QS-13 (4); Cook Assistance micro-UI |
| Step 3 | R6.E2 review option (3); O-9 blank Occasion texts, O-10 guest/serving bounds, meal plan to oneself, O-12 second Menu before a rejection (5); O-13 meal plan to any UUID (2); text normalisation NBSP/zero-width, `trim` vs `strip()` — user decision, then test-first (6) |
| Step 4 | error contract gaps: NoHelpProviderChosen code, 422 VALIDATION_FAILED on `provideHelp`, 7 unlisted codes, P1–P3, `Allow` on 405, transport-error titles (9); budget as Double (O-18), closed enums, AsyncAPI 3.1.0 vs Modelina (13); major-version route and the INV-40 oasdiff ignore lines (14) |
| Step 5 | O-11 Occasion broadcast in HelpRequestCreated (7); unbound send channel and relay ERROR flood, ADR0015 (8); QS-15 deprecation policy (14) |
| Other owners | Notification context: message types, O-4 picture links, INV-21's policy part (7); Grandma Avatar exchange/message names, Recipe Catalog L3, graph wording R5.E2/R7, Ex_EM01_R7_E6/R8_E5 (25); operations: QS-03 in production, QS-06, QS-14 alert routing, dead-letter replay, Hikari, manual security run (24); architecture owner: governance G1 (ADR0005 vs Micro-UIs, duplicate AP0005, AP0007 text) |
