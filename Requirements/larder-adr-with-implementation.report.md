# ADR & Principles — Larder (grown with the Cook Assistance implementation run)

**Mode: grow.** The 17 ADRs written during the Cook Assistance implementation run — ADR0006–ADR0021 and SADR0008, every later *Addition* included (date and round on each consequence line) — and their index `README.md` (all in `docs/cooking-assistance/adr/`) went into `Requirements/larder-adr-with-implementation.ttl`, a copy of the seeded `larder-adr.ttl` (ADR0001–0005, SADR0001–0007, AP0001–AP0008). Existing IRIs reused; growth is additive. The only existing triples changed are the ontology's `rdfs:label` and `rdfs:comment`, which now mention this growth. Everything below comes from the graph and from `check_adr_graph.py` (findings in `larder-adr-with-implementation.findings.json`).

## 1. What went in

| Artifact | Kind | Notes |
|---|---|---|
| `:Art_ADR_ADR0006` … `:Art_ADR_ADR0021`, `:Art_ADR_SADR0008` | `dkg:ADRDocument` | full-form, Larder house shape (Decision / Context / Options considered / Consequences / Principles / Quality scenarios / Additions) |
| `:Art_ADRIndex_CookAssistance` | `dkg:Artifact` | `README.md`, the index of the 17 ADRs, with 2 defects |

**Growth:** 704 → 1549 triples (+845), with 79 new nodes: 18 artifacts, 17 decisions, 21 questions, 22 assertions (21 honors, 1 overrides) and 1 actor (`:Act_Cook`). There are 9 new `dkg:dependsOn` edges between decisions. The checker, with the vocabulary loaded, counts 1619 triples and **0 errors**.

**Principles:** no Principle node needed anything new. No ADR amends a principle, and the README restates none.

**Quality scenarios:** QS-01 … QS-16 have no class or property in `dkg` / `dkg-adr`. So no `:QS_nn` node was minted or referenced, and every Decision names the scenarios it serves in its `rdfs:comment`.

**Status vocabulary:** all 17 say `Adopted` (verbatim), the same word as ADR0001–0005 and the SADR log. ADR0021 adds a header line, *"Superseded in part on 2026-11-25"*, while keeping `Adopted`: the ADR revises itself in place, and no other decision supersedes it.

## 2. Principles Register

All 9 principles are testable (unchanged). The counts include both the seed's decisions and the run's.

| ID | Principle | Scope | Testable | Cited by | Honored by | Overridden by |
|---|---|---|---|---|---|---|
| AP0001 (AP0001) | Monolith before Microservices | deployment shape; 'the modules are modular regarding DDD principles' | true | ADR0001, ADR0002, ADR0006, ADR0007, ADR0009 | ADR0001, ADR0002, ADR0006, ADR0007, ADR0009 | — |
| AP0002 (AP0002) | Asynchronous Communication before Synchronous | between Bounded Contexts | true | ADR0003, ADR0015, ADR0021 | ADR0003, ADR0015, ADR0021 | — |
| AP0003 (AP0003) | Using DDD | functional architecture | true | ADR0006, ADR0008, SADR0008 | ADR0001, ADR0002, ADR0003, ADR0006, ADR0008, ADR0009, ADR0013, SADR0008 | — |
| AP0004 (AP0004) | Using Residuality | technical architecture | true | — | — | — |
| AP0005 (AP0005a) | Automatic Testing | — | true | ADR0006, ADR0011, ADR0014, ADR0017, ADR0018 | ADR0006, ADR0011, ADR0014, ADR0017, ADR0018 | — |
| AP0005 (AP0005b) | Micro-UIs | UIs of Bounded Contexts | true | — | — | ADR0005 |
| AP0006 (AP0006) | Synchronous communication for UIs | UI communication | true | ADR0004 | ADR0004, ADR0016 | — |
| AP0007 (AP0007) | Monitoring | — | true | ADR0020 | ADR0015, ADR0020 | — |
| AP0008 (AP0008) | Fine grained access rights | domain artifacts | true | ADR0004, ADR0012, ADR0013, ADR0019 | ADR0004, ADR0012, ADR0013, ADR0019 | ADR0016 |

