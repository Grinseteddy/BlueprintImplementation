# Ingest report — implementation run of Cook Assistance (Cooking Assistance)

Graph: `Requirements/FullGraphWithImplementation.ttl` (copy of `FullGraphWithEventStormingDetailAndExampleMapping.ttl`, which was not changed).
Mode: **grow**. Ingested 2026-12-28 from the repository at `main` e7bc661. Views: `Requirements/FullGraphWithImplementation.views/index.md`.

## 1. How corroborated the graph is now

**796 of 1406 nodes rest on a single artifact** (before: 695 of 1092). Almost all of the 314 new nodes have one source, because each comes from one implementation document: scenarios from the feature files, backlog items and questions from the traceability report. Read everything below with that in mind. Before this ingest, the implementation run was a parallel record that the graph did not contain. Now the two are linked, but nothing here has been confirmed by a second, independent artifact.

## 2. What went in

Triples: 12,283 → 17,098 in the file (+4,815). The checker counts 12,663 → 17,478 because it adds the vocabulary. Nodes: 1,092 → 1,406. Artifacts: 70 → 81. Assertions: 92 → 126. Growth is additive: every original triple is still present (checked with rdflib; only blank-node identities differ between parses).

| Added | Count | Class / IRI pattern | Confidence |
|---|---|---|---|
| Artifacts (register) | 11 | `:Art_Impl_*` (traceability report, invariants, boards-slices, design brief, quality-scenarios.md, readiness, CHANGELOG, ledger, intent inventory inc 4, feature files) plus `:Art_QualityScenarios_CookAssistance` (from the step-5 Turtle, kept with its own date 2026-10-31) | — |
| Increments | 5 | `:Increment` `:Inc_0…4` (board, stories, slices, approval date, PRs, decisions shown working or found contradicted) | OnArtifact |
| Slices | 12 | `dkg:Slice` `:Slice_B3_S01…B1_S02` (command, event, aggregate, board, stories) | OnArtifact |
| Commands / events added by the slice plan | 3 + 3 | Accept help, Reject help, Time out help request; Help accepted, Help rejected, Help request timed out | Inferred |
| Split stories | 3 | `:Story_US_CA_01a/b/c` (`:splitFrom :Story_US_CA_01`; map rules re-assigned with `:ruleOf`) | Inferred |
| Examples added by the run | 15 | `:Ex_Impl_US_CA_0n_<R/S>_<E>` (S3.E1–E4, S1.E1–E3, US-CA-01 R1.E3–E5, R2.E4–E5, R4.E4, R7.E8, R8.E7) | Inferred |
| Example status | 106 | every `:Example`: `:implementationStatus` done (97) / planned (9, with `:plannedFor` later or client and a reason) | from inventory-inc4 |
| Invariants | 40 | `dkg:Rule` `:R_INV_01…40` (INV-21 also `dkg:Policy`), `:scopedTo :Con_HelpRequest` (INV-07, INV-24: `:Con_HelpRequest_RM`), status, slices, increment, examples covered | Inferred |
| Acceptance scenarios | 113 | `:AcceptanceScenario` `:Scn_*` (104 active, 9 planned), `:automates` example, `:tracesRule` INV, `:inSlice` | OnArtifact |
| Quality scenarios | 16 + 3 goals | `:QS_01…16`, `:QG_*` merged verbatim from `design/quality-scenarios.ttl`; added `:verificationResult`, `:resultDetail`, `:verifiedWith`, `dkg:dependsOn` → decisions | OnArtifact |
| Backlog items | 28 | `:BacklogItem` `:Backlog_01…28`: status, owner, resolution, `:recordedIn` decision | OnArtifact |
| Questions (§12) | 26 | `dkg:Question` `:Q_Run_*` with `:owner`, `:trackedAs` backlog item | OnArtifact |
| Known gaps | 6 | `:KnownGap` `:Gap_*` | OnArtifact |
| Contradiction assertions | 34 | 17 example-wording pairs plus 1 Help-aggregate pair (wording pairs share a map side where one example node serves several stories) | OnArtifact |