Defects already on record: AP0005 is a duplicate ID, and AP0007's Implications line was copy-pasted. **The duplicate now spreads downstream:** five run ADRs (ADR0006, 0011, 0014, 0017, 0018) cite a bare `AP0005`. Each one was resolved to *Automatic Testing* from its content and flagged with `dkg:defect`.

## 3. Decision Ledger

| ID | Title | Status | Date | Format | Depends on | Answers |
|---|---|---|---|---|---|---|
| ADR0001 | Using Monolith | Adopted | 2026-09-10 | full-form | — | Q_DeploymentShape_ADR0001 |
| ADR0002 | Using One Database Instance | Adopted | 2026-09-10 | full-form | — | Q_DatabaseArrangement_ADR0002 |
| ADR0003 | Using Asynchronous Communication | Adopted | 2026-09-10 | full-form | — | Q_AssistanceBordersCommunication_ADR0003 |
| ADR0004 | Synchronous Communication per UI | Adopted | 2026-09-10 | full-form | — | Q_UICommunication_ADR0004 |
| ADR0005 | Orchestrator UI | Adopted | 2026-09-10 | full-form | — | Q_MicroUIComposition_ADR0005 |
| ADR0006 | Java 21, Spring Boot 3.5 and Maven | Adopted | 2026-10-31 | full-form | ADR0001 | Q_StackLanguageFrameworkBuild_ADR0006 |
| ADR0007 | Cook Assistance as a Maven module of the Larder monolith | Adopted | 2026-10-31 | full-form | ADR0001 | Q_ModuleHosting_ADR0007 |
| ADR0008 | Hexagonal package layout with architecture tests | Adopted | 2026-10-31 | full-form | — | Q_PackageLayout_ADR0008 |
| ADR0009 | PostgreSQL schema per module, Spring Data JDBC, Flyway | Adopted | 2026-10-31 | full-form | ADR0002, SADR0008 | Q_PersistenceStyle_ADR0009 |
| ADR0010 | Optimistic locking with one retry | Adopted | 2026-10-31 | full-form | — | Q_Concurrency_ADR0010 |
| ADR0011 | UUIDv7 typed IDs and an injected clock | Adopted | 2026-10-31 | full-form | — | Q_IdAndTimeSource_ADR0011 |
| ADR0012 | JWT resource server and per-module broker user | Adopted | 2026-10-31 | full-form | ADR0005 | Q_Authentication_ADR0012, Q_PremiumStatusSource_ADR0012 |
| ADR0013 | Authorization: scopes, resource checks, actor invariants | Adopted | 2026-10-31 | full-form | — | Q_Authorization_ADR0013, Q_ListAccess_ADR0016 |
| ADR0014 | Generated contract code | Adopted | 2026-10-31 | full-form | — | Q_CodeGenerators_ADR0014 |
| ADR0015 | Transactional outbox, ordered relay, idempotent consumer | Adopted | 2026-10-31 | full-form | ADR0003 | Q_OutboxDelivery_ADR0015, Q_RetryDlqReplay_ADR0015 |
| ADR0016 | Queries read the aggregate tables | Adopted | 2026-10-31 | full-form | — | Q_ListAccess_ADR0016, Q_PagingProjections_ADR0016, Q_QuerySide_ADR0016 |
| ADR0017 | Test infrastructure: fast and slow suites on real infrastructure | Adopted | 2026-10-31 | full-form | — | Q_TestInfrastructure_ADR0017 |
| ADR0018 | One build command, hooks and CI | Adopted | 2026-10-31 | full-form | — | Q_BuildHooksCI_ADR0018 |
| ADR0019 | Security baseline and review tools | Adopted | 2026-10-31 | full-form | ADR0005 | Q_SecurityBaseline_ADR0019 |
| ADR0020 | Observability with Micrometer Tracing and OpenTelemetry | Adopted | 2026-11-01 | full-form | — | Q_ObservabilityStack_ADR0020 |
| ADR0021 | Timeout scheduler polls due help requests with SKIP LOCKED | Adopted | 2026-11-03 | full-form | ADR0010, ADR0015 | Q_TimeoutScheduler_ADR0021 |
| SADR0001 | Chef needs to be accessed exclusively | Adopted | 2026-09-07 | small-log | — | Q_HelpRequestAddressedToWhom_SADR0001 |
| SADR0002 | Meal Plan | Superseded | 2026-09-08 | small-log | — | Q_MealPlanCorresponds_SADR0002 |
| SADR0003 | Menu | Adopted | 2026-09-09 | small-log | — | Q_MealPlanCorresponds_SADR0002, Q_MealPlanCorresponds_SADR0003 |
| SADR0004 | Help | Adopted | 2026-09-11 | small-log | — | Q_HelpSameTerm_SADR0004 |
| SADR0005 | Visual Glossary with Legend | Adopted | 2026-09-11 | small-log | — | Q_GlossaryLegend_SADR0005 |
| SADR0006 | Brainstorming with Legend | Adopted | 2026-09-11 | small-log | — | Q_BrainstormLegend_SADR0006 |
| SADR0007 | Capability Map with Legend | Adopted | 2026-09-11 | small-log | — | Q_CapabilityMapLegend_SADR0007 |
| SADR0008 | Help is part of the Help Request aggregate | Adopted | 2026-10-31 | full-form | — | Q_HelpAggregateBoundary_SADR0008 |


**Deduplication:** SADR0008 carries the small-log ID series, but it is a full-form file and not a row of `SadrsLarder.md`. No run ADR duplicates a seed decision.

**Supersession and same-question checks against ADR0001–0005 and SADR0001–0007:**

- No `dkg:supersedes` edges. Each run ADR refines a seed ADR and does not re-answer its question. That is why the refinements are `dkg:dependsOn` edges and not `dkg:answers` into the old questions; `dkg:answers` would have produced false "conflicting active" findings:
  - ADR0006 and ADR0007 build on ADR0001.
  - ADR0009 builds on ADR0002.
  - ADR0015 builds on ADR0003.
  - ADR0012 and ADR0019 build on ADR0005.
- SADR0008 *amends* SADR0004 (aggregate boundary vs. naming; *"`HelpProvided` keeps its name"*). This is no supersession, and both decisions stay Adopted.
- **Seed defects the run settles:**
  - ADR0007 reads ADR0001 as *"the Bounded Contexts modules of one monolith"*, which confirms the modular-monolith reading.
  - ADR0009 reads ADR0002 as *"one database instance with a schema and user per Bounded Context"* (*"honors option 1"*), which settles the ambiguous Decision line.

## 4. Compliance Matrix

Checker `--matrix` output, verbatim. Silent and not-applicable pairs emit nothing.