**Extensions.** dkg has no vocabulary for implementation results. The new terms are project-local, in the `:` namespace, and are declared at the top of the ingest block with `rdfs:isDefinedBy` the project ontology. This is the same pattern the Example Mapping ingest used. Classes: `:Increment`, `:AcceptanceScenario`, `:BacklogItem`, `:KnownGap`. There are 20 object properties (for example `:covers`, `:automates`, `:trackedAs`, `:settledIn`) and 17 datatype properties (for example `:implementationStatus`, `:owner`, `:verificationResult`). The step-5 Turtle file brought along `dkg:QualityScenario`, `dkg:QualityGoal`, `dkg:priority`, `dkg:stimulus` and similar terms. None of them is in `dkg.ttl`. They are declared here as they stand, in the dkg namespace, and are **candidates for the vocabulary**.

## 3. Merge ledger

| Label seen | Existing node | Decision | Evidence | What changes if wrong |
|---|---|---|---|---|
| US-CA-0n Rx.Ey (91 ids in invariants.md and the inventory) | `:Ex_EMnn_Rx_Ey` via `dkg:locator` | link (status, `:covers`, `:automates`), not a new node | exact id match through the map's own locators; shared cards follow the graph's merges (for example US-CA-02 R1.E2 = `:Ex_EM03_R1_E2`) | a scenario's example would point at the wrong card |
| US-CA-01 R1…R9 under 01a/b/c | `:R_EM01_R1…R9` | `:ruleOf` the split story, in addition to US-CA-01 | boards-slices.md §4 (split along the map's rules) | the split assignment |
| INV-01…35 "US-CA-0n Rk: …" | `:R_EMnn_Rk` | new `dkg:Rule` + `:derivedFrom`, **no merge** | the invariant restates the map rule with guards from the run; two nodes from two worlds | 35 duplicates if the room wants one rule node |
| INV-36 | `:R_ESD_CookCannotAnswerOwn` | `:derivedFrom` | the sheet cites the board sticky | — |
| Commands and events on the boards | `:Cmd_RequestHelp…`, `:Cmd_ProvideHelp`, `:Cmd_CancelHelpRequest`, `:Ev_HelpRequested`, `:Ev_HelpProvided`, `:Ev_HelpRequestCancelled` | mentioned by the slices | exact label | — |
| Accept help, Reject help, Time out help request, and their three events | none | **new** (Inferred) | not on any board; added by the slice plan | — |
| Model and board rules cited in the invariant sheet's Sources lines | `:R_H_*`, `:R_HR2_*`, `:R_ESD_*` | `dkg:mentions` from the INV | wording match with the sheet's quotes | — |
| QS-01…16, QG 1–3 | none in the graph (only in the step-5 Turtle) | merged verbatim, IRIs kept | — | — |
| Decisions | `:D_ADR0005…0021`, `:D_SADR0004`, `:D_SADR0008` | referenced only, not typed | fixed IRIs owned by the ADR graph | — |

## 4. What newly connects

- **Examples → implemented scenarios.** Each of the 106 Example nodes now has a status. 98 have an active acceptance scenario (`?s :automates ?e ; :scenarioState "active"`), including `:Ex_EM01_R8_E3`: its time-out part is active, and "Ana suggested" stays planned. The 9 planned ones carry their reason: INV-30 Chef calendar (6), INV-28 premium end / Cook Profile contract (1), the client (R6.E2), and R8.E3 itself.
- **Invariants → status.** 35 complete (INV-03, INV-24 without a domain test), 4 partial (INV-21 own part only, INV-28, INV-34, INV-35), 1 missing/planned (INV-30). Each one is linked to its map rule, its examples, its slices and the increment that built it.
- **Board → slice → increment → story.** You can now walk from each detail board (`:Art_ESDetail_*`) through its slices and increments to the stories. Example: `Q_ESD_AcceptNoCommand` ("Where is accepting an answer on the timeline?") now reaches slice B3-S04 and `:Cmd_AcceptHelp`.
- **Quality scenarios → decisions.** QS-01…16 now `dkg:dependsOn` 17 ADR/SADR IRIs. Example: QS-10 → ADR0010, ADR0015, ADR0021, SADR0008. The increments `:provesDecision` (inc 0: ADR0006–0008, 0010–0016) and `:contradictedDecision` (inc 0: ADR0009, 0018, 0019, all fixed). Results: met QS-01, 02, 05, 07, 09, 15, 16; met, indicative QS-03, 04, 08, 10, 11; open verification QS-03 (production), QS-06, QS-14 (alert routing); not verified QS-12, QS-13.
- **Questions → owners.** The 26 `:Q_Run_*` questions are owned by: Step 1 (4), Step 3 (7), Step 4 (5), Step 5 (3), Notification context (2), Grandma Avatar (1), Recipe Catalog (1), graph/Example Mapping owner (1), operations (1), architecture owner (1). 24 of them are tracked by a backlog item.
- **Graph questions the run settled by user decision.** `:settledIn` is set on Q_EM01_Q1, Q_EM01_Q2, Q_EM02_Q1, Q_EM03_Q1, Q_EM04_Q1, Q_EM_OccasionInHelpRequest, Q_EM_RejectVsCancelWords, Q_EM_PicturesPerType, Q_EM_PerProviderState, Q_ESD_CancelledStatus and Q_ESD_AcceptNoCommand. `:carriedInto` the design brief, still open: Q_HRClosedTransition, Q_HelpRequestStateNames, Q_ESD_CancelActor, Q_ESD_CookNotifiedWho. **None of these has a `dkg:answers` from a Decision**, so the patch view still lists them as open. Each is a candidate row for the ADR graph.
- **Backlog → decisions** (`:recordedIn`, the ADR additions): #1 → ADR0012, #8 and #13 → ADR0015, #9 → ADR0019, #14 → ADR0014, #17 → ADR0020, #22 → ADR0017, #28 → ADR0018.
- **Graph check together with the ADR graph.** On the union with `larder-adr-with-implementation.ttl` (snapshot 12:25), every decision IRI resolves.

## 5. What contradicts (both sides kept, `dkg:contradicts`)

- **Example wording, graph map vs implementation: 17 pairs.** Each pair has an `:As_MapWording_*` and an `:As_ImplWording_*` assertion.
  - The ones the backlog (#25) names:
    - US-CA-03 R5.E2: "Both asked, nothing accepted" vs "…Jonas answered, nothing accepted; Lena rejects Jonas's answer" (r7). Only US-CA-03's reading changed; the same node also serves US-CA-02 R4.E3, which is unchanged.
    - US-CA-03 R7.E1/E2: "closed" vs "cancelled".
    - `Ex_EM01_R7_E6` and `Ex_EM01_R8_E5`: "deadline Sun 21:00 / Sun 19:00, note…" vs "the request is cancelled — no time left" (r27).
  - Also found by the diff: US-CA-03 R1.E4, R2.E3, R3.E1 (r1/r2); US-CA-02 R1.E4, R4.E2, R5.E3 (r16/r17); US-CA-04 R1.E4 (r20), R4.E1 (r24), R7.E1 (r21), R8.E1 "closed" vs "cancelled" (r22), R9.E5 (r23).
  - `:Ex_EM02_R1_E4` is shared by US-CA-02 and US-CA-04, and each story reworded it differently.
- **Help: aggregate root vs entity.** The Help model and SADR0004 say aggregate root; design brief D1 makes it an entity inside Help Request (`:As_Impl_HelpEntityInHelpRequest`).
- **INV-36 vs `R_H_CookCanAnswerOwnExceptChef`** (D3), and **INV-32 vs `R_ESD_HelpMealPlanProviders`** ("Chef, community, or Grandma" vs Chef only, D2). These existing board/model conflicts now have an implementation side, but no Decision node.
- **Context name.** The implementation documents say "Cook Assistance". The code module, package, spec file names and both spec titles say "Cooking Assistance". The graph has prefLabel "Cook Assistance" and altLabel "Cooking Assistance". Recorded as two `dkg:spelling` nodes, not as a contradiction.
- **Context merge.** The ledger says the user confirmed on 2026-10-31 that "Cooking Help" is the same context. The graph still holds `:Ctx_CookingAssistance dkg:proposedSameAs :Ctx_CookingHelp` as pending. Recorded as `:As_Impl_CookingHelpSameContext`. Applying the merge is the graph owner's act.
- **The quality-scenarios Turtle uses `dkg:source` twice over:** for provenance (an IRI) and for the ATAM "source of stimulus" (a literal such as "developer"). Kept verbatim; this is a vocabulary clash to fix in the step-5 file.

## 6. What is orphaned

- **New orphans:** none. The checker's orphan count is unchanged at 9; those 9 are business-model-canvas leaves from earlier ingests.
- **Not reached by the implementation** (Cooking Assistance context, nothing from the run points at them):
  - the generic command `Cmd_RequestHelp`;
  - the canvas/contract rules `R_OnlyRequesterIsAllowedTo`, `R_OnlyInStatusOpen`, `R_OnlyProviderIsAllowedTo`, `R_ChefHelpOnlyForRequester`, `R_API_ChefHelpOnlyForRequester`, `R_API_DeleteHelpRequestOnlyOpen`, `R_H_SameStepInParallel`;
  - the board questions `Q_ESD_RecipeIntoMealPlanRequest`, `Q_ESD_CopyResidues`, `Q_ESD_FourBoardsOneProcess`.

  Each one is either a contract proposal from 1.0.0 that the run did not cite, or a question it never reported on.
- **API nodes (`Msg_API_CA_*`, 1.0.0) are not linked to slices.** The final specs (OpenAPI 1.0.27, AsyncAPI 1.0.22) were not re-ingested; see `:Gap_SpecsNotReingested`.

## 7. Open questions

- 26 `:Q_Run_*` questions from §12, listed under their owners in the views.
- Settlements to bring into the ADR graph as `dkg:answers`: see §4.
- Merges awaiting a decision: Cooking Help = Cooking Assistance (user-confirmed per the ledger); whether INV-08/16/25, INV-04/05 and INV-12/13 should stay separate rule nodes (the checker flags them as near-duplicates; the map has one card for each).
- Gaps: micro-UI not built; QS-12 and QS-13 have no slice; INV-30 not built; INV-21's policy part belongs to the Notification context; specs not re-ingested.

## 8. Interface coverage

Unchanged from the 2026-10-10 spec ingest: the 1.0.0 contracts are still the ones in the graph. A revision ingest of `docs/cooking-assistance/api/*.yaml` with `api_inventory.py` would bring 1.0.27 / 1.0.22 in. It is listed as a gap here and was not done in this ingest.

## 9. Validation

- rdflib 7.6: the file parses with 0 errors.
- `check_graph.py`: 60 errors.
  - 1 was already there: `Chan_App` has no `exposedBy`.
  - 59 are references to the decision IRIs that the ADR graph defines. On the union with the ADR graph only the old `Chan_App` error remains.
- Findings: 867 → 905. The new ones are the 19 contradictions above (17 wording + 2 rule) and 19 near-duplicates: INV texts that are shared on purpose, and scenario titles next to example labels.

## 10. Unsure

- **Backlog #9.** The caller's list of done items left out #9. §11 and the ledger record it as done on 2026-12-18 (error-contract gaps; OpenAPI 1.0.27). It is recorded as done.
- **Backlog states.** The other states match §11 and the ledger.
- **Example status after the run.** The intent inventory is the source, and it differs from the counts in the 2026-12-12 report. Both are kept, for example US-CA-01a 9/12 at the run's close and 13 active / 3 planned in the inventory.
- **Ownership of the step-5 quality-scenario terms.** Whether `dkg:QualityScenario` and the other dkg-namespace terms should move to the vocabulary or to the ADR graph is the vocabulary owner's call.
- **Confidence levels.** Using Inferred for INV rules and OnArtifact for statuses is my reading of the skill's rule for analyses.