| Decision | Honors | Overrides | Cites |
|---|---|---|---|
| D_ADR0001 | Prin_AP0001_MonolithBeforeMicroservices (explicit), Prin_AP0003_UsingDDD (incidental) | — | Prin_AP0001_MonolithBeforeMicroservices |
| D_ADR0002 | Prin_AP0001_MonolithBeforeMicroservices (explicit), Prin_AP0003_UsingDDD (incidental) | — | Prin_AP0001_MonolithBeforeMicroservices |
| D_ADR0003 | Prin_AP0003_UsingDDD (incidental), Prin_AP0002_AsyncBetweenContexts (explicit) | — | Prin_AP0002_AsyncBetweenContexts |
| D_ADR0004 | Prin_AP0006_SyncForUIs (explicit), Prin_AP0008_FineGrainedAccessRights (by-elimination) | — | Prin_AP0008_FineGrainedAccessRights, Prin_AP0006_SyncForUIs |
| D_ADR0005 | — | Prin_AP0005b_MicroUIs (UNACKNOWLEDGED) | — |
| D_ADR0006 | Prin_AP0001_MonolithBeforeMicroservices (explicit), Prin_AP0003_UsingDDD (explicit), Prin_AP0005a_AutomaticTesting (explicit) | — | Prin_AP0005a_AutomaticTesting, Prin_AP0001_MonolithBeforeMicroservices, Prin_AP0003_UsingDDD |
| D_ADR0007 | Prin_AP0001_MonolithBeforeMicroservices (explicit) | — | Prin_AP0001_MonolithBeforeMicroservices |
| D_ADR0008 | Prin_AP0003_UsingDDD (explicit) | — | Prin_AP0003_UsingDDD |
| D_ADR0009 | Prin_AP0001_MonolithBeforeMicroservices (explicit), Prin_AP0003_UsingDDD (incidental) | — | Prin_AP0001_MonolithBeforeMicroservices |
| D_ADR0010 | — | — | — |
| D_ADR0011 | Prin_AP0005a_AutomaticTesting (explicit) | — | Prin_AP0005a_AutomaticTesting |
| D_ADR0012 | Prin_AP0008_FineGrainedAccessRights (explicit) | — | Prin_AP0008_FineGrainedAccessRights |
| D_ADR0013 | Prin_AP0003_UsingDDD (incidental), Prin_AP0008_FineGrainedAccessRights (explicit) | — | Prin_AP0008_FineGrainedAccessRights |
| D_ADR0014 | Prin_AP0005a_AutomaticTesting (explicit) | — | Prin_AP0005a_AutomaticTesting |
| D_ADR0015 | Prin_AP0002_AsyncBetweenContexts (explicit), Prin_AP0007_Monitoring (incidental) | — | Prin_AP0002_AsyncBetweenContexts |
| D_ADR0016 | Prin_AP0006_SyncForUIs (incidental) | Prin_AP0008_FineGrainedAccessRights (UNACKNOWLEDGED) | — |
| D_ADR0017 | Prin_AP0005a_AutomaticTesting (explicit) | — | Prin_AP0005a_AutomaticTesting |
| D_ADR0018 | Prin_AP0005a_AutomaticTesting (explicit) | — | Prin_AP0005a_AutomaticTesting |
| D_ADR0019 | Prin_AP0008_FineGrainedAccessRights (explicit) | — | Prin_AP0008_FineGrainedAccessRights |
| D_ADR0020 | Prin_AP0007_Monitoring (explicit) | — | Prin_AP0007_Monitoring |
| D_ADR0021 | Prin_AP0002_AsyncBetweenContexts (explicit) | — | Prin_AP0002_AsyncBetweenContexts |
| D_SADR0001 | — | — | — |
| D_SADR0002 | — | — | — |
| D_SADR0003 | — | — | — |
| D_SADR0004 | — | — | — |
| D_SADR0005 | — | — | — |
| D_SADR0006 | — | — | — |
| D_SADR0007 | — | — | — |
| D_SADR0008 | Prin_AP0003_UsingDDD (explicit) | — | Prin_AP0003_UsingDDD |

## 5. Conflicts, in full

**ADR0005 → AP0005b Micro-UIs — unacknowledged (seed finding, still standing).** This ingest has not changed it. Two run ADRs now **depend on ADR0005's AppShell**:

- ADR0012: *"Callers are cooks, chefs and community members through the AppShell (ADR0005)"*
- ADR0019: *"Rate limiting is left to the AppShell or gateway"*

The run logged the issue as governance item G1, *"for the architecture owner, not this run (backend only)"* (`decision-questions.md`). The ADRs themselves never acknowledge it.

**ADR0016 → AP0008 Fine grained access rights — UNACKNOWLEDGED (new).**
> Principle: "Domain artifacts are controlled by a fine-grained access control." (rationale: "…respect the personal and author rights of our users.")
> ADR0016, Addition 2026-11-04 (L6): "List access as for single reads. Any caller with `help:read` may list, with or without the `requester` filter (providers look for open requests). The privacy of listing another Cook's requests is a question for the security review."

This is a scope-only rule over every Cook's requests. The ADR flags privacy as open but does not name AP0008 and gives no reason to accept the risk. ADR0013's SEC-18 Addition repaired the rule 23 days later (2026-11-27): *"reads without an actor (SEC-18 …) let every `help:read` holder, chefs included, read every Cook's requests with their texts, notes and catastrophe pictures — personal data by nature"*, and *"The lists are filtered the same way"*. **ADR0016's text was never amended**, so a reader of ADR0016 alone still gets the coarse rule. The README's *"None overrides a principle"* does not hold for this text.

**Acknowledged exceptions:** none. ADR0012's *"Accepted risk: no maximum token lifetime"* (SEC-17) is an acknowledged risk, but it does not cut against a principle's statement.

## 6. Governance gaps

- **Active decisions answering one question two ways:** `:Q_ListAccess_ADR0016` is answered by ADR0016 (*"Any caller with help:read may list"*) and by ADR0013 (*"return only what the reader may read"*). Both are Adopted. In substance it is an unmarked partial supersession (the later ADR0013 Addition wins). It can be fixed with a pointer from ADR0016 to ADR0013, or with a "superseded in part" line in ADR0016.
- **Stale cross-references (source defects):**
  - ADR0014 still says `useSpringBoot3`, while ADR0006's Addition (2026-11-02) says `useSpringBoot4`, which matches the POM.
  - ADR0017 still says *"JUnit 5"*, while ADR0006's Addition says *"JUnit 6"*.
  - The README heading says *"adopted 2026-10-31"*, but ADR0020 was Adopted 2026-11-01 and ADR0021 2026-11-03.
  - Five ADRs cite the ambiguous `AP0005`.
- **Dead letter:** AP0004 Residuality, still. No run ADR records a stressor list or residue. Fault injection for QS-04 and QS-05 uses ATAM-style named faults, not a Residuality analysis.
- **Never cited:** AP0005b Micro-UIs. The run is backend only, so the principle is not engaged by any run ADR (no triple).
- **Decisions citing no principle:** ADR0010 (*"Principles —"*, engages none) and ADR0016 (*"Principles —"*, yet it honors AP0006 incidentally and overrides AP0008). These add to the seed's ADR0005 and SADR0001–0007.
- **Thin citations:**
  - ADR0021 cites AP0002 (scoped "between Bounded Contexts"). The poller itself sits inside the module; only *"saves it with its outbox row"* is in scope.
  - ADR0019 cites AP0008, but serves its rationale (no personal data in logs) more than its statement.
- **AP0002 vs synchronous calls:** no run ADR introduces a synchronous call between contexts. L1 chose a token claim, avoiding both the sync call and the event replica. L2 (Chef calendars), L3 (Recipe Catalog validation), L7 (Cook deregistered) and L9 (load and fault tools) were settled or deferred **without an ADR** (implementation log), so the graph has no decision for them.
- **Outside the ADRs, not in the graph:** ADR0018 decides *"`pre-commit` hooks for Spotless check, gitleaks and commitlint"*. The implementation log records them as *"not installed into .git/hooks (user's choice)"*, and the ADR does not say so.

## 7. What newly connects

- **AP0007 Monitoring** was a dead letter in the seed. It is now cited and honored by ADR0020 (explicit) and honored by ADR0015 (incidental, backlog metrics). This is the first time it has been invoked, despite its copy-paste defect.
- **AP0005a Automatic Testing** goes from 0 to 5 citing decisions (ADR0006, 0011, 0014, 0017, 0018). The ambiguous ID still forces a content reading every time.
- **AP0008** gains 3 explicit honors (ADR0012, 0013, 0019) and its first override (ADR0016).
- **Seed decisions now have dependents:**
  - ADR0001 → ADR0006, ADR0007
  - ADR0002 → ADR0009
  - ADR0003 → ADR0015
  - ADR0005 → ADR0012, ADR0019
  - ADR0010 and ADR0015 → ADR0021
  - SADR0008 → ADR0009
- **`dkg:answers` into questions the graph already held: none.** `:Q_OrchestratorAggregationReadsWhat` stays open. ADR0016 says how Cook Assistance answers its own GETs, and ADR0012 says the AppShell calls it, but neither says what the orchestrator aggregates. `:Q_ModulesOnlyInADR0005` also stays open: the L1 premium source is a token claim, and Paywall's status is never settled.
- **Decisions answering nothing the graph had raised:** all 17. Their questions were raised in the run's `decision-questions.md` (step 5 #1–#15 and L1, L4, L5, L6, L8), an artifact this graph does not hold. The 21 minted questions are sourced to the ADRs, with their step-5 tag in comments. If that artifact is ingested later, `dkg:proposedSameAs` should join them.
- **Raised and answered:** ADR0016 raises `:Q_ListAccess_ADR0016`, and ADR0013 answers it (see §6).
