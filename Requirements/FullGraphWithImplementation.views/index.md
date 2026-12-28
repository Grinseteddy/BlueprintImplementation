# Larder — domain knowledge graph

## Register

| Artifact | Type | Ingested | Nodes | Note |
|---|---|---|---|---|
| Cook Profile API — OpenAPI 3.1, version 1.0.0 (cook-profile.openapi.yaml) |  | 2026-10-10 | 6 | OpenAPI draft from the Cook Profile canvas and Cook model. Claims canvas paths /cooks and /cook/{cookId}, a DELETE parameter labelled 'recipe Id' and a PATCH response 'changed recipient' — none of wh… |
| Visual Glossary — help, thanks and pictures (image 4) | VisualGlossary | 2026-10-10 | 43 | 15 terms, all yellow, no legend, no colour groups (so no contexts). Cardinalities drawn at the arrow head only. Three is-a edges to Help Request. 'Com munity' box breaks the word without a hyphen. |
| Meal preparation model — aggregate, entity and value objects (image 2) | VisualGlossary | 2026-10-10 | 15 | Aggregate Meal preparation: contains preparation Id 1, refers to recipe 1, contains current step 1 (entity); current step → howToStep Id and → sequence Number, both arrows without verb or cardinality… |
| Statement in session — Annegret Junker, 2026-10-10 18:31 |  | 2026-10-10 | 1 | Verbatim: 'Meal preparation model belongs to Meal Preparation'. Places the Meal preparation model in the Meal Preparation bounded context. |
| Larder EventStorming board (attached image) | EventStormingBoard | 2026-10-10 | 68 | 21 event stickies (18 distinct events; Help requested, Help provided and Pictures taken drawn twice). 12 bubbles naming 7 contexts (Meal Planning, Cooking Assistance, Meal Preparation, Media, Cooking… |
| Visual Glossary v2 — meals, menus and help providers (attached image) | VisualGlossary | 2026-10-10 | 70 | revision of Visual Glossary — help, thanks and pictures (image 4). No legend. Blue+⊞: Dinner, Menu, Course. Green+⊞: Help provider, Chef, Help Meal plan, Menu proposal. Meal now pale grey. 10 terms a… |
| Larder capability map v2 (attached image) | CapabilityMap | 2026-10-10 | 39 | revision of Larder capability map (attached image). Same legend. 4 reclassifications (Famous chefs partner and Grandma / Grandpa AI up to core; Nutrition requirement management and Rating down to sup… |
| Statement in session — Annegret Junker, 2026-10-10 18:30 |  | 2026-10-10 | 1 | Verbatim: 'For Media model v1 it belongs to Media'. Places the Media model (v1) in the Media bounded context. |
| Notifications — API Product Canvas (async) v1.0.0 (image 1) |  | 2026-10-10 | 14 | API Product Canvas (Junker & Lazzaretti), async. RabbitMQ, event-driven architecture. Server: amqps://[credentials removed]@…larder.org — same user and password as the Cooking Assistance and Grandma … |
| Larder impact map v3 (attached image) | ImpactMap | 2026-10-10 | 49 | revision of Larder impact map v2 (attached image). Goal measure narrowed to paying members; 2 actors and 2 impacts reworded; 'Provide cooking support' gone; 2 actors, 8 impacts and 4 deliverables add… |
| Cooking Assistance — API Product Canvas (async) v1.0.0 (image 3) |  | 2026-10-10 | 15 | API Product Canvas (Junker & Lazzaretti), async. RabbitMQ, event-driven architecture. Server: amqps://[credentials removed]@…larder.org — the canvas shows a user and password in the URL; redacted her… |
| Meal Preparation — API Product Canvas (sync) v1.0.0 (image 3) |  | 2026-10-10 | 17 | API Product Canvas (Junker & Lazzaretti). https, RESTful; server https://larder.org/meal-preparation. 5 paths, 5 operations, 2 pink stickies (error conditions). 'meal prepartion' as written. |
| Consent Management API — OpenAPI 3.1, version 1.0.0 (consent-management.openapi… |  | 2026-10-10 | 3 | OpenAPI draft from the Consent Management canvas and Consent model. OAuth2 (consents:read/write, proposed), audience company-internal. subject query parameter required. POST takes subject + consentTe… |
| Notification model — aggregate and value objects (image 3) | VisualGlossary | 2026-10-10 | 21 | Aggregate Notification contains notification Id 1, Receiver 1..*, title 1, text 1, link 1, status 1 (values NEW, READ). 1 invariant on Receiver. Link example https://larder.org/cook-assistance/help-r… |
| Media model — aggregate and value objects (image 2) | VisualGlossary | 2026-10-10 | 20 | Aggregate Media contains media Id 1, media 1, links 0..*; links contains type 1 (values recipe, thanks, help Request, help) and url (no number). Pink: 'We will handle videos later'. media Id example … |
| Cook model v2 — aggregate and value objects (image 2) | VisualGlossary | 2026-10-10 | 22 | revision of Cook model — aggregate and value objects (image 2). Changes against v1, several marked with a black '!': name → family Name (example Doe), givenName → given Name (example Joe — examples s… |
| Larder context map v3 (image 1) |  | 2026-10-10 | 55 | revision of Larder context map v2 (attached image). Same contexts, stickies and patterns as v2. Changes: new synchronous arrow Sharing → Cooking Assistance 'GET Help'; the Sharing → Meal Preparation … |
| Larder capability map (attached image) | CapabilityMap | 2026-10-10 | 37 | 5 level-1 capabilities as chevrons (Onboarding, Cooking, Cooking Support, Sharing, Rating), 15 level-2 capabilities, each marked by colour+icon against a legend on the map: 5 core, 4 supporting, 6 ge… |
| Notifications — AsyncAPI 3.1, version 1.0.0 (notifications.asyncapi.yaml) |  | 2026-10-10 | 6 | AsyncAPI draft for the Notifications context 'of the Community Cooking platform'. Consumes HelpRequested (queue notifications.help-requested, messageType help.requested) and HelpProvided (queue notif… |
| Media model v2 — aggregate and value objects (image 6) | VisualGlossary | 2026-10-10 | 10 | revision of Media model — aggregate and value objects (image 2). Changes: links 0..* → 0..10 (two '!'); links now carries one example URL (https://larder.org/recipe-catalog/recipes/7cf09822-…) instea… |
| Cooking Assistance API — OpenAPI 3.1, version 1.0.0 (cooking-assistance.openapi… |  | 2026-10-10 | 5 | OpenAPI draft from the Cooking Assistance sync canvas and Help Request / Help models. Bearer auth, audience external-public. Request status derived from helps (none = OPEN, ≥1 = ANSWERED; deleting th… |
| Larder context map v2 (attached image) |  | 2026-10-10 | 53 | revision of Larder context map (attached image). Context map (dkg has no subclass for it). Same 10 contexts. HTTP verbs added as stickies (blue GET, green POST) on 10 sync arrows. 3 arrows reversed (… |
| Grandma Avatar — AsyncAPI 3.1, version 1.0.0 (grandma.asyncapi.yaml) |  | 2026-10-10 | 8 | AsyncAPI draft for the AI responder. Calls the upstream context 'Cook Assistance'. Consumes HelpRequested from queue cook-assistance.help-requested.grandma-avatar bound to exchange 'cook-assistance' … |
| Domain story D — cooking Competition (image 5) | DomainStory | 2026-10-10 | 34 | Sentence numbers 3 and 4 each used twice (8 numbered lines). 'wnat' and 'findes' kept as written. 4 (second) and 5 split into a/b. No lanes. No Help, no Grandma Avatar. |
| Help Request model — aggregate, value objects and invariants (image 3) | VisualGlossary | 2026-10-10 | 46 | Aggregate Help Request with 10 'contains' arrows (cardinalities drawn), 3 value sets drawn as 'is' arrows (type, preferred Provider, status), 12 invariant stickies (9 distinct texts, some split acros… |
| Larder context map (attached image) |  | 2026-10-10 | 57 | Context map (dkg has no subclass for it). 10 contexts, 14 arrows. Legend: dashed = asynchronous, solid = synchronous; whether arrows show call or data direction is not stated. Pattern boxes: OHS ×9, … |
| Larder capability map v3 (attached image) | CapabilityMap | 2026-10-10 | 26 | revision of Larder capability map v2 (attached image). Same legend. Meal Chooser core → supporting. Three renames in place, same class: 'AI proposals' → 'Proposals based on larder, etc.', 'Cooking su… |
| Notification model v2 — aggregate and value objects (image 7) | VisualGlossary | 2026-10-10 | 25 | revision of Notification model — aggregate and value objects (image 3). Changes ('!' on all new boxes): new audience Type (single, community) with pink 'Distribution list not yet to be implemented'; … |
| Domain story B — Community helps with Ingredients (image 2) | DomainStory | 2026-10-10 | 24 | 6 numbered sentences; 5 and 6 split into a/b. No lanes. 'Com-munity' written across two lines. |
| Cooking Assistance — AsyncAPI 3.1, version 1.0.0 (cooking-assistance.asyncapi.y… |  | 2026-10-10 | 10 | AsyncAPI draft from the Cooking Assistance async canvas and the Help Request / Help models. RabbitMQ amqps larder.org:5671, credentials via a user-password scheme, NOT in the URL. Exchange 'cooking-a… |
| Larder impact map (attached image) | ImpactMap | 2026-10-10 | 41 | Four columns GOAL / ACTORS / IMPACT / DELIVERABLES. 1 goal (no metric), 7 actors, 7 impacts, 12 deliverables. Actor→impact lines cross heavily; uncertain readings are reified with dkg:Implied. |
| Sharing — API Product Canvas (sync) v1.0.0 (image 1) |  | 2026-10-10 | 16 | API Product Canvas (Junker & Lazzaretti). Server https://larder.org/sharing; 'e.g. http' / 'e.g. RESTful oriented' read as unfilled template text. Contact: the canvas owner. 2 paths, 5 operations, 1 … |
| Consent Management — API Product Canvas (sync) v1.0.0 (image 1) |  | 2026-10-10 | 20 | API Product Canvas (Junker & Lazzaretti). 4 paths, 6 operations. Server https://larder.org/consent-management. 'Sync protocol: e.g. http' and 'Architecture pattern: e.g. RESTful oriented' read as unf… |
| Recipe model — aggregate, entities and value objects (image 1) | VisualGlossary | 2026-10-10 | 65 | Aggregate Recipe with 12 'contains' arrows (cardinalities drawn); entities ingredient (ingredientId, Name, Value, Unit) and howto Step (howToStep Id, sequence Number, description, illustration 0..1).… |
| Larder Business Model Canvas v2 (attached image) | BusinessModelCanvas | 2026-10-10 | 30 | revision of Larder Business Model Canvas (attached image). Key Partner 'Cooks' removed; four blue additions: Community (Customer Relationships), AI proposals and Planner (Value Propositions), Marketi… |
| Help model — aggregate, entities, value objects and invariants (image 3) | VisualGlossary | 2026-10-10 | 104 | Aggregate Help: help Id, refers to help request and help requester, answer title, help provider type (Chef / Grandma Avatar / Community), help provider 0..1, answer (entity) with answerType and oneOf… |
| Notifications — API Product Canvas (sync) v1.0.0 (image 2) |  | 2026-10-10 | 14 | API Product Canvas (Junker & Lazzaretti), synchronous side. Server https://larder.org/notifications. 'e.g. http' / 'e.g. RESTful oriented' read as template text. 3 paths, 4 operations, no invariants.… |
| Domain story A — Cook plans Dinner with Parents in Law, Chef helps (image 1) | DomainStory | 2026-10-10 | 28 | 6 numbered sentences; 5 and 6 split into a/b. No lanes. The only story with Chef and Parents in Law. |
| Help Request model v2 — aggregate, value objects and invariants (image 4) | VisualGlossary | 2026-10-10 | 45 | revision of Help Request model — aggregate, value objects and invariants (image 3). Same ten arrows and cardinalities as v1. Changes: status value Closed ('!'); 'At least one Help must answer it' → '… |
| Larder EventStorming board v2 (two photos) | EventStormingBoard | 2026-10-10 | 80 | revision of Larder EventStorming board (attached image). Same 21 event stickies in one left-to-right timeline of 10 lanes. Added: 14 purple state stickies (12 distinct). Renamed: Cooking Assistance a… |
| Statement in session — Annegret Junker, 2026-10-10 18:28 |  | 2026-10-10 | 1 | Verbatim: 'For aggregate design Meal Plan v1 it belongs to Meal Planning - please change the graph'. Places the Meal Plan model (v1) in the Meal Planning bounded context. |
| Cook Profile — API Product Canvas (sync) v1.0.0 (image 1) |  | 2026-10-10 | 22 | API Product Canvas (Junker & Lazzaretti). Sync https, RESTful (filled in, unlike the earlier canvases). Server https://larder.org/cook-profile. 2 paths, 5 operations, 1 purple invariant sticky, 1 pin… |
| Recipe Catalog — API Product Canvas (sync) v1.0.0 (image 2) |  | 2026-10-10 | 37 | API Product Canvas (Junker & Lazzaretti). https, RESTful; server https://larder.org/recipe-catalog. 8 paths, 17 operations; purple stickies 'Only owner can change' (PATCH ×3, PUT) and 'Only owner can… |
| Meal Planning — API Product Canvas (sync) v1.0.0 (image 1) |  | 2026-10-10 | 17 | API Product Canvas (Junker & Lazzaretti). https, RESTful; server https://larder.org/meal-planning. 2 paths, 5 operations, 4 purple stickies. Second core-function bullet empty. PATCH response reads 'L… |
| Meal Plan model — aggregate, entity and value objects (image 2) | VisualGlossary | 2026-10-10 | 31 | Aggregate Meal Plan; entity course (1..10) containing step and meal; meal (in course) refers recipe. Plan-level 'meal' has values breakfast, lunch, dinner, supper. 'meal' therefore names two differen… |
| Media — API Product Canvas (sync) v1.0.0 (image 1) |  | 2026-10-10 | 14 | API Product Canvas (Junker & Lazzaretti). https, RESTful; server https://larder.org/media. 2 paths, 4 operations, no invariants. Path says /images, parameter mediaId, responses 'media' and 'image'. |
| Larder Business Model Canvas (attached image) | BusinessModelCanvas | 2026-10-10 | 30 | All nine blocks filled; Value Propositions block headed 'Key propositions'. No connecting lines, so no servesSegment / deliveredVia / paidBy / supports edges. 'Cooks' appears twice (Key Partners and … |
| Recipe Catalog API — OpenAPI 3.1, version 1.0.0 (recipe-catalog.openapi.yaml) |  | 2026-10-10 | 7 | OpenAPI draft from the Recipe Catalog canvas and Recipe model. OAuth2 recipes:read/write, external-public. Diet enum VEGETARIAN/VEGAN/NORMAL; Meal BREAKFAST…SUPPER; Unit 13 values. Preparation time r… |
| Grandma Avatar — API Product Canvas (async) v1.0.0 (attached image) |  | 2026-10-10 | 12 | API Product Canvas (Junker & Lazzaretti), async. RabbitMQ, event-driven architecture. Server: amqps://[credentials removed]@…larder.org — the same user and password as on the Cooking Assistance canva… |
| Thanks model — aggregate, entity, value objects and invariants (image 2) | VisualGlossary | 2026-10-10 | 29 | Aggregate Thanks: contains thanks Id 1, given by giver 1, contains recipient 0..* (entity), thanks Text 1, pictures 1. recipient contains type 1 (values Grandma Avatar, Cook, Chef via 'is'), Chef nam… |
| Meal Planning API — OpenAPI 3.1, version 1.0.0 (meal-planning.openapi.yaml) |  | 2026-10-10 | 5 | OpenAPI draft from the Meal Planning canvas and Meal Plan model. OAuth2 (meal-plans:read/write), audience external-public. A plan is incomplete (draft) or complete by content — no status or completio… |
| Notifications API — OpenAPI 3.1, version 1.0.0 (notifications.openapi.yaml) |  | 2026-10-10 | 3 | OpenAPI draft derived from the Notifications sync canvas and Notification model. Server normalised to https://larder.org (canvas: https://larder.org/notifications). Provisional bearer auth, audience … |
| Cook model — aggregate and value objects (image 2) | VisualGlossary | 2026-10-10 | 22 | Aggregate Cook with 6 'contains' arrows (all 1) and a status value set (active, inActive, premium). Examples: cook Id f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074 (the same UUID as 'requester' and 'subject' … |
| Meal Plan model v2 — aggregate, entity and value objects (image 5) | VisualGlossary | 2026-10-10 | 29 | revision of Meal Plan model — aggregate, entity and value objects (image 2). Change: course contains 1 'meal' → course contains 1..* 'dish' ('!'), dish refers 1 recipe; new invariant 'Served in paral… |
| Domain story C — Grandma Avatar helps with a Meal Preparation Step (image 3) | DomainStory | 2026-10-10 | 24 | 6 numbered sentences; 5 and 6 split into a/b. No lanes. |
| Larder impact map v2 (attached image) | ImpactMap | 2026-10-10 | 39 | revision of Larder impact map (attached image). Goal reworded with a measure; all 7 impacts reworded as behaviour; goal and impact stickies recoloured blue (no legend). Actors, deliverables and branc… |
| Larder brainstorm — convergence mind map (BrainstormingConvergence.jpg) | Brainstorm | 2026-10-10 | 53 | Mind map photo: central 'Larder', 11 green cluster stickies, 38 leaf stickies (30 yellow, 8 blue). No dot votes. 0 illegible. Meaning of blue vs yellow not stated on the board. |
| Media API — OpenAPI 3.1, version 1.0.0 (media.openapi.yaml) |  | 2026-10-10 | 3 | OpenAPI draft from the Media canvas and Media model. OAuth2 media:read/write/admin. GET /images requires businessObjectId and businessObjectType (RECIPE, THANKS, HELP_REQUEST, HELP); matches link typ… |
| Domain story E — burnt Meal rescued with Grandma Avatar (image 6) | DomainStory | 2026-10-10 | 26 | 6 numbered sentences; 2, 5 and 6 split into a/b. No lanes. Sentence 6 writes 'Grandma', not 'Grandma Avatar'. 'Pictures' used for the burnt meal (2b, 3) and the rescued meal (5b, 6b) without qualific… |
| Meal Preparation API — OpenAPI 3.1, version 1.0.0 (meal-preparation.openapi.yam… |  | 2026-10-10 | 4 | OpenAPI draft from the Meal Preparation canvas and Meal preparation model. recipe is a UUID reference; currentStep holds only howToStepId and sequenceNumber ('instruction text and other step content … |
| Consent model — aggregate, entities and value objects (image 2) | VisualGlossary | 2026-10-10 | 18 | 8 terms, 7 'contains' arrows with drawn cardinalities, grey example stickies. Legend present; the invariant colour is defined but unused. givenAt/revokedAt example written '2026-09-2026-09-21T12:34+0… |
| Cooking Assistance — API Product Canvas (sync) v1.0.0 (image 2) |  | 2026-10-10 | 30 | API Product Canvas (Junker & Lazzaretti), synchronous side. 4 paths, 10 operations, 6 purple invariant stickies (4 distinct texts). Server https://larder.org/cooking-assistance. 'e.g. http' / 'e.g. R… |
| Example Map US-CA-01 — Help with Menu (attached image) |  | 2026-10-27 | 53 | Example Map (dkg has no subclass). 1 story, 9 rules, 30 examples, 2 question(s). Cast: Lena, premium Cook in Munich · Tom, free plan · Chefs Marco and Ana, Munich · Chef Sam, New York (CET−6). 'SEE Q… |
| Cooking Assistance — EventStorming detail board: help with a preparation step (… | EventStormingBoard | 2026-10-27 | 37 | Sibling of the meal-plan detail board. Recipe Catalog read model 'Recipe Preparation step' (unlabelled arrow). Rule sticky reads 'No Chef support for Preparation step preparation step' (doubled). Can… |
| Example Map US-CA-02 — Help with Ingredients (attached image) |  | 2026-10-27 | 43 | Example Map (dkg has no subclass). 1 story, 7 rules, 24 examples, 1 question(s). Cast: Lena, Cook · Tom, free plan · Jonas and Mia, Community · Grandma Avatar · Chef Marco.  |
| Cooking Assistance — EventStorming detail board: help with a catastrophe (image… | EventStormingBoard | 2026-10-27 | 39 | Sibling of the meal-plan detail board. Recipe → Help request Catastrophe arrow labelled 'can be provided not mandatory'. Provider row: Cook + Grandma Avatar, no Chef. Carries three stickies naming OT… |
| Example Map US-CA-03 — Help for Meal Preparation (attached image) |  | 2026-10-27 | 47 | Example Map (dkg has no subclass). 1 story, 8 rules, 21 examples, 1 question(s). Cast: Lena, Cook · Tom, free plan · Jonas and Mia, Community · Grandma Avatar · Chef Marco.  |
| Cooking Assistance — EventStorming detail board: help with a meal plan (EventSt… | EventStormingBoard | 2026-10-27 | 45 | Process-level board of one context. 4 events, 3 commands, 3 actors (Cook drawn twice), 1 external system, 2 business objects (one drawn twice), 3 read models (one drawn twice), 2 UI stickies, 11 lila… |
| Example Map US-CA-04 — Meal Preparation Catastrophe (attached image) |  | 2026-10-27 | 47 | Example Map (dkg has no subclass). 1 story, 9 rules, 21 examples, 1 question(s). Cast: Lena, Cook · Tom, free plan · Jonas and Mia, Community · Grandma Avatar · Chef Marco.  |
| Cooking Assistance — EventStorming detail board: help with ingredient substitut… | EventStormingBoard | 2026-10-27 | 36 | Sibling of the meal-plan detail board. Recipe Catalog read model 'Recipe Ingredient' (unlabelled arrow). Spells both 'Help request Ingredients' (row 1 business object) and 'Help request Ingredient' (… |
| Cook Assistance quality scenarios (blueprint step 5b) |  | 2026-10-31 | 19 | Merged into this graph 2026-12-28 from design/quality-scenarios.ttl; its own ingestedAt (2026-10-31) is the file’s and kept as written. |
| Cook Assistance traceability report (docs/cooking-assistance/traceability-repor… |  | 2026-12-28 | 179 | Closing report of the blueprint-service-implementation run, step 15, 2026-12-12; §11 backlog and §12 questions updated through 2026-12-22. Increments 0–4, story/example status, traceability matrix IN… |
| Cook Assistance acceptance features (larder-app/src/test/resources/features/US-… |  | 2026-12-28 | 129 | Six Gherkin feature files (US-CA-01a, 01b, 01c, 02, 03, 04); 113 scenarios, 9 tagged @planned; each tagged with board, slice, INV and example id. |
| Cook Assistance design-level boards, slices and slice plan (docs/cooking-assist… |  | 2026-12-28 | 22 | Blueprint step 1. Legend and transcription of boards B1–B4, slice tables, slice plan (12 slices, B3-S04…S06 added), user stories incl. the split US-CA-01a/b/c, walking skeleton, increments. |
| Cook Assistance intent inventory, increment 4 (docs/cooking-assistance/coverage… |  | 2026-12-28 | 112 | Cumulative intent inventory used by the intent-coverage gate: active and planned examples per story (planned: later / client), rules, operations, events. The current per-example status source. |
| Cook Assistance implementation ledger (docs/cooking-assistance/implementation-l… |  | 2026-12-28 | 41 | Run ledger: inputs, working mode, step-by-step outcomes per increment, later-run backlog decisions up to 2026-12-22. Records that the user confirmed 'Cooking Help' as the same context (2026-10-31). |
| Cook Assistance API changelog (docs/cooking-assistance/api/CHANGELOG.md) |  | 2026-12-28 | 0 | Spec revisions from 1.0.0 (2026-10-31) to OpenAPI 1.0.27 and AsyncAPI 1.0.22 (2026-12-17, backlog #9). The final specs themselves are NOT re-ingested here (no operations/messages); the graph's API no… |
| Cook Assistance quality scenarios (docs/cooking-assistance/design/quality-scena… |  | 2026-12-28 | 3 | Blueprint step 5b, 2026-10-31. Quality goals Maintainability > Reliability > Security; QS-01…QS-16 as an ATAM table. Its Turtle twin design/quality-scenarios.ttl (artifact :Art_QualityScenarios_CookA… |
| Cook Assistance detail design brief (docs/cooking-assistance/design/design-brie… |  | 2026-12-28 | 10 | Blueprint step 2. One aggregate Help Request with Help as an entity (D1); command handlers per slice; lifecycle Open/Answered/Closed/Cancelled; design decisions D1–D6 (local to the brief, not ADRs). |
| Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/de… |  | 2026-12-28 | 72 | Blueprint step 3. INV-01…INV-40 grouped board → story → rule → example, each Given/When/Then; aggregate Help Request for every rule unless marked policy or read model; revisions r1–r40 noted inline. … |
| Cook Assistance Example Mapping readiness (docs/cooking-assistance/example-mapp… |  | 2026-12-28 | 15 | Blueprint step 3 readiness per board B1–B4: rules, examples (incl. added ones), red cards and their answers, verdict ready. |

> **796 of 1406 nodes rest on a single artifact.** Read every lens with that in mind: a graph is only as corroborated as this line says it is.


## Lens — strategy

*What are we trying to change, in whom, and what would do it?*

```mermaid
flowchart RL
  Imp_Shopping["Shop easily ingredients and tools with discount"]
  Goal_Larder(["Larder - recipe sharing platform with min. 2,500 pa…"])
  Imp_Shopping -->|towardsGoal| Goal_Larder
  Imp_Community["Use of community shared recipes"]
  Imp_Community -->|towardsGoal| Goal_Larder
  Imp_EasyToFindRecipes["Find easily recipes"]
  Imp_EasyToFindRecipes -->|towardsGoal| Goal_Larder
  Imp_CookingSupport["Provide cooking support"]
  Imp_CookingSupport -->|towardsGoal| Goal_Larder
  Imp_Budget["Use effective limited budget"]
  Imp_Budget -->|towardsGoal| Goal_Larder
  Imp_CookingSkillLearning["Learn cooking"]
  Imp_CookingSkillLearning -->|towardsGoal| Goal_Larder
  Imp_CookbookPublishing["Publish their own cookbook"]
  Imp_CookbookPublishing -->|towardsGoal| Goal_Larder
  Imp_FollowsDietryPlans["follows dietry plans"]
  Imp_FollowsDietryPlans -->|towardsGoal| Goal_Larder
  Imp_SupportsUnexperiencedMembers["supports unexperienced members"]
  Imp_SupportsUnexperiencedMembers -->|towardsGoal| Goal_Larder
  Imp_CookbooksMakeCurious["Cookbooks make curious"]
  Imp_CookbooksMakeCurious -->|towardsGoal| Goal_Larder
  Imp_FollowCooks["Follow cooks"]
  Imp_FollowCooks -->|towardsGoal| Goal_Larder
  Imp_ConvertToPaidPlan["convert to paid plan"]
  Imp_ConvertToPaidPlan -->|towardsGoal| Goal_Larder
  Imp_PaidMemberRenews["paid member renews"]
  Imp_PaidMemberRenews -->|towardsGoal| Goal_Larder
  Imp_SeePremiumContent["see premium content"]
  Imp_SeePremiumContent -->|towardsGoal| Goal_Larder
  Imp_PayForAds["pay for ads"]
  Imp_PayForAds -->|towardsGoal| Goal_Larder
  Act_Single["Single"]
  Imp_Shopping -->|impactedActor| Act_Single
  Imp_EasyToFindRecipes -->|impactedActor| Act_Single
  Imp_CookingSupport -->|impactedActor| Act_Single
  Imp_Budget -->|impactedActor| Act_Single
  Act_YoungFamily["Young family"]
  Imp_Shopping -->|impactedActor| Act_YoungFamily
  Imp_EasyToFindRecipes -->|impactedActor| Act_YoungFamily
  Imp_CookingSupport -->|impactedActor| Act_YoungFamily
  Imp_Budget -->|impactedActor| Act_YoungFamily
  Act_KitchenWareRetailer["Kitchen ware retailer"]
  Imp_Shopping -->|impactedActor| Act_KitchenWareRetailer
  Act_GroceryStore["Grocery store"]
  Imp_Shopping -->|impactedActor| Act_GroceryStore
  Act_Cook["Cook as author"]
  Imp_Community -->|impactedActor| Act_Cook
  Imp_CookingSupport -->|impactedActor| Act_Cook
  Imp_CookingSkillLearning -->|impactedActor| Act_Cook
  Imp_CookbookPublishing -->|impactedActor| Act_Cook
  Act_Chefs["Chefs as senior partner"]
  Imp_CookingSupport -->|impactedActor| Act_Chefs
  Act_PhotoBookService["Photo book service"]
  Imp_CookbookPublishing -->|impactedActor| Act_PhotoBookService
  Act_Propects["Propects"]
  Imp_ConvertToPaidPlan -->|impactedActor| Act_Propects
  Act_Convertable["Convertable"]
  Imp_PaidMemberRenews -->|impactedActor| Act_Convertable
  Imp_SeePremiumContent -->|impactedActor| Act_Convertable
  Del_DirectOrdering["Direct ordering"]
  Del_DirectOrdering -->|realises| Imp_Shopping
  Del_KitchenToolOrdering["Kitchen tool ordering"]
  Del_KitchenToolOrdering -->|realises| Imp_Shopping
  Del_CookingClub["Cooking club"]
  Del_CookingClub -->|realises| Imp_Community
  Del_Content["Content"]
  Del_Content -->|realises| Imp_Community
  Del_Rating["Rating"]
  Del_Rating -->|realises| Imp_Community
  Del_MealChooser["Meal Chooser"]
  Del_MealChooser -->|realises| Imp_EasyToFindRecipes
  Del_AIProposals["AI proposals"]
  Del_AIProposals -->|realises| Imp_EasyToFindRecipes
  Del_Planner["Planner"]
  Del_Planner -->|realises| Imp_EasyToFindRecipes
  Del_MealChooser -->|realises| Imp_Budget
  Del_AIProposals -->|realises| Imp_Budget
  Del_Planner -->|realises| Imp_Budget
  Del_Timer["Timer"]
  Del_Timer -->|realises| Imp_CookingSupport
  Del_GrandmaGrandpaAI["Grandma / Grandpa AI"]
  Del_GrandmaGrandpaAI -->|realises| Imp_CookingSupport
  Del_FamousChefsPartner["Famous chefs partner"]
  Del_FamousChefsPartner -->|realises| Imp_CookingSkillLearning
  Del_CookbookPublishing["Cookbook publishing"]
  Del_CookbookPublishing -->|realises| Imp_CookbookPublishing
  Del_NutritionRequirementManagement["Nutrition requirement management"]
  Del_NutritionRequirementManagement -->|realises| Imp_FollowsDietryPlans
  Del_MemberManagement["Member management"]
  Del_MemberManagement -->|realises| Imp_ConvertToPaidPlan
  Del_MemberManagement -->|realises| Imp_PaidMemberRenews
  Del_PaywallForPremiumContent["Paywall for premium content"]
  Del_PaywallForPremiumContent -->|realises| Imp_SeePremiumContent
  Del_AdsManagement["Ads management"]
  Del_AdsManagement -->|realises| Imp_PayForAds
  Del_Timer -->|realises| Imp_SupportsUnexperiencedMembers
  Del_GrandmaGrandpaAI -->|realises| Imp_SupportsUnexperiencedMembers
  Del_CookbookPublishing -->|realises| Imp_CookbooksMakeCurious
  Del_MemberManagement -->|realises| Imp_FollowCooks
```


## Lens — capability

*What do we build, buy, and depend on?*

```mermaid
flowchart LR
  subgraph unplaced["unplaced"]
    Cap_DirectOrdering["Direct ordering · generic"]
    Cap_KitchenToolOrdering["Kitchen tool ordering · generic"]
    Cap_ProvidingOfNotifications["Providing of notifications"]
    Cap_CookingSupport["Cooking Support"]
    Cap_MemberManagement["Member management · generic"]
    Cap_RecipeSearch["Recipe Search"]
    Cap_ManagingMediaForOtherBusinessObjects["Managing media for other business objects"]
    Cap_DownloadRecipe["Download recipe"]
    Cap_NutritionRequirementManagement["Nutrition requirement management · core/supporting"]
    Cap_AIProposals["Proposals based on larder, etc. · core"]
    Cap_AdsManagement["Ads management · generic"]
    Cap_Rating["Rating"]
    Cap_CommunityEngagement["Community Engagement · core"]
    Cap_Rating_L2["Rating · core/supporting"]
    Cap_SetUpMealPlan["Set up meal plan"]
    Cap_Onboarding["Onboarding"]
    Cap_ContentCreation["Content Creation · core"]
    Cap_ProvideThanksVisibleToCommunity["Provide thanks visible to other community cooks"]
    Cap_FamousChefsPartner["Famous chefs partner · core/supporting"]
    Cap_CookbookPublishing["Cookbook publishing · supporting"]
    Cap_GrandmaGrandpaAI["Grandma / Grandpa · core/supporting"]
    Cap_UploadAndDownloadOfMedia["Upload and download of media"]
    Cap_MarkReadDeleteNotifications["Mark notifications as read, delete notifications"]
    Cap_MealChooser["Meal Chooser · core/supporting"]
    Cap_Login["Login"]
    Cap_CooksCreateHelpRequestsAndSelectProviders["Cooks can create help requests and select who can a…"]
    Cap_ProvidingIdentity["Providing identity"]
    Cap_Timer["Timer · generic"]
    Cap_CreatesAndRevokesConsent["Creates and revokes consent"]
    Cap_PaywallForPremiumContent["Paywall for premium content · generic"]
    Cap_Planner["Planner · supporting"]
    Cap_ShowsMealPreparationStepByStep["Shows meal preparation step by step"]
    Cap_Sharing["Sharing"]
    Cap_SearchRecipe["Search recipe"]
    Cap_CookingSupport_L2["Cooking aids · generic"]
    Cap_Cooking["Cooking"]
    Cap_AIToProvideHelp["AI to provide help"]
    Cap_ContentRating["Content Rating"]
  end
```

`unplaced` capabilities came from a canvas or capability map, which carry no evolution axis. Not a defect.


## Lens — language

*What do we call things, and where does the word change?*

```mermaid
flowchart LR
  Con_AggregateID["Aggregate ID"]
  Idea_AllerGenes["Aller-genes"]
  Story_US_CA_01b["Answer and decide / US-CA-01b"]
  Con_Answered_HRStatus["Answered"]
  Slice_B3_S03["B3-S03 — Cancel help request / B1-S03"]
  Idea_Budget["Budget"]
  Con_Catastrophe["Catastrophe"]
  Con_Chef_RecipientType["Chef"]
  Con_Chef_HRProvider["Chef"]
  Con_Chef_HPType["Chef"]
  Con_Chef["Chef"]
  Con_ChefName["Chef name"]
  Act_Chefs["Chefs as senior partner / Chefs"]
  Con_Closed_HRStatus["Closed"]
  Idea_Comments["Comments"]
  Con_Community["Community"]
  Con_Community_HRProvider["Community"]
  Con_Community_HPType["Community"]
  Con_Competition["Competition"]
  Con_Consent["Consent"]
  Art_API_ConsentManagement_OAS["Consent Management API — OpenAPI 3.1, version 1.0.0… / API contract — Consent Management API 1.0.0 (OpenAP…"]
  Art_APC_ConsentManagement["Consent Management — API Product Canvas (sync) v1.0… / API Product Canvas — Consent Management v1.0.0 (ima…"]
  Con_Cook_RecipientType["Cook"]
  Con_Cook["Cook"]
  Act_Cook_DS["Cook"]
  Con_MentionedCook["Cook"]
  Ctx_CookingAssistance["Cook Assistance / Cooking Assistance"]
  Art_API_CookProfile_OAS["Cook Profile API — OpenAPI 3.1, version 1.0.0 (cook… / API contract — Cook Profile API 1.0.0 (OpenAPI 3.1)…"]
  Art_APC_CookProfile["Cook Profile — API Product Canvas (sync) v1.0.0 (im… / API Product Canvas — Cook Profile v1.0.0 (image 1)"]
  Act_Cook["Cook as author / Cook"]
  Art_API_CookingAssistance_OAS["Cooking Assistance API — OpenAPI 3.1, version 1.0.0… / API contract — Cooking Assistance API 1.0.0 (OpenAP…"]
  Art_APC_CookingAssistance["Cooking Assistance — API Product Canvas (async) v1.… / API Product Canvas — Cooking Assistance (async) v1.…"]
  Art_APC_CookingAssistance_Sync["Cooking Assistance — API Product Canvas (sync) v1.0… / API Product Canvas — Cooking Assistance (sync) v1.0…"]
  Art_API_CookingAssistance_AAS["Cooking Assistance — AsyncAPI 3.1, version 1.0.0 (c… / API contract — Cooking Assistance 1.0.0 (AsyncAPI 3…"]
  Idea_CookingCalendar["Cooking Calendar"]
  Cap_CookingSupport_L2["Cooking aids / Cooking support"]
  Idea_CookingSkillLevel["Cooking skill level"]
  Con_Course["Course"]
  Con_Cup_Unit["Cup"]
  Con_Deadline_EM["Deadline"]
  Story_US_CA_01c["Deadlines and resets / US-CA-01c"]
  Con_Diet["Diet"]
  Idea_DietaryRequirements["Dietary requirements"]
  Con_Dinner["Dinner"]
  Imp_EasyToFindRecipes["Find easily recipes / Easy-to find recipes"]
  Con_FluidOunces_Unit["Fluid Ounces"]
  Idea_Followers["Followers"]
  Con_Gram_Unit["Gram"]
  Cap_GrandmaGrandpaAI["Grandma / Grandpa / Grandma / Grandpa AI"]
  Act_GrandmaAvatar["Grandma Avatar / Grandma"]
  Con_GrandmaAvatar["Grandma Avatar"]
  Con_GrandmaAvatar_RecipientType["Grandma Avatar"]
  Con_GrandmaAvatar_HPType["Grandma Avatar"]
  Con_GrandmaAvatar_HRProvider["Grandma Avatar"]
  Ctx_GrandmaAvatarAI["Grandma Avatar AI / Grandma Avatar"]
  Art_APC_GrandmaAvatar["Grandma Avatar — API Product Canvas (async) v1.0.0 … / API Product Canvas — Grandma Avatar (async) v1.0.0 …"]
  Art_API_GrandmaAvatar_AAS["Grandma Avatar — AsyncAPI 3.1, version 1.0.0 (grand… / API contract — Grandma Avatar 1.0.0 (AsyncAPI 3.1) …"]
  Ex_Impl_US_CA_03_S3_E2["Grandma answers Lena's step-4 request with an expla… / US-CA-03 S3.E2"]
  Ex_Impl_US_CA_03_S3_E3["Grandma's answer carries 11 photos → refused and se… / US-CA-03 S3.E3"]
  Con_Guests["Guests"]
  Con_Help["Help"]
  Con_HelpCatastrophe_RM["Help Catastrophe"]
  Con_HelpCatastrophe_ESD["Help Catastrophe"]
  Con_HelpMealPlan_RM["Help Meal plan"]
  Con_HelpMealPlan["Help Meal plan"]
  Con_HelpMealPlan_ESD["Help Meal plan"]
  Con_HelpPreparationStep_RM["Help Preparation step"]
  Con_HelpPreparationStep_ESD["Help Preparation step"]
  Con_HelpRequest["Help Request"]
  Con_HelpSubstitutions_ESD["Help Substitutions"]
  Con_HelpSubstitutions_RM["Help Substitutions"]
  Story_US_CA_03["Help for Meal Preparation / US-CA-03"]
  Con_HelpForMealPreparationStep["Help for Meal Preparation Step"]
  Con_HelpProvidedPayload["Help provided"]
  Con_HelpProvider["Help provider"]
  Con_HelpRequest_RM["Help request"]
  Con_HelpRequestCatastrophe["Help request Catastrophe"]
  Con_HelpRequestCatastrophe_RM["Help request Catastrophe"]
  Con_HelpRequestIngredient_RM["Help request Ingredient"]
  Con_HelpRequestIngredient["Help request Ingredient"]
  Con_HelpRequestIngredients["Help request Ingredients"]
  Con_HelpRequestMealPlan_RM["Help request Meal plan"]
  Con_HelpRequestMealPlan["Help request Meal plan"]
  Con_HelpRequestPreparationStep["Help request Preparation step"]
  Con_HelpRequestPreparationStep_RM["Help request Preparation step"]
  Con_HelpResponse_RM["Help response / Help Response"]
  Con_HelpResponse["Help response"]
  Story_US_CA_02["Help with Ingredients / US-CA-02"]
  Con_HelpWithIngredients["Help with Ingredients"]
  Story_US_CA_01["Help with Menu / US-CA-01"]
  Con_HighestRate["Highest rate"]
  R_INV_01["INV-01: Help with a preparation step goes to the Co… / INV-01"]
  R_INV_02["INV-02: A request can only have one step: one numbe… / INV-02"]
  R_INV_03["INV-03: A request is text only / INV-03"]
  R_INV_04["INV-04: An answer may include pictures; accepting a… / INV-04"]
  R_INV_05["INV-05: An answer may include pictures; accepting a… / INV-05"]
  R_INV_06["INV-06: Not accepted: sent again to the same provid… / INV-06"]
  R_INV_07["INV-07: Notes are kept and shown on future requests… / INV-07"]
  R_INV_08["INV-08: The Cook can cancel an open request at any … / INV-08"]
  R_INV_09["INV-09: Unanswered after 12 h: cancelled; a provide… / INV-09"]
  R_INV_10["INV-10: Help with Ingredients goes to the Community… / INV-10"]
  R_INV_11["INV-11: A request covers one ingredient in any reci… / INV-11"]
  R_INV_12["INV-12: An answer can propose several substitutes, … / INV-12"]
  R_INV_13["INV-13: An answer can propose several substitutes, … / INV-13"]
  R_INV_14["INV-14: Not accepted: the request stays open and go… / INV-14"]
  R_INV_15["INV-15: Rejected substitutes are kept as notes and … / INV-15"]
  R_INV_16["INV-16: The Cook can cancel an open request at any … / INV-16"]
  R_INV_17["INV-17: Unanswered after 24 h: cancelled; a provide… / INV-17"]
  R_INV_18["INV-18: Catastrophe help goes to the Community and/… / INV-18"]
  R_INV_19["INV-19: A request describes one catastrophe with on… / INV-19"]
  R_INV_20["INV-20: A catastrophe request can contain photos / INV-20"]
  R_INV_21["INV-21: Community members are notified of every req… / INV-21"]
  R_INV_22["INV-22: Accepting an answer closes the whole request / INV-22"]
  R_INV_23["INV-23: Not accepted: sent again to the same provid… / INV-23"]
  R_INV_24["INV-24: Notes are kept and shown on future requests / INV-24"]
  R_INV_25["INV-25: The Cook can cancel an open request at any … / INV-25"]
  R_INV_26["INV-26: Unanswered: cancelled after 15 min (Communi… / INV-26"]
  R_INV_27["INV-27: A request covers exactly one Occasion / INV-27"]
  R_INV_28["INV-28: Only a premium Cook can request; an open re… / INV-28"]
  R_INV_29["INV-29: A Cook picks a Chef by name and can have se… / INV-29"]
  R_INV_30["INV-30: Only Chefs who can answer in time can be se… / INV-30"]
  R_INV_31["INV-31: A new request needs at least 48 h before th… / INV-31"]
  R_INV_32["INV-32: The Chef proposes the courses and a recipe … / INV-32"]
  R_INV_33["INV-33: A Chef can review any Menu from the Grandma… / INV-33"]
  R_INV_34["INV-34: An Answer is the complete Menu; the Cook ac… / INV-34"]
  R_INV_35["INV-35: First request times out after 48 h or 24 h … / INV-35"]
  R_INV_36["INV-36: A Cook never answers their own request / INV-36"]
  R_INV_37["INV-37: An answer must match its request (same type… / INV-37"]
  R_INV_38["INV-38: At most 10 pictures / INV-38"]
  R_INV_39["INV-39: A rejected answer is never accepted later / INV-39"]
  R_INV_40["INV-40: Texts are not blank / INV-40"]
  Con_Ingredient["Ingredient"]
  Con_IngredientSubstitute_HRType["Ingredient Substitute"]
  Con_IngredientSubstitute["Ingredient Substitute"]
  Con_Ingredients["Ingredients"]
  Con_Ingredients_RC["Ingredients"]
  Con_Ingredients_RM["Ingredients / Ingre dietens"]
  Con_IngredientsSubstitutes["Ingredients Substitutes"]
  Ex_Impl_US_CA_04_S1_E2["Jonas answers with the explanation '  ' → refused, … / US-CA-04 S1.E2"]
  Con_Kilogram_Unit["Kilogram"]
  Idea_KitchenTools["Kitchen tools"]
  Goal_Larder["Larder - recipe sharing platform with min. 2,500 pa… / Larder / Larder - recipe sharing platform with min.…"]
  Imp_CookingSkillLearning["Learn cooking / Cooking skill learning"]
  Ex_Impl_US_CA_04_S1_E3["Lena asks for help with a title of only non-breakin… / US-CA-04 S1.E3"]
  Ex_Impl_US_CA_04_S1_E1["Lena asks for help with the title '   ' → refused, … / US-CA-04 S1.E1"]
  Ex_Impl_US_CA_03_S3_E4["Lena rejected Grandma's answer ('warm water didn't … / US-CA-03 S3.E4"]
  Ex_Impl_US_CA_01_R8_E7["Lena rejects Marco's Menu Thu 20:00, Occasion Sat 1… / US-CA-01c R8.E7"]
  Ex_Impl_US_CA_03_S3_E1["Lena tries to answer her own request about step 4 →… / US-CA-03 S3.E1"]
  Ex_Impl_US_CA_01_R1_E5["Lena's Occasion has 101 guests → refused, an Occasi… / US-CA-01a R1.E5"]
  Ex_Impl_US_CA_01_R1_E3["Lena's Occasion is named '   ' → refused, the Occas… / US-CA-01a R1.E3"]
  Ex_Impl_US_CA_01_R1_E4["Lena's Occasion lists the dietary need '  ' or has … / US-CA-01a R1.E4"]
  Ex_Impl_US_CA_01_R4_E4["Lena, who is also a Chef, picks herself → refused, … / US-CA-01a R4.E4"]
  Con_Liter_Unit["Liter"]
  Ex_Impl_US_CA_01_R2_E4["Marco proposes 11 courses → refused, a Menu has at … / US-CA-01b R2.E4"]
  Ex_Impl_US_CA_01_R7_E8["Marco sends a second Menu before Lena decides on hi… / US-CA-01b R7.E8"]
  Ex_Impl_US_CA_01_R2_E5["Marco's Menu serves 101 → refused, a Menu serves 1 … / US-CA-01b R2.E5"]
  Con_Meal["Meal"]
  Con_Meal_RC["Meal"]
  Con_MealPlanning["Meal Planning"]
  Art_API_MealPlanning_OAS["Meal Planning API — OpenAPI 3.1, version 1.0.0 (mea… / API contract — Meal Planning API 1.0.0 (OpenAPI 3.1…"]
  Art_APC_MealPlanning["Meal Planning — API Product Canvas (sync) v1.0.0 (i… / API Product Canvas — Meal Planning v1.0.0 (image 1)"]
  Art_API_MealPreparation_OAS["Meal Preparation API — OpenAPI 3.1, version 1.0.0 (… / API contract — Meal Preparation API 1.0.0 (OpenAPI …"]
  Con_MealPreparationCatastrophe["Meal Preparation Catastrophe"]
  Story_US_CA_04["Meal Preparation Catastrophe / US-CA-04"]
  Con_MealPreparationSkill["Meal Preparation Skill"]
  Con_MealPreparationStep["Meal Preparation Step"]
  Art_APC_MealPreparation["Meal Preparation — API Product Canvas (sync) v1.0.0… / API Product Canvas — Meal Preparation v1.0.0 (image…"]
  Con_MealPlan["Meal plan"]
  Con_MealPreparation_Agg["Meal preparation"]
  Con_Media["Media"]
  Art_API_Media_OAS["Media API — OpenAPI 3.1, version 1.0.0 (media.opena… / API contract — Media API 1.0.0 (OpenAPI 3.1) (media…"]
  Art_APC_Media["Media — API Product Canvas (sync) v1.0.0 (image 1) / API Product Canvas — Media v1.0.0 (image 1)"]
  Con_Menu_RM["Menu"]
  Con_Menu["Menu"]
  Con_MenuProposal_HRType["Menu proposal"]
  Con_MenuProposal["Menu proposal / menu proposal"]
  Con_Milliliter_Unit["Milliliter"]
  Con_New_NotifStatus["NEW"]
  Con_Name["Name / name"]
  Con_SubstituteName["Name"]
  Con_IngredientName["Name"]
  Con_Note_EM["Note"]
  Ctx_Notification["Notification / Notifications"]
  Con_Notification["Notification"]
  Con_NotificationId["Notification Id"]
  Art_API_Notifications_OAS["Notifications API — OpenAPI 3.1, version 1.0.0 (not… / API contract — Notifications API 1.0.0 (OpenAPI 3.1…"]
  Art_APC_Notifications["Notifications — API Product Canvas (async) v1.0.0 (… / API Product Canvas — Notifications (async) v1.0.0 (…"]
  Art_APC_Notifications_Sync["Notifications — API Product Canvas (sync) v1.0.0 (i… / API Product Canvas — Notifications (sync) v1.0.0 (i…"]
  Art_API_Notifications_AAS["Notifications — AsyncAPI 3.1, version 1.0.0 (notifi… / API contract — Notifications 1.0.0 (AsyncAPI 3.1) (…"]
  Con_Occasion["Occasion"]
  Con_Open_HRStatus["Open"]
  Con_Picture["Picture"]
  Con_Pictures["Pictures"]
  Con_Pictures_RM["Pictures"]
  Con_Piece_Unit["Piece"]
  Con_Pinch_Unit["Pinch"]
  Con_Pint_Unit["Pint"]
  Con_Pound_Unit["Pound"]
  Con_Preparation["Preparation"]
  Con_PreparationStepExplanation_HRType["Preparation Step Explanation"]
  Con_PreparationStepExplanation["Preparation Step Explanation / preparation step explanation"]
  Con_PreparationStep_EM["Preparation step"]
  Con_PreparationTime["Preparation time"]
  Cap_AIProposals["Proposals based on larder, etc. / AI proposals"]
  Imp_CookingSupport["Provide cooking support / Cooking support"]
  Imp_CookbookPublishing["Publish their own cookbook / Cookbook publishing"]
  Con_Quart_Unit["Quart"]
  Con_Read_NotifStatus["READ"]
  Con_Rating["Rating"]
  Idea_Rating["Rating"]
  Con_Receiver["Receiver / re ceiver"]
  Con_Recipe["Recipe"]
  Art_API_RecipeCatalog_OAS["Recipe Catalog API — OpenAPI 3.1, version 1.0.0 (re… / API contract — Recipe Catalog API 1.0.0 (OpenAPI 3.…"]
  Art_APC_RecipeCatalog["Recipe Catalog — API Product Canvas (sync) v1.0.0 (… / API Product Canvas — Recipe Catalog v1.0.0 (image 2)"]
  Con_RecipeIngredient_RM["Recipe Ingredient"]
  Con_RecipePreparationStep_RM["Recipe Preparation step"]
  Con_RecipeCatalog["Recipes / Recipe Catalog"]
  Con_Recipes["Recipes"]
  Con_Request_EM["Request"]
  Story_US_CA_01a["Request a Menu from a Chef / US-CA-01a"]
  Con_Requester["Requester"]
  Art_APC_Sharing["Sharing — API Product Canvas (sync) v1.0.0 (image 1) / API Product Canvas — Sharing v1.0.0 (image 1)"]
  Imp_Shopping["Shop easily ingredients and tools with discount / Shop easily ingredients and tools / Shopping"]
  UI_ShowHelp["Show help"]
  UI_ShowHelpRequest["Show help request"]
  Con_Status["Status"]
  Con_Status_Notif["Status"]
  Con_Step["Step"]
  Con_StepsToMitigateCatastrophe_HRType["Steps to Mitigate Catastrophe"]
  Con_StepsToMitigateCatastrophe["Steps to Mitigate Catastrophe"]
  Con_Substitute["Substitute"]
  Con_TableSpoon_Unit["Table Spoon"]
  Con_TeaSpoon_Unit["Tea spoon"]
  Ctx_Sharing["Thanks / Sharing"]
  Con_Thanks["Thanks"]
  Con_Unit["Unit"]
  Imp_Budget["Use effective limited budget / Budget"]
  Imp_Community["Use of community shared recipes / Community"]
  Act_User["User"]
  Con_User_RM["User"]
  Con_SubstituteValue["Value"]
  Con_IngredientValue["Value"]
  Con_Active_CookStatus["active"]
  Con_Answer["answer"]
  Con_AnswerTitle["answer title"]
  Con_AnswerType["answerType"]
  Con_AudienceType["audience Type"]
  Con_Breakfast_MealType["breakfast"]
  Con_BusinessObjectId["business object id"]
  Con_BusinessObjectType["business object type"]
  Con_CatastropheMitigation["catastrophe mitigation"]
  Con_Community_AudienceType["community"]
  Con_ConsentId["consent Id"]
  Con_ConsentText["consent Text"]
  Con_ConsentTextId["consent Text Id"]
  Con_ConsentText_APC["consent-text / consent-texts"]
  Con_Consents_SH["consents"]
  Con_CookId["cook Id"]
  Con_CorrelationId["correlationId"]
  Con_Course_Help["course"]
  Con_CurrentStep["current step"]
  Con_Delivery["delivery"]
  Con_DeliveryStatus["delivery Status"]
  Con_PSEDescription["description"]
  Con_Description["description"]
  Con_StepDescription["description"]
  Con_Dinner_MealType["dinner"]
  Con_Dish_Help["dish"]
  Con_Email["email"]
  Con_Explanation["explanation"]
  Con_FamilyName["family Name"]
  Con_Free_SubscriptionTier["free"]
  Con_FurtherImage["further Image"]
  Con_GivenAt["givenAt"]
  Con_GivenName["givenName / given Name"]
  Con_Giver["giver"]
  Con_Help_LinkType["help"]
  Con_HelpId["help Id"]
  Con_HelpRequest_LinkType["help Request"]
  Con_HelpRequestId["help Request Id / help request Id"]
  Con_HelpProvider_Help["help provider"]
  Con_HelpProviderType["help provider type"]
  Con_HelpRequestRef["help request"]
  Con_HelpRequester["help requester"]
  Con_HowToServe_Help["how to serve"]
  Con_HowToServe["how to serve"]
  Con_HowToStep_Help["howTo Step"]
  Con_HowToStep["howTo Step"]
  Con_HowToStep_MPC["howToStep"]
  Con_HowToStepId["howToStep Id"]
  Con_HowToStep_Recipe["howto Step"]
  Con_Illustration["illustration"]
  Con_Image["image"]
  Con_Images_Help["images"]
  Con_InActive_CookStatus["inActive"]
  Con_SubstitutedIngredient["ingredient"]
  Con_IngredientId["ingredientId / ingredient Id"]
  Con_Ingredients_HR["ingredients"]
  Con_IsAccepted["isAccepted"]
  Con_Link_Notif["link"]
  Con_Links["links"]
  Con_Lunch_MealType["lunch"]
  Con_MainImage["main image"]
  Con_MealType_Help["meal"]
  Con_CourseMeal["meal / meal"]
  Con_MealType_MP["meal"]
  Con_MealType_Recipe["meal"]
  Con_MealPlanId["meal plan Id"]
  Con_MediaContent["media"]
  Con_MediaId["media Id"]
  Con_MemberSince["memberSince"]
  Con_RecipeName["name"]
  Con_Normal_Diet["normal"]
  Con_Note["note"]
  Con_Online["online"]
  Con_Owner["owner"]
  Con_Owner_Recipe["owner"]
  Con_Pictures_Thanks["pictures"]
  Con_PreferredProvider["preferred Provider"]
  Con_Premium_CookStatus["premium"]
  Con_Premium_SubscriptionTier["premium"]
  Con_Preparation_MPC["preparation"]
  Con_PreparationId["preparation Id"]
  Con_Recipe_Help["recipe"]
  Con_CourseRecipe_Help["recipe"]
  Con_Recipe_LinkType["recipe"]
  Con_Recipe_HR["recipe"]
  Con_RecipeId["recipe Id"]
  Con_Recipient["recipient"]
  Con_RevokedAt["revokedAt"]
  Con_SequenceNumber["sequence Number"]
  Con_Servings_Recipe["servings"]
  Con_Servings_Help["servings"]
  Con_Servings["servings"]
  Cmd_Shares["shares / share"]
  Con_Single_AudienceType["single"]
  Con_Status_Cook["status / status"]
  Con_CourseStep["step"]
  Con_StepId["stepId"]
  Con_Subject["subject"]
  Con_SubscriptionTier["subscription Tier"]
  Con_SubstituteIngredient["substitute ingredient"]
  Con_Substitutes["substitutes"]
  Con_Subtitle["subtitle"]
  Con_Supper_MealType["supper"]
  Con_Text["text"]
  Con_Text_Notif["text"]
  Con_Thanks_LinkType["thanks"]
  Con_ThanksId["thanks Id"]
  Con_ThanksText["thanks Text"]
  Con_Title_Notif["title"]
  Con_Title["title"]
  Con_RecipientType["type"]
  Con_LinkType["type"]
  Con_Type["type"]
  Con_Url["url"]
  Con_Vegan_Diet["vegan"]
  Con_Vegetarian_Diet["vegetarian"]
  Con_MealPlan -->|"contains 1"| Con_Servings
  Con_StepsToMitigateCatastrophe -->|"belongs to 1"| Con_MealPreparationCatastrophe
  Con_HelpRequest -->|"contains 1"| Con_HelpRequestId
  Con_Help -->|"contains 1"| Con_HelpProviderType
  Con_Help -->|"refers to 1"| Con_HelpRequestRef
  Con_Recipe -->|"contains 1..*"| Con_Ingredient
  Con_Recipe -->|"contains 1"| Con_PreparationTime
  Con_MenuProposal -->|"contains 1"| Con_Note
  Con_Delivery -->|"contains 1..*"| Con_Receiver
  Con_Recipe -->|"contains 1"| Con_MealType_Recipe
  Con_Answer -->|"oneOf 0..1"| Con_Substitutes
  Con_Course -->|"contains 1..*"| Con_Meal
  Con_Cook -->|"posts 0..*"| Con_Thanks
  Con_CatastropheMitigation -->|"contains 1"| Con_Explanation
  Con_Help -->|"contains 1..3"| Con_MenuProposal
  Con_HelpRequest -->|"at 1"| Con_GrandmaAvatar
  Con_MealPreparation_Agg -->|"contains 1"| Con_CurrentStep
  Con_Notification -->|"contains 1"| Con_NotificationId
  Con_HelpRequest -->|"at 1"| Con_Community
  Con_Thanks -->|"given by 1"| Con_Giver
  Con_Recipe -->|"contains 1"| Con_Diet
  Con_Thanks -->|"contains 1"| Con_Pictures_Thanks
  Con_Ingredient -->|"contains 1"| Con_IngredientId
  Con_MenuProposal -->|"contains 1..10"| Con_Course_Help
  Con_HowToStep_Recipe -->|"contains 1"| Con_StepDescription
  Con_Answer -->|"contains 1"| Con_AnswerType
  Con_Meal -->|"with 1"| Con_Recipe
  Con_HelpRequest -->|"contains 0..*"| Con_Picture
  Con_Recipient -->|"contains 0..*"| Con_MentionedCook
  Con_IngredientSubstitute -->|"belongs to 1"| Con_HelpWithIngredients
  Con_Answer -->|"oneOf 0..1"| Con_CatastropheMitigation
  Con_Media -->|"contains 1"| Con_MediaId
  Con_Recipe -->|"contains 0..1"| Con_MainImage
  Con_CatastropheMitigation -->|"contains 0..1"| Con_Recipe_Help
  Con_MealPlan -->|"contains 1"| Con_Occasion
  Con_Help -->|"contains 0..*"| Con_PreparationStepExplanation
  Con_Cook -->|"contains 1"| Con_GivenName
  Con_Thanks -->|"contains 0..10"| Con_Picture
  Con_MealPlan -->|"contains 1"| Con_MealPlanId
  Con_SubstituteIngredient -->|"contains 1"| Con_Unit
  Con_MealPlan -->|"contains 1"| Con_MealType_MP
  Con_PreparationStepExplanation -->|"contains 1"| Con_Recipe_Help
  Con_Thanks -->|"contains 1"| Con_ThanksText
  Con_Answer -->|"oneOf 0..1"| Con_MenuProposal
  Con_Notification -->|"contains 1"| Con_AudienceType
  Con_Recipe -->|"contains 1"| Con_Servings_Recipe
  Con_Community -->|"provides 0..*"| Con_Help
  Con_Recipe -->|"contains 1..*"| Con_Step
  Con_Delivery -->|"contains 1"| Con_DeliveryStatus
  Con_Help -->|"contains 1"| Con_HelpId
  Con_MenuProposal -->|"contains 1"| Con_MealType_Help
  Con_Links -->|"contains ?"| Con_Url
  Con_CurrentStep -->|" ?"| Con_HowToStepId
  Con_MenuProposal -->|"contains 1"| Con_Servings_Help
  Con_CurrentStep -->|" ?"| Con_SequenceNumber
  Con_Substitutes -->|"contains 1..*"| Con_Substitute
  Con_HowToStep_Recipe -->|"contains 1"| Con_SequenceNumber
  Con_HelpRequest -->|"contains 0..1"| Con_Recipe_HR
  Con_MealPlan -->|"contains 0..1"| Con_HowToServe
  Con_Course_Help -->|"contains 1"| Con_CourseRecipe_Help
  Con_Help -->|"for 1"| Con_HelpRequest
  Con_Cook -->|"contains 1"| Con_Email
  Con_Cook -->|"contains 1"| Con_FamilyName
  Con_Substitute -->|"contains 1"| Con_SubstituteIngredient
  Con_Community -->|"contains 1..*"| Con_Cook
  Con_PreparationStepExplanation -->|"refers to 1"| Con_Step
  Con_HelpRequest -->|"contains 1"| Con_Status
  Con_PreparationStepExplanation -->|"contains 1"| Con_AnswerType
  Con_GrandmaAvatar -->|"provides 0..*"| Con_Help
  Con_MealPreparation_Agg -->|"contains 1"| Con_PreparationId
  Con_Media -->|"contains 0..10"| Con_Links
  Con_MenuProposal -->|"contains 1"| Con_AnswerType
  Con_Dinner -->|"has 1"| Con_Menu
  Con_Course -->|"contains 1"| Con_CourseStep
  Con_HelpRequest -->|"contains 1"| Con_Requester
  Con_Recipe -->|"contains 1"| Con_RecipeId
  Con_Notification -->|"contains 1"| Con_Status_Notif
  Con_Ingredient -->|"contains 1"| Con_IngredientName
  Con_Help -->|"contains 0..10"| Con_Picture
  Con_Substitutes -->|"contains 1"| Con_AnswerType
  Con_HelpRequest -->|"belongs 1"| Con_Meal
  Con_Consent -->|"contains 1"| Con_GivenAt
  Con_MealPlan -->|"contains 1"| Con_Owner
  Con_Ingredient -->|"contains 1"| Con_IngredientValue
  Con_Answer -->|"oneOf 0..1"| Con_PreparationStepExplanation
  Con_IngredientSubstitute -->|"refers to 1"| Con_Substitute
  Con_Substitute -->|"contains 1"| Con_SubstitutedIngredient
  Con_Step -->|"needs ?"| Con_Ingredient
  Con_HelpRequest -->|"contains 1"| Con_Title
  Con_Media -->|"contains 1"| Con_MediaContent
  Con_Help -->|"contains 1..3"| Con_IngredientSubstitute
  Con_Help -->|"contains 0..1"| Con_HelpProvider_Help
  Con_Help -->|"contains 0..*"| Con_IngredientSubstitute
  Con_MenuProposal -->|"belongs to ?"| Con_HelpMealPlan
  Con_MealPreparation_Agg -->|"refers to 1"| Con_Recipe_HR
  Con_Help -->|"contains 1"| Con_IsAccepted
  Con_Thanks -->|"contains 0..*"| Con_Picture
  Con_Course -->|"contains 1"| Con_CourseMeal
  Con_Help -->|"contains 0..*"| Con_Picture
  Con_Consent -->|"contains 1"| Con_Subject
  Con_MealPlan -->|"contains 1..10"| Con_Course
  Con_Recipe -->|"contains 0..1"| Con_Subtitle
  Con_Notification -->|"contains 1..*"| Con_Delivery
  Con_Consent -->|"contains 1"| Con_ConsentId
  Con_HelpRequest -->|"contains 1"| Con_Description
  Con_HelpRequest -->|"contains 0..10"| Con_Picture
  Con_Help -->|"contains 0..*"| Con_StepsToMitigateCatastrophe
  Con_SubstituteIngredient -->|"contains 1"| Con_SubstituteName
  Con_HelpRequest -->|"contains 1..2"| Con_PreferredProvider
  Con_HelpRequest -->|"contains 1"| Con_Type
  Con_HowToStep_Recipe -->|"contains 1"| Con_HowToStepId
  Con_Substitutes -->|"contains 1"| Con_Recipe_Help
  Con_Recipe -->|"contains 1"| Con_Owner_Recipe
  Con_PreparationStepExplanation -->|"contains 0..*"| Con_Images_Help
  Con_Help -->|"contains 1"| Con_AnswerTitle
  Con_Recipe -->|"contains 1..*"| Con_HowToStep_Recipe
  Con_ConsentText -->|"contains 1"| Con_Text
  Con_Links -->|"contains 1"| Con_LinkType
  Con_Notification -->|"contains 1"| Con_Link_Notif
  Con_Cook -->|"posts 0..*"| Con_HelpRequest
  Con_Cook -->|"contains 1"| Con_CookId
  Con_Notification -->|"contains 1..*"| Con_Receiver
  Con_Consent -->|"contains 0..1"| Con_RevokedAt
  Con_Cook -->|"contains 1"| Con_SubscriptionTier
  Con_Recipe -->|"contains 1..*"| Con_Ingredient
  Con_Recipe -->|"contains 1"| Con_RecipeName
  Con_Recipient -->|"contains 1"| Con_RecipientType
  Con_Thanks -->|"to 0..1"| Con_GrandmaAvatar
  Con_PreparationStepExplanation -->|"contains 1"| Con_PSEDescription
  Con_PreparationStepExplanation -->|"belongs to 1"| Con_HelpForMealPreparationStep
  Con_HowToStep_Recipe -->|"contains 0..1"| Con_Illustration
  Con_Cook -->|"contains 1"| Con_Name
  Con_Course_Help -->|"contains 1"| Con_Dish_Help
  Con_ConsentText -->|"contains 1"| Con_ConsentTextId
  Con_HelpRequest -->|"contains 0..*"| Con_Ingredients_HR
  Con_Thanks -->|"contains 1"| Con_ThanksId
  Con_Thanks -->|"to 0..1"| Con_Community
  Con_HelpRequest -->|"contains 0..1"| Con_HowToStep
  Con_SubstituteIngredient -->|"contains 1"| Con_SubstituteValue
  Con_HelpRequest -->|"contains 0..*"| Con_Picture
  Con_Course -->|"contains 1..*"| Con_CourseMeal
  Con_Help -->|"contains 1"| Con_Answer
  Con_Recipe -->|"contains 0..10"| Con_FurtherImage
  Con_Cook -->|"contains 1"| Con_Status_Cook
  Con_Thanks -->|"for 1"| Con_Help
  Con_Consent -->|"contains 1"| Con_ConsentText
  Con_Cook -->|"prepares 0..*"| Con_Meal
  Con_Chef -->|"provides 0..*"| Con_Help
  Con_Help -->|"contains 1"| Con_PreparationStepExplanation
  Con_Substitute -->|"is 1"| Con_Ingredient
  Con_CatastropheMitigation -->|"contains 1"| Con_AnswerType
  Con_Cook -->|"contains 1"| Con_MemberSince
  Con_MenuProposal -->|"contains 0..1"| Con_HowToServe_Help
  Con_Media -->|"contains 0..*"| Con_Links
  Con_Help -->|"contains 1..10"| Con_StepsToMitigateCatastrophe
  Con_Notification -->|"contains 1"| Con_Text_Notif
  Con_Recipient -->|"contains 0..1"| Con_ChefName
  Con_Help -->|"refers to 1"| Con_HelpRequester
  Con_Menu -->|"has 1..*"| Con_Course
  Con_PreparationStepExplanation -->|"contains 1"| Con_HowToStep_Help
  Con_Notification -->|"contains 1"| Con_Title_Notif
  Con_CourseMeal -->|"refers 1"| Con_Recipe_HR
  Con_Thanks -->|"contains 0..*"| Con_Recipient
  Con_Ingredient -->|"contains 1"| Con_Unit
  Act_User ==>|renamed to| Act_Cook_DS
```

`?` on a cardinality means it was derived, not drawn.


## Lens — flow

*What happens, in what order, and who is involved?*

```mermaid
flowchart LR
  subgraph Ctx_CookingAssistance["Cook Assistance"]
    Ev_HelpAccepted["Help accepted"]
    Ev_HelpRequestTimedOut["Help request timed out"]
    Ev_HelpRejected["Help rejected"]
    Ev_HelpRequestCreated["Help request created"]
    Ev_HelpRequestCancelled["Help request cancelled"]
    Ev_HelpRequested["Help requested"]
    Ev_HelpProvided["Help provided"]
  end
  subgraph Ctx_MealPlanning["Meal Planning"]
    Ev_MealPlanSetteled["Meal plan setteled"]
    Ev_DinnerPlanned["Dinner planned"]
    Ev_RecipesSearched["Recipes searched"]
    Ev_RecipeSelected["Recipe selected"]
    Ev_IngredientsMissing["Ingredients missing"]
    Ev_MealPlanningStalled["Meal planning stalled"]
    Ev_IngredientsSubstituted["Ingredients substituted"]
    Ev_PlanSetteled["plan setteled"]
  end
  subgraph Ctx_CookProfile["Cook Profile"]
    Ev_CookRegistered["Cook registered"]
  end
  subgraph Ctx_Notification["Notification"]
    Ev_CookNotified["Cook notified"]
  end
  subgraph Ctx_MealPreparation["Meal Preparation"]
    Ev_MealPreparationStarted["Meal preparation started"]
    Ev_StepUnclear["Step unclear"]
    Ev_CatastropheHappened["Catastrophe happened"]
    Ev_StepCompeteted["Step competeted"]
    Ev_MealRescued["Meal rescued"]
    Ev_MealPrepared["Meal prepared"]
  end
  subgraph Ctx_Media["Media"]
    Ev_PicturesTaken["Pictures taken"]
  end
  subgraph Ctx_Sharing["Thanks"]
    Ev_ThanksGiven["Thanks given"]
  end
  Ev_CookRegistered --> Ev_DinnerPlanned
  Ev_DinnerPlanned --> Ev_RecipesSearched
  Ev_RecipesSearched --> Ev_RecipeSelected
  Ev_RecipeSelected --> Ev_IngredientsMissing
  Ev_IngredientsMissing --> Ev_MealPlanningStalled
  Ev_MealPlanningStalled --> Ev_HelpRequested
  Ev_PicturesTaken --> Ev_HelpRequested
  Ev_HelpRequested --> Ev_HelpProvided
  Ev_HelpProvided --> Ev_IngredientsSubstituted
  Ev_IngredientsSubstituted --> Ev_PlanSetteled
  Ev_PlanSetteled --> Ev_MealPreparationStarted
  Ev_MealPreparationStarted --> Ev_StepUnclear
  Ev_StepUnclear --> Ev_CatastropheHappened
  Ev_CatastropheHappened --> Ev_PicturesTaken
  Ev_MealPrepared --> Ev_PicturesTaken
  Ev_HelpProvided --> Ev_StepCompeteted
  Ev_StepCompeteted --> Ev_MealRescued
  Ev_MealRescued --> Ev_MealPrepared
  Ev_PicturesTaken --> Ev_ThanksGiven
  Ev_HelpRequested --> Ev_CookNotified
  Ev_HelpRequested --> Ev_HelpRequestCancelled
  Cmd_RegisterCook(["Register cook"]) -.-> Ev_CookRegistered
  Cmd_PlanDinner(["Plan dinner"]) -.-> Ev_DinnerPlanned
  Cmd_SearchRecipes(["Search recipes"]) -.-> Ev_RecipesSearched
  Cmd_SearchRecipes(["Search recipes"]) -.-> Ev_RecipeSelected
  Cmd_SearchIngredients(["Search Ingredients"]) -.-> Ev_IngredientsMissing
  Cmd_PrepareMeal(["Prepare meal"]) -.-> Ev_MealPlanningStalled
  Cmd_RequestHelp(["Request help"]) -.-> Ev_HelpRequested
  Cmd_RequestHelpMealPlan(["Request help meal plan"]) -.-> Ev_HelpRequested
  Cmd_RequestHelpCatastrophe(["Request help Catastrophe"]) -.-> Ev_HelpRequested
  Cmd_RequestHelpIngredients(["Request help ingredients"]) -.-> Ev_HelpRequested
  Cmd_RequestHelpPreparationStep(["Request help Preparation step"]) -.-> Ev_HelpRequested
  Cmd_ProvideHelp(["Provide help"]) -.-> Ev_HelpProvided
  Cmd_RequestHelp(["Request help"]) -.-> Ev_HelpProvided
  Cmd_SubstituteIngredients(["Substitute ingredients"]) -.-> Ev_IngredientsSubstituted
  Cmd_PlanMeal(["Plan meal"]) -.-> Ev_PlanSetteled
  Cmd_PrepareMeal(["Prepare meal"]) -.-> Ev_MealPreparationStarted
  Cmd_PrepareMeal(["Prepare meal"]) -.-> Ev_StepUnclear
  Cmd_PrepareMeal(["Prepare meal"]) -.-> Ev_CatastropheHappened
  Cmd_TakePictures(["Take pictures"]) -.-> Ev_PicturesTaken
  Cmd_PrepareMeal(["Prepare meal"]) -.-> Ev_StepCompeteted
  Cmd_PrepareMeal(["Prepare meal"]) -.-> Ev_MealRescued
  Cmd_PrepareMeal(["Prepare meal"]) -.-> Ev_MealPrepared
  Cmd_ProvideThanks(["Provide thanks"]) -.-> Ev_ThanksGiven
  Cmd_CancelHelpRequest(["Cancel help request"]) -.-> Ev_HelpRequestCancelled
  Cmd_AcceptHelp(["Accept help"]) -.-> Ev_HelpAccepted
  Cmd_RejectHelp(["Reject help"]) -.-> Ev_HelpRejected
  Cmd_TimeOutHelpRequest(["Time out help request"]) -.-> Ev_HelpRequestTimedOut
```

**Straddling two contexts:** `Help Request`, `Help provided`, `Help requested`, `Help response`, `Ingredients`, `Prepare meal`, `Request help`


## Lens — interface

*Per context: what can be called, what is published — and does the contract match the model?*

_No API specification in the graph yet. When one is ingested, this lens shows each context's synchronous operations and asynchronous channels beside the commands, events and canvas messages they specify._


## Lens — traceability

*Whatever happened to that idea? — and, backwards, why are we building this?*

```mermaid
flowchart LR
  Goal_Larder["Larder - recipe sharing platform with min. 2,500 pa…"]
  Cluster_Larder["Larder"]
  Goal_Larder -.->|proposedSameAs| Cluster_Larder
  Imp_Shopping["Shop easily ingredients and tools with discount"]
  Cluster_Shopping["Shopping"]
  Imp_Shopping -.->|proposedSameAs| Cluster_Shopping
  Imp_Community["Use of community shared recipes"]
  Cluster_Community["Community"]
  Imp_Community -.->|proposedSameAs| Cluster_Community
  CR_Community["Community"]
  CR_Community -.->|proposedSameAs| Cluster_Community
  Imp_CookingSupport["Provide cooking support"]
  Cluster_CookingSupport["Cooking Support"]
  Imp_CookingSupport -.->|proposedSameAs| Cluster_CookingSupport
  Cap_CookingSupport["Cooking Support"]
  Cap_CookingSupport -.->|proposedSameAs| Cluster_CookingSupport
  Imp_EasyToFindRecipes["Find easily recipes"]
  Cluster_RecipeSearch["Recipe Search"]
  Imp_EasyToFindRecipes -.->|proposedSameAs| Cluster_RecipeSearch
  Cap_RecipeSearch["Recipe Search"]
  Cap_RecipeSearch -.->|proposedSameAs| Cluster_RecipeSearch
  Imp_Budget["Use effective limited budget"]
  Idea_Budget["Budget"]
  Imp_Budget -.->|proposedSameAs| Idea_Budget
  Imp_CookingSkillLearning["Learn cooking"]
  Idea_CookingSkillLearning["Cooking skill learning"]
  Imp_CookingSkillLearning -.->|proposedSameAs| Idea_CookingSkillLearning
  Imp_CookbookPublishing["Publish their own cookbook"]
  Idea_CookbookPublishing["Cookbook publishing"]
  Imp_CookbookPublishing -.->|proposedSameAs| Idea_CookbookPublishing
  Del_CookbookPublishing["Cookbook publishing"]
  Del_CookbookPublishing -.->|proposedSameAs| Idea_CookbookPublishing
  Del_DirectOrdering["Direct ordering"]
  Idea_OrderIngredientsDirectly["Order ingredients directly"]
  Del_DirectOrdering -.->|proposedSameAs| Idea_OrderIngredientsDirectly
  Del_KitchenToolOrdering["Kitchen tool ordering"]
  Idea_KitchenTools["Kitchen tools"]
  Del_KitchenToolOrdering -.->|proposedSameAs| Idea_KitchenTools
  Del_CookingClub["Cooking club"]
  Idea_CookingClub["Cooking Club"]
  Del_CookingClub -.->|proposedSameAs| Idea_CookingClub
  Del_Content["Content"]
  Cluster_ContentCreation["Content Creation"]
  Del_Content -.->|proposedSameAs| Cluster_ContentCreation
  Cap_ContentCreation["Content Creation"]
  Cap_ContentCreation -.->|proposedSameAs| Cluster_ContentCreation
  Del_Rating["Rating"]
  Idea_Rating["Rating"]
  Del_Rating -.->|proposedSameAs| Idea_Rating
  Del_MealChooser["Meal Chooser"]
  Idea_MealChooser["Meal Chooser"]
  Del_MealChooser -.->|proposedSameAs| Idea_MealChooser
  Del_Timer["Timer"]
  Idea_Timer["Timer"]
  Del_Timer -.->|proposedSameAs| Idea_Timer
  Del_GrandmaGrandpaAI["Grandma / Grandpa AI"]
  Idea_AskGrandma["Ask grandma"]
  Del_GrandmaGrandpaAI -.->|proposedSameAs| Idea_AskGrandma
  Idea_GrandpaShowsHowToDoIt["Grandpa shows how to do it"]
  Del_GrandmaGrandpaAI -.->|proposedSameAs| Idea_GrandpaShowsHowToDoIt
  Del_Planner["Planner"]
  Cluster_Planner["Planner"]
  Del_Planner -.->|proposedSameAs| Cluster_Planner
  VP_Planner["Planner"]
  VP_Planner -.->|proposedSameAs| Cluster_Planner
  Del_FamousChefsPartner["Famous chefs partner"]
  Idea_FamousChefsAsPartner["Famous chefs as partner"]
  Del_FamousChefsPartner -.->|proposedSameAs| Idea_FamousChefsAsPartner
  Act_Chefs["Chefs as senior partner"]
  Act_Chefs -.->|proposedSameAs| Idea_FamousChefsAsPartner
  Q_BlueIdeasDropped["Were the blue brainstorm stickies left off the impa…"]
  Q_BlueStickyMeaning["What does a blue sticky mean, versus yellow?"]
  Q_BlueIdeasDropped -.->|proposedSameAs| Q_BlueStickyMeaning
  Imp_SupportsUnexperiencedMembers["supports unexperienced members"]
  Imp_SupportsUnexperiencedMembers -.->|proposedSameAs| Imp_CookingSupport
  VP_CookingSupport["Cooking support"]
  VP_CookingSupport -.->|proposedSameAs| Imp_CookingSupport
  Cap_CookingSupport_L2["Cooking aids"]
  Cap_CookingSupport_L2 -.->|proposedSameAs| Imp_CookingSupport
  Imp_FollowsDietryPlans["follows dietry plans"]
  Idea_DietaryRequirements["Dietary requirements"]
  Imp_FollowsDietryPlans -.->|proposedSameAs| Idea_DietaryRequirements
  Del_NutritionRequirementManagement["Nutrition requirement management"]
  Del_NutritionRequirementManagement -.->|proposedSameAs| Idea_DietaryRequirements
  VP_RecipesForSpecializedNutritionRequirements["Recipes for specialized nutrition requirements"]
  VP_RecipesForSpecializedNutritionRequirements -.->|proposedSameAs| Idea_DietaryRequirements
  Con_Diet["Diet"]
  Con_Diet -.->|proposedSameAs| Idea_DietaryRequirements
  Imp_FollowCooks["Follow cooks"]
  Idea_Followers["Followers"]
  Imp_FollowCooks -.->|proposedSameAs| Idea_Followers
  Q_V3ActorImpactWiring["Which actors does each v3 impact serve?"]
  Q_ActorImpactLines["Which actors hang off which impacts?"]
  Q_V3ActorImpactWiring -.->|proposedSameAs| Q_ActorImpactLines
  Act_Singles["Singles"]
  Act_Single["Single"]
  Act_Singles -.->|proposedSameAs| Act_Single
  Act_YoungFamilies["Young families"]
  Act_YoungFamily["Young family"]
  Act_YoungFamilies -.->|proposedSameAs| Act_YoungFamily
  Act_GroceryStores["Grocery stores"]
  Act_GroceryStore["Grocery store"]
  Act_GroceryStores -.->|proposedSameAs| Act_GroceryStore
  Act_Cooks["Cooks"]
  Act_Cook["Cook as author"]
  Act_Cooks -.->|proposedSameAs| Act_Cook
  Act_Cook_DS["Cook"]
  Act_Cook_DS -.->|proposedSameAs| Act_Cook
  Res_Cooks["Cooks"]
  Res_Cooks -.->|proposedSameAs| Act_Cooks
  Act_Cooks_DS["Cooks"]
  Act_Cooks_DS -.->|proposedSameAs| Act_Cooks
  VP_EasyToFindRecipes["Easy to find recipes"]
  VP_EasyToFindRecipes -.->|proposedSameAs| Imp_EasyToFindRecipes
  VP_CookingSupport -.->|proposedSameAs| Cap_CookingSupport
  Ctx_CookingHelp["Cooking Help"]
  Ctx_CookingHelp -.->|proposedSameAs| Cap_CookingSupport
  VP_RecipesForSpecializedNutritionRequirements -.->|proposedSameAs| Del_NutritionRequirementManagement
  Cap_NutritionRequirementManagement["Nutrition requirement management"]
  Cap_NutritionRequirementManagement -.->|proposedSameAs| Del_NutritionRequirementManagement
  Cap_ContentRating["Content Rating"]
  Cluster_ContentRating["Content Rating"]
  Cap_ContentRating -.->|proposedSameAs| Cluster_ContentRating
  Res_AISearchSupport["AI search support"]
  Del_AIProposals["AI proposals"]
  Res_AISearchSupport -.->|proposedSameAs| Del_AIProposals
  VP_AIProposals["AI proposals"]
  VP_AIProposals -.->|proposedSameAs| Del_AIProposals
  Cap_AIProposals["Proposals based on larder, etc."]
  Cap_AIProposals -.->|proposedSameAs| Del_AIProposals
  VP_Planner -.->|proposedSameAs| Del_Planner
  Cap_Planner["Planner"]
  Cap_Planner -.->|proposedSameAs| Del_Planner
  CR_Community -.->|proposedSameAs| Imp_Community
  Cap_CommunityEngagement["Community Engagement"]
  Cap_CommunityEngagement -.->|proposedSameAs| Imp_Community
  Cap_FamousChefsPartner["Famous chefs partner"]
  Cap_FamousChefsPartner -.->|proposedSameAs| Del_FamousChefsPartner
  Cap_MemberManagement["Member management"]
  Del_MemberManagement["Member management"]
  Cap_MemberManagement -.->|proposedSameAs| Del_MemberManagement
  Cap_AdsManagement["Ads management"]
  Del_AdsManagement["Ads management"]
  Cap_AdsManagement -.->|proposedSameAs| Del_AdsManagement
  Cap_MealChooser["Meal Chooser"]
  Cap_MealChooser -.->|proposedSameAs| Del_MealChooser
  Cap_DirectOrdering["Direct ordering"]
  Cap_DirectOrdering -.->|proposedSameAs| Del_DirectOrdering
  Cap_KitchenToolOrdering["Kitchen tool ordering"]
  Cap_KitchenToolOrdering -.->|proposedSameAs| Del_KitchenToolOrdering
  Cap_Timer["Timer"]
  Cap_Timer -.->|proposedSameAs| Del_Timer
  Cap_GrandmaGrandpaAI["Grandma / Grandpa"]
  Cap_GrandmaGrandpaAI -.->|proposedSameAs| Del_GrandmaGrandpaAI
  Act_GrandmaAvatar["Grandma Avatar"]
  Act_GrandmaAvatar -.->|proposedSameAs| Del_GrandmaGrandpaAI
  Cap_CookbookPublishing["Cookbook publishing"]
  Cap_CookbookPublishing -.->|proposedSameAs| Del_CookbookPublishing
  Cap_PaywallForPremiumContent["Paywall for premium content"]
  Del_PaywallForPremiumContent["Paywall for premium content"]
  Cap_PaywallForPremiumContent -.->|proposedSameAs| Del_PaywallForPremiumContent
  Cap_Rating_L2["Rating"]
  Cap_Rating_L2 -.->|proposedSameAs| Del_Rating
  Cap_Rating["Rating"]
  Cap_Rating -.->|proposedSameAs| Cap_ContentRating
  Cap_CookingSupport_L2 -.->|proposedSameAs| Cap_Timer
  Cap_CookingSupport_L2 -.->|proposedSameAs| VP_CookingSupport
  Cap_CommunityEngagement -.->|proposedSameAs| CR_Community
  Act_Community["Community"]
  Act_Community -.->|proposedSameAs| CR_Community
  Idea_SearchWithThingsIAlreadyHave["Search with things I already have"]
  Cap_AIProposals -.->|proposedSameAs| Idea_SearchWithThingsIAlreadyHave
  Idea_LarderTracker["Larder tracker"]
  Cap_AIProposals -.->|proposedSameAs| Idea_LarderTracker
  Act_Chef["Chef"]
  Act_Chef -.->|proposedSameAs| Act_Chefs
  Con_MealPlanning["Meal Planning"]
  Con_MealPlanning -.->|proposedSameAs| Cap_Planner
  Act_GrandmaAvatar -.->|proposedSameAs| Cap_GrandmaGrandpaAI
  Ctx_GrandmaAvatarAI["Grandma Avatar AI"]
  Ctx_GrandmaAvatarAI -.->|proposedSameAs| Cap_GrandmaGrandpaAI
  Cap_AIToProvideHelp["AI to provide help"]
  Cap_AIToProvideHelp -.->|proposedSameAs| Cap_GrandmaGrandpaAI
  Con_Cook["Cook"]
  Con_Cook -.->|proposedSameAs| Act_Cook_DS
  Con_Cook_RecipientType["Cook"]
  Con_Cook_RecipientType -.->|proposedSameAs| Act_Cook_DS
  Con_Community["Community"]
  Con_Community -.->|proposedSameAs| Act_Community
  Act_CommunityAdministrator["Community Administrator"]
  Act_CommunityAdministrator -.->|proposedSameAs| Act_Community
  Act_CommunityCook["Community Cook"]
  Act_CommunityCook -.->|proposedSameAs| Act_Community
  Con_HelpProvider["Help provider"]
  Con_HelpProvider -.->|proposedSameAs| Act_Community
  Con_GrandmaAvatar["Grandma Avatar"]
  Con_GrandmaAvatar -.->|proposedSameAs| Act_GrandmaAvatar
  Ctx_GrandmaAvatarAI -.->|proposedSameAs| Act_GrandmaAvatar
  Con_Picture["Picture"]
  Con_Pictures["Pictures"]
  Con_Picture -.->|proposedSameAs| Con_Pictures
  Con_Pictures_RM["Pictures"]
  Con_Pictures_RM -.->|proposedSameAs| Con_Pictures
  Con_Image["image"]
  Con_Image -.->|proposedSameAs| Con_Pictures
  Con_Pictures_Thanks["pictures"]
  Con_Pictures_Thanks -.->|proposedSameAs| Con_Pictures
  Con_IngredientSubstitute["Ingredient Substitute"]
  Con_IngredientsSubstitutes["Ingredients Substitutes"]
  Con_IngredientSubstitute -.->|proposedSameAs| Con_IngredientsSubstitutes
  Con_Substitute["Substitute"]
  Con_Substitute -.->|proposedSameAs| Con_IngredientsSubstitutes
  Con_Substitutes["substitutes"]
  Con_Substitutes -.->|proposedSameAs| Con_IngredientsSubstitutes
  Con_HelpForMealPreparationStep["Help for Meal Preparation Step"]
  Con_MealPreparationStep["Meal Preparation Step"]
  Con_HelpForMealPreparationStep -.->|proposedSameAs| Con_MealPreparationStep
  Con_Step["Step"]
  Con_Step -.->|proposedSameAs| Con_MealPreparationStep
  Con_HowToStep_Recipe["howto Step"]
  Con_HowToStep_Recipe -.->|proposedSameAs| Con_MealPreparationStep
  Con_HelpWithIngredients["Help with Ingredients"]
  Con_Ingredients["Ingredients"]
  Con_HelpWithIngredients -.->|proposedSameAs| Con_Ingredients
  Con_Ingredients_RM["Ingredients"]
  Con_Ingredients_RM -.->|proposedSameAs| Con_Ingredients
  Con_Ingredient["Ingredient"]
  Con_Ingredient -.->|proposedSameAs| Con_Ingredients
  Con_Ingredients_HR["ingredients"]
  Con_Ingredients_HR -.->|proposedSameAs| Con_Ingredients
  Con_Ingredients_RC["Ingredients"]
  Con_Ingredients_RC -.->|proposedSameAs| Con_Ingredients
  Con_Thanks["Thanks"]
  Cmd_Thanks["thanks"]
  Con_Thanks -.->|proposedSameAs| Cmd_Thanks
  Cmd_ProvideThanks["Provide thanks"]
  Cmd_ProvideThanks -.->|proposedSameAs| Cmd_Thanks
  Con_Recipe["Recipe"]
  Con_Recipes["Recipes"]
  Con_Recipe -.->|proposedSameAs| Con_Recipes
  Con_RecipeCatalog["Recipes"]
  Con_RecipeCatalog -.->|proposedSameAs| Con_Recipes
  Act_OtherCooks["Other cooks"]
  Act_OtherCooks -.->|proposedSameAs| Act_Cooks_DS
  Con_Rating["Rating"]
  Con_Rating -.->|proposedSameAs| Cap_Rating_L2
  Con_Competition["Competition"]
  Idea_SponsorContest["Sponsor contest"]
  Con_Competition -.->|proposedSameAs| Idea_SponsorContest
  Con_MealPreparationSkill["Meal Preparation Skill"]
  Idea_CookingSkillLevel["Cooking skill level"]
  Con_MealPreparationSkill -.->|proposedSameAs| Idea_CookingSkillLevel
  Con_Menu_RM["Menu"]
  Con_Menu["Menu"]
  Con_Menu_RM -.->|proposedSameAs| Con_Menu
  Con_HelpRequest_RM["Help request"]
  Con_HelpRequest["Help Request"]
  Con_HelpRequest_RM -.->|proposedSameAs| Con_HelpRequest
  Con_HelpRequest_LinkType["help Request"]
  Con_HelpRequest_LinkType -.->|proposedSameAs| Con_HelpRequest
  Con_HelpRequestMealPlan["Help request Meal plan"]
  Con_HelpRequestMealPlan -.->|proposedSameAs| Con_HelpRequest
  Con_Request_EM["Request"]
  Con_Request_EM -.->|proposedSameAs| Con_HelpRequest
  Con_HelpResponse_RM["Help response"]
  Con_HelpResponse["Help response"]
  Con_HelpResponse_RM -.->|proposedSameAs| Con_HelpResponse
  Con_User_RM["User"]
  Act_User["User"]
  Con_User_RM -.->|proposedSameAs| Act_User
  Ctx_CookingAssistance["Cook Assistance"]
  Ctx_CookingAssistance -.->|proposedSameAs| Ctx_CookingHelp
  Con_Help["Help"]
  Con_HelpResponse -.->|proposedSameAs| Con_Help
  Con_Help_LinkType["help"]
  Con_Help_LinkType -.->|proposedSameAs| Con_Help
  Con_HelpProvidedPayload["Help provided"]
  Con_HelpProvidedPayload -.->|proposedSameAs| Con_Help
  Con_HelpMealPlan_ESD["Help Meal plan"]
  Con_HelpMealPlan_ESD -.->|proposedSameAs| Con_Help
  Con_Guests["Guests"]
  Act_ParentsInLaw["Parents in Law"]
  Con_Guests -.->|proposedSameAs| Act_ParentsInLaw
  Con_Catastrophe["Catastrophe"]
  Con_MealPreparationCatastrophe["Meal Preparation Catastrophe"]
  Con_Catastrophe -.->|proposedSameAs| Con_MealPreparationCatastrophe
  Ev_CatastropheHappened["Catastrophe happened"]
  Ev_CatastropheHappened -.->|proposedSameAs| Con_MealPreparationCatastrophe
  Con_Description["description"]
  Con_Description -.->|proposedSameAs| Con_MealPreparationCatastrophe
  Con_HelpRequestCatastrophe["Help request Catastrophe"]
  Con_HelpRequestCatastrophe -.->|proposedSameAs| Con_MealPreparationCatastrophe
  Story_US_CA_04["Meal Preparation Catastrophe"]
  Story_US_CA_04 -.->|proposedSameAs| Con_MealPreparationCatastrophe
  Con_MealPlan["Meal plan"]
  Con_MealPlan -.->|proposedSameAs| Con_MealPlanning
  Ctx_MealPlanning["Meal Planning"]
  Ctx_MealPlanning -.->|proposedSameAs| Con_MealPlanning
  Cmd_PrepareMeal["Prepare meal"]
  Cmd_Prepares["prepares"]
  Cmd_PrepareMeal -.->|proposedSameAs| Cmd_Prepares
  Cmd_TakePictures["Take pictures"]
  Cmd_Takes["takes"]
  Cmd_TakePictures -.->|proposedSameAs| Cmd_Takes
  Cmd_ProvideHelp["Provide help"]
  Cmd_Provides["provides"]
  Cmd_ProvideHelp -.->|proposedSameAs| Cmd_Provides
  Cmd_PlanDinner["Plan dinner"]
  Cmd_Plans["plans"]
  Cmd_PlanDinner -.->|proposedSameAs| Cmd_Plans
  Ctx_Sharing["Thanks"]
  Cap_Sharing["Sharing"]
  Ctx_Sharing -.->|proposedSameAs| Cap_Sharing
  Cap_ProvideThanksVisibleToCommunity["Provide thanks visible to other community cooks"]
  Cap_ProvideThanksVisibleToCommunity -.->|proposedSameAs| Cap_Sharing
  Ctx_CookProfile["Cook Profile"]
  Cap_Onboarding["Onboarding"]
  Ctx_CookProfile -.->|proposedSameAs| Cap_Onboarding
  Ev_MealRescued["Meal rescued"]
  Cmd_Rescues["rescues"]
  Ev_MealRescued -.->|proposedSameAs| Cmd_Rescues
  Ctx_Media["Media"]
  Con_Media["Media"]
  Ctx_Media -.->|proposedSameAs| Con_Media
  Con_Chef["Chef"]
  Con_Chef -.->|proposedSameAs| Act_Chef
  Con_HelpMealPlan["Help Meal plan"]
  Con_HelpMealPlan -.->|proposedSameAs| Con_MealPlan
  Con_MenuProposal["Menu proposal"]
  Con_MenuProposal -.->|proposedSameAs| Cap_AIProposals
  Con_Course["Course"]
  Con_Meal["Meal"]
  Con_Course -.->|proposedSameAs| Con_Meal
  Con_MealType_MP["meal"]
  Con_MealType_MP -.->|proposedSameAs| Con_Meal
  Con_CourseMeal["meal"]
  Con_CourseMeal -.->|proposedSameAs| Con_Meal
  Con_Meal_RC["Meal"]
  Con_Meal_RC -.->|proposedSameAs| Con_Meal
  Ev_MealPlanSetteled["Meal plan setteled"]
  Ev_PlanSetteled["plan setteled"]
  Ev_MealPlanSetteled -.->|proposedSameAs| Ev_PlanSetteled
  Ctx_RecipeCatalog["Recipe Catalog"]
  Ctx_RecipeCatalog -.->|proposedSameAs| Con_RecipeCatalog
  Con_ConsentText["consent Text"]
  Con_ConsentText_APC["consent-text"]
  Con_ConsentText -.->|proposedSameAs| Con_ConsentText_APC
  Ev_HelpRequestCreated["Help request created"]
  Ev_HelpRequested["Help requested"]
  Ev_HelpRequestCreated -.->|proposedSameAs| Ev_HelpRequested
  Con_AggregateID["Aggregate ID"]
  Con_HelpRequestId["help Request Id"]
  Con_AggregateID -.->|proposedSameAs| Con_HelpRequestId
  Con_HelpRequestRef["help request"]
  Con_HelpRequestRef -.->|proposedSameAs| Con_HelpRequestId
  Con_IngredientSubstitute_HRType["Ingredient Substitute"]
  Con_IngredientSubstitute_HRType -.->|proposedSameAs| Con_IngredientSubstitute
  Con_HelpSubstitutions_ESD["Help Substitutions"]
  Con_HelpSubstitutions_ESD -.->|proposedSameAs| Con_IngredientSubstitute
  Con_PreparationStepExplanation_HRType["Preparation Step Explanation"]
  Con_PreparationStepExplanation["Preparation Step Explanation"]
  Con_PreparationStepExplanation_HRType -.->|proposedSameAs| Con_PreparationStepExplanation
  Con_HelpPreparationStep_ESD["Help Preparation step"]
  Con_HelpPreparationStep_ESD -.->|proposedSameAs| Con_PreparationStepExplanation
  Con_StepsToMitigateCatastrophe_HRType["Steps to Mitigate Catastrophe"]
  Con_StepsToMitigateCatastrophe["Steps to Mitigate Catastrophe"]
  Con_StepsToMitigateCatastrophe_HRType -.->|proposedSameAs| Con_StepsToMitigateCatastrophe
  Con_CatastropheMitigation["catastrophe mitigation"]
  Con_CatastropheMitigation -.->|proposedSameAs| Con_StepsToMitigateCatastrophe
  Con_HelpCatastrophe_ESD["Help Catastrophe"]
  Con_HelpCatastrophe_ESD -.->|proposedSameAs| Con_StepsToMitigateCatastrophe
  Con_MenuProposal_HRType["Menu proposal"]
  Con_MenuProposal_HRType -.->|proposedSameAs| Con_MenuProposal
  Con_HelpMealPlan_ESD -.->|proposedSameAs| Con_MenuProposal
  Con_Chef_HRProvider["Chef"]
  Con_Chef_HRProvider -.->|proposedSameAs| Con_Chef
  Con_Chef_RecipientType["Chef"]
  Con_Chef_RecipientType -.->|proposedSameAs| Con_Chef
  Con_GrandmaAvatar_HRProvider["Grandma Avatar"]
  Con_GrandmaAvatar_HRProvider -.->|proposedSameAs| Con_GrandmaAvatar
  Con_GrandmaAvatar_RecipientType["Grandma Avatar"]
  Con_GrandmaAvatar_RecipientType -.->|proposedSameAs| Con_GrandmaAvatar
  Con_Community_HRProvider["Community"]
  Con_Community_HRProvider -.->|proposedSameAs| Con_Community
  Con_Community_AudienceType["community"]
  Con_Community_AudienceType -.->|proposedSameAs| Con_Community
  Con_Recipe_HR["recipe"]
  Con_Recipe_HR -.->|proposedSameAs| Con_Recipe
  Con_Recipe_LinkType["recipe"]
  Con_Recipe_LinkType -.->|proposedSameAs| Con_Recipe
  Con_HowToStep["howTo Step"]
  Con_HowToStep -.->|proposedSameAs| Con_Step
  Con_CourseStep["step"]
  Con_CourseStep -.->|proposedSameAs| Con_Step
  Con_HowToStep_Recipe -.->|proposedSameAs| Con_Step
  Con_RecipePreparationStep_RM["Recipe Preparation step"]
  Con_RecipePreparationStep_RM -.->|proposedSameAs| Con_Step
  Con_PreparationStep_EM["Preparation step"]
  Con_PreparationStep_EM -.->|proposedSameAs| Con_Step
  Con_Requester["Requester"]
  Con_Subject["subject"]
  Con_Requester -.->|proposedSameAs| Con_Subject
  Con_CookId["cook Id"]
  Con_CookId -.->|proposedSameAs| Con_Subject
  Con_Status_Cook["status"]
  Con_Status["Status"]
  Con_Status_Cook -.->|proposedSameAs| Con_Status
  Con_Status_Notif["Status"]
  Con_Status_Notif -.->|proposedSameAs| Con_Status
  Con_CookId -.->|proposedSameAs| Con_Requester
  Con_HelpRequester["help requester"]
  Con_HelpRequester -.->|proposedSameAs| Con_Requester
  Con_Premium_CookStatus["premium"]
  Imp_ConvertToPaidPlan["convert to paid plan"]
  Con_Premium_CookStatus -.->|proposedSameAs| Imp_ConvertToPaidPlan
  Con_MemberSince["memberSince"]
  Con_MemberSince -.->|proposedSameAs| Cap_MemberManagement
  Con_Diet -.->|proposedSameAs| Imp_FollowsDietryPlans
  Con_Dinner_MealType["dinner"]
  Con_Dinner["Dinner"]
  Con_Dinner_MealType -.->|proposedSameAs| Con_Dinner
  Con_Owner["owner"]
  Con_Owner -.->|proposedSameAs| Con_CookId
  Con_Receiver["Receiver"]
  Con_Receiver -.->|proposedSameAs| Con_CookId
  Con_Owner_Recipe["owner"]
  Con_Owner_Recipe -.->|proposedSameAs| Con_CookId
  Con_Giver["giver"]
  Con_Giver -.->|proposedSameAs| Con_CookId
  Con_MentionedCook["Cook"]
  Con_MentionedCook -.->|proposedSameAs| Con_CookId
  Cap_ShowsMealPreparationStepByStep["Shows meal preparation step by step"]
  Idea_StepByStepCookingMode["Step-by-step cooking mode"]
  Cap_ShowsMealPreparationStepByStep -.->|proposedSameAs| Idea_StepByStepCookingMode
  Con_Preparation_MPC["preparation"]
  Con_Preparation["Preparation"]
  Con_Preparation_MPC -.->|proposedSameAs| Con_Preparation
  Con_HowToStep_MPC["howToStep"]
  Con_HowToStep_MPC -.->|proposedSameAs| Con_HowToStep
  Con_HowToStepId["howToStep Id"]
  Con_HowToStepId -.->|proposedSameAs| Con_HowToStep
  Con_HowToStep_Recipe -.->|proposedSameAs| Con_HowToStep
  Con_HowToStep_Help["howTo Step"]
  Con_HowToStep_Help -.->|proposedSameAs| Con_HowToStep
  Con_RecipePreparationStep_RM -.->|proposedSameAs| Con_HowToStep
  Con_PreparationStep_EM -.->|proposedSameAs| Con_HowToStep
  Con_MealPreparation_Agg["Meal preparation"]
  Con_MealPreparation_Agg -.->|proposedSameAs| Con_Preparation_MPC
  Ctx_MealPreparation["Meal Preparation"]
  Con_MealPreparation_Agg -.->|proposedSameAs| Ctx_MealPreparation
  Con_StepId["stepId"]
  Con_HowToStepId -.->|proposedSameAs| Con_StepId
  Con_CurrentStep["current step"]
  Con_CurrentStep -.->|proposedSameAs| Con_HowToStep_MPC
  Con_Image -.->|proposedSameAs| Con_Picture
  Con_FurtherImage["further Image"]
  Con_FurtherImage -.->|proposedSameAs| Con_Picture
  Con_Pictures_Thanks -.->|proposedSameAs| Con_Picture
  Con_Thanks_LinkType["thanks"]
  Con_Thanks_LinkType -.->|proposedSameAs| Con_Thanks
  Con_LinkType["type"]
  Con_BusinessObjectType["business object type"]
  Con_LinkType -.->|proposedSameAs| Con_BusinessObjectType
  Con_Type["type"]
  Con_LinkType -.->|proposedSameAs| Con_Type
  Con_RecipientType["type"]
  Con_RecipientType -.->|proposedSameAs| Con_Type
  Con_AnswerType["answerType"]
  Con_AnswerType -.->|proposedSameAs| Con_Type
  Con_MediaContent["media"]
  Con_MediaContent -.->|proposedSameAs| Con_Image
  VP_ProvidingOfNotificationsToCooks["Providing of notifications to Cooks"]
  VP_ProvidingNotificationsBasedOnEvents["Providing of notifications to Cooks, based on event…"]
  VP_ProvidingOfNotificationsToCooks -.->|proposedSameAs| VP_ProvidingNotificationsBasedOnEvents
  Con_Title_Notif["title"]
  Con_Title["title"]
  Con_Title_Notif -.->|proposedSameAs| Con_Title
  Con_Text_Notif["text"]
  Con_Text["text"]
  Con_Text_Notif -.->|proposedSameAs| Con_Text
  Con_RecipeId["recipe Id"]
  Con_RecipeId -.->|proposedSameAs| Con_Recipe_HR
  Con_Recipe_Help["recipe"]
  Con_Recipe_Help -.->|proposedSameAs| Con_Recipe_HR
  Con_Owner_Recipe -.->|proposedSameAs| Con_Owner
  Con_RecipeName["name"]
  Con_Name["Name"]
  Con_RecipeName -.->|proposedSameAs| Con_Name
  Con_IngredientName["Name"]
  Con_IngredientName -.->|proposedSameAs| Con_Name
  Con_ChefName["Chef name"]
  Con_ChefName -.->|proposedSameAs| Con_Name
  Con_FamilyName["family Name"]
  Con_FamilyName -.->|proposedSameAs| Con_Name
  Con_IngredientId["ingredientId"]
  Con_IngredientId -.->|proposedSameAs| Con_Ingredients_HR
  Con_StepDescription["description"]
  Con_StepDescription -.->|proposedSameAs| Con_Description
  Con_PSEDescription["description"]
  Con_PSEDescription -.->|proposedSameAs| Con_Description
  Con_MealType_Recipe["meal"]
  Con_MealType_Recipe -.->|proposedSameAs| Con_MealType_MP
  Con_MealType_Help["meal"]
  Con_MealType_Help -.->|proposedSameAs| Con_MealType_MP
  Con_Servings_Recipe["servings"]
  Con_Servings["servings"]
  Con_Servings_Recipe -.->|proposedSameAs| Con_Servings
  Con_Servings_Help["servings"]
  Con_Servings_Help -.->|proposedSameAs| Con_Servings
  Con_HowToStep_MPC -.->|proposedSameAs| Con_HowToStep_Recipe
  Con_Meal_RC -.->|proposedSameAs| Con_MealType_Recipe
  VP_SearchRecipesByMealIngredientsDiets["Search recipes by meal, ingredients, and diets"]
  VP_SearchRecipesByMealIngredientsDiets -.->|proposedSameAs| VP_EasyToFindRecipes
  VP_SearchRecipesByMealIngredientsDiets -.->|proposedSameAs| VP_RecipesForSpecializedNutritionRequirements
  Cap_SearchRecipe["Search recipe"]
  Cap_SearchRecipe -.->|proposedSameAs| Cap_RecipeSearch
  R_RC_OnlyOwnerCanChange["Only owner can change"]
  R_OnlyOwnerCanChange["Only owner can change"]
  R_RC_OnlyOwnerCanChange -.->|proposedSameAs| R_OnlyOwnerCanChange
  R_RC_OnlyOwnerCanDelete["Only owner can delete"]
  R_OnlyOwnerCanDelete["Only owner can delete"]
  R_RC_OnlyOwnerCanDelete -.->|proposedSameAs| R_OnlyOwnerCanDelete
  R_SH_OnlyGiverAllowed["only giver allowed"]
  R_SH_OnlyGiverAllowed -.->|proposedSameAs| R_OnlyOwnerCanDelete
  Cmd_SearchRecipes["Search recipes"]
  Cap_SearchRecipe -.->|proposedSameAs| Cmd_SearchRecipes
  Cap_ProvideThanksVisibleToCommunity -.->|proposedSameAs| Cmd_ProvideThanks
  Con_Consents_SH["consents"]
  Con_Consent["Consent"]
  Con_Consents_SH -.->|proposedSameAs| Con_Consent
  R_SH_OnlyGiverAllowed -.->|proposedSameAs| R_RC_OnlyOwnerCanDelete
  Con_Giver -.->|proposedSameAs| Con_Owner_Recipe
  Con_GrandmaAvatar_RecipientType -.->|proposedSameAs| Con_GrandmaAvatar_HRProvider
  Con_GrandmaAvatar_HPType["Grandma Avatar"]
  Con_GrandmaAvatar_HPType -.->|proposedSameAs| Con_GrandmaAvatar_HRProvider
  Con_Chef_RecipientType -.->|proposedSameAs| Con_Chef_HRProvider
  Con_Chef_HPType["Chef"]
  Con_Chef_HPType -.->|proposedSameAs| Con_Chef_HRProvider
  R_API_DeregisterOwnProfileOnly["Only the cook who owns the profile may deregister it"]
  R_OnlyWhenCookDeregisters["Only when cook deregisters"]
  R_API_DeregisterOwnProfileOnly -.->|proposedSameAs| R_OnlyWhenCookDeregisters
  R_API_OwnerOnlyNestedCreate["Only the recipe owner may add ingredients and how-t…"]
  R_API_OwnerOnlyNestedCreate -.->|proposedSameAs| R_RC_OnlyOwnerCanChange
  Con_Premium_SubscriptionTier["premium"]
  Con_Premium_SubscriptionTier -.->|proposedSameAs| Con_Premium_CookStatus
  Con_Community_HPType["Community"]
  Con_Community_HPType -.->|proposedSameAs| Con_Community_HRProvider
  Con_HelpProviderType["help provider type"]
  Con_PreferredProvider["preferred Provider"]
  Con_HelpProviderType -.->|proposedSameAs| Con_PreferredProvider
  Con_HelpProvider_Help["help provider"]
  Con_HelpProvider_Help -.->|proposedSameAs| Con_HelpProvider
  Con_Recipe_Help -.->|proposedSameAs| Con_RecipeId
  Con_SubstitutedIngredient["ingredient"]
  Con_SubstitutedIngredient -.->|proposedSameAs| Con_IngredientId
  Con_SubstituteIngredient["substitute ingredient"]
  Cmd_SubstituteIngredients["Substitute ingredients"]
  Con_SubstituteIngredient -.->|proposedSameAs| Cmd_SubstituteIngredients
  Con_SubstituteName["Name"]
  Con_SubstituteName -.->|proposedSameAs| Con_IngredientName
  Con_SubstituteValue["Value"]
  Con_IngredientValue["Value"]
  Con_SubstituteValue -.->|proposedSameAs| Con_IngredientValue
  Con_HowToServe_Help["how to serve"]
  Con_HowToServe["how to serve"]
  Con_HowToServe_Help -.->|proposedSameAs| Con_HowToServe
  Con_Course_Help["course"]
  Con_Course_Help -.->|proposedSameAs| Con_Course
  R_H_SameStepInParallel["different courses can have the same step when serve…"]
  R_MP_SameStepInParallel["different courses can have the same step when serve…"]
  R_H_SameStepInParallel -.->|proposedSameAs| R_MP_SameStepInParallel
  Con_CourseRecipe_Help["recipe"]
  Con_CourseRecipe_Help -.->|proposedSameAs| Con_Recipe_Help
  R_API_ChefHelpOnlyForRequester["Chef help is visible only to the original requester"]
  R_ChefHelpOnlyForRequester["If help provider is Chef only original requester ca…"]
  R_API_ChefHelpOnlyForRequester -.->|proposedSameAs| R_ChefHelpOnlyForRequester
  Con_Dish_Help["dish"]
  Con_CourseMeal -.->|proposedSameAs| Con_Dish_Help
  Con_DeliveryStatus["delivery Status"]
  Con_DeliveryStatus -.->|proposedSameAs| Con_Status_Notif
  Cmd_RequestHelpMealPlan["Request help meal plan"]
  Cmd_RequestHelp["Request help"]
  Cmd_RequestHelpMealPlan -.->|proposedSameAs| Cmd_RequestHelp
  Msg_APC_CAS_02["POST /help-requests"]
  Cmd_RequestHelpMealPlan -.->|proposedSameAs| Msg_APC_CAS_02
  Cmd_CancelHelpRequest["Cancel help request"]
  Msg_APC_CAS_05["DELETE /help-requests/{helpRequestId}"]
  Cmd_CancelHelpRequest -.->|proposedSameAs| Msg_APC_CAS_05
  Ev_HelpRequestCancelled["Help request cancelled"]
  Ev_HelpRequestCancelled -.->|proposedSameAs| Msg_APC_CAS_05
  R_ESD_ChefOnlyWhenPremium["Chef can only be asked when cook is premium user."]
  R_ESD_OnlyPremiumAskChef["Only premium users allowed to ask Chef"]
  R_ESD_ChefOnlyWhenPremium -.->|proposedSameAs| R_ESD_OnlyPremiumAskChef
  R_EM01_R3["Only a premium Cook can request; an open request cl…"]
  R_EM01_R3 -.->|proposedSameAs| R_ESD_OnlyPremiumAskChef
  R_ESD_CookCanAcceptAnswer["Cook can accept the answer"]
  R_HR2_AtLeastOneHelpAccepted["At least one Help must be accepted"]
  R_ESD_CookCanAcceptAnswer -.->|proposedSameAs| R_HR2_AtLeastOneHelpAccepted
  R_EM04_R5["Accepting an answer closes the whole request"]
  R_EM04_R5 -.->|proposedSameAs| R_HR2_AtLeastOneHelpAccepted
  R_ESD_CookCanCancelOnTimeout["Cook can cancel their request when answer takes too…"]
  R_OnlyInStatusOpen["Only in status open"]
  R_ESD_CookCanCancelOnTimeout -.->|proposedSameAs| R_OnlyInStatusOpen
  R_ESD_HelpMealPlanProviders["Help Meal plan can be provided by Chef, community, …"]
  R_HR_ChefSupportOnlyForMenuProposal["Chef support only for menu proposal"]
  R_ESD_HelpMealPlanProviders -.->|proposedSameAs| R_HR_ChefSupportOnlyForMenuProposal
  R_EM01_R2["The Chef proposes the courses and a recipe for each…"]
  R_EM01_R2 -.->|proposedSameAs| R_HR_ChefSupportOnlyForMenuProposal
  Con_HelpMealPlan_ESD -.->|proposedSameAs| Con_HelpMealPlan
  Con_HelpRequestMealPlan -.->|proposedSameAs| Con_HelpMealPlan
  Story_US_CA_01["Help with Menu"]
  Story_US_CA_01 -.->|proposedSameAs| Con_HelpMealPlan
  Con_HelpRequestMealPlan_RM["Help request Meal plan"]
  Con_HelpRequestMealPlan_RM -.->|proposedSameAs| Con_HelpRequestMealPlan
  Con_HelpRequestMealPlan_RM -.->|proposedSameAs| Con_HelpRequest_RM
  Con_HelpMealPlan_RM["Help Meal plan"]
  Con_HelpMealPlan_RM -.->|proposedSameAs| Con_HelpMealPlan_ESD
  Con_HelpMealPlan_RM -.->|proposedSameAs| Con_HelpResponse_RM
  Ev_CookNotified["Cook notified"]
  Con_Notification["Notification"]
  Ev_CookNotified -.->|proposedSameAs| Con_Notification
  UI_ShowHelp["Show help"]
  Msg_APC_CAS_08["GET /helps/{helpId}"]
  UI_ShowHelp -.->|proposedSameAs| Msg_APC_CAS_08
  UI_ShowHelpRequest["Show help request"]
  Msg_APC_CAS_03["GET /help-requests/{helpRequestId}"]
  UI_ShowHelpRequest -.->|proposedSameAs| Msg_APC_CAS_03
  Con_HelpRequestIngredients["Help request Ingredients"]
  Con_HelpRequestIngredient["Help request Ingredient"]
  Con_HelpRequestIngredients -.->|proposedSameAs| Con_HelpRequestIngredient
  Con_HelpRequestIngredient_RM["Help request Ingredient"]
  Con_HelpRequestIngredient_RM -.->|proposedSameAs| Con_HelpRequestIngredient
  Con_HelpRequestCatastrophe_RM["Help request Catastrophe"]
  Con_HelpRequestCatastrophe_RM -.->|proposedSameAs| Con_HelpRequestCatastrophe
  Con_HelpRequestPreparationStep_RM["Help request Preparation step"]
  Con_HelpRequestPreparationStep["Help request Preparation step"]
  Con_HelpRequestPreparationStep_RM -.->|proposedSameAs| Con_HelpRequestPreparationStep
  Con_HelpCatastrophe_RM["Help Catastrophe"]
  Con_HelpCatastrophe_RM -.->|proposedSameAs| Con_HelpCatastrophe_ESD
  Con_HelpSubstitutions_RM["Help Substitutions"]
  Con_HelpSubstitutions_RM -.->|proposedSameAs| Con_HelpSubstitutions_ESD
  Con_HelpPreparationStep_RM["Help Preparation step"]
  Con_HelpPreparationStep_RM -.->|proposedSameAs| Con_HelpPreparationStep_ESD
  Con_HelpRequestIngredients -.->|proposedSameAs| Con_HelpWithIngredients
  Story_US_CA_02["Help with Ingredients"]
  Story_US_CA_02 -.->|proposedSameAs| Con_HelpWithIngredients
  Con_HelpRequestPreparationStep -.->|proposedSameAs| Con_HelpForMealPreparationStep
  Story_US_CA_03["Help for Meal Preparation"]
  Story_US_CA_03 -.->|proposedSameAs| Con_HelpForMealPreparationStep
  Con_RecipeIngredient_RM["Recipe Ingredient"]
  Con_RecipeIngredient_RM -.->|proposedSameAs| Con_Ingredient
  Cmd_RequestHelpCatastrophe["Request help Catastrophe"]
  Cmd_RequestHelpCatastrophe -.->|proposedSameAs| Cmd_RequestHelpMealPlan
  Cmd_RequestHelpIngredients["Request help ingredients"]
  Cmd_RequestHelpIngredients -.->|proposedSameAs| Cmd_RequestHelpMealPlan
  Cmd_RequestHelpPreparationStep["Request help Preparation step"]
  Cmd_RequestHelpPreparationStep -.->|proposedSameAs| Cmd_RequestHelpMealPlan
  Story_US_CA_01 -.->|proposedSameAs| Cmd_RequestHelpMealPlan
  R_ESD_HelpSubstitutionsProviders["Help Substitutions can be provided by community, or…"]
  R_ESD_HelpPrepStepProviders["Help Preparation step can be provided by community,…"]
  R_ESD_HelpSubstitutionsProviders -.->|proposedSameAs| R_ESD_HelpPrepStepProviders
  R_EM03_R1["Help with a preparation step goes to the Community …"]
  R_EM03_R1 -.->|proposedSameAs| R_ESD_HelpPrepStepProviders
  R_EM04_R1["Catastrophe help goes to the Community and/or Grand…"]
  R_EM04_R1 -.->|proposedSameAs| R_ESD_HelpPrepStepProviders
  Story_US_CA_02 -.->|proposedSameAs| Cmd_RequestHelpIngredients
  Story_US_CA_03 -.->|proposedSameAs| Cmd_RequestHelpPreparationStep
  Story_US_CA_04 -.->|proposedSameAs| Cmd_RequestHelpCatastrophe
  Con_Note_EM["Note"]
  Con_Note["note"]
  Con_Note_EM -.->|proposedSameAs| Con_Note
  Con_PreparationStep_EM -.->|proposedSameAs| Con_RecipePreparationStep_RM
  R_EM01_R6["A Chef can review any Menu from the Grandma Avatar"]
  R_ESD_ChefReviewsGrandmaPlan["Chef can review a dinner plan of Grandma Avartar."]
  R_EM01_R6 -.->|proposedSameAs| R_ESD_ChefReviewsGrandmaPlan
  R_EM01_R4["A Cook picks a Chef by name and can have several op…"]
  R_ESD_ChefNeedsToBeSelected["Chef needs to be selected"]
  R_EM01_R4 -.->|proposedSameAs| R_ESD_ChefNeedsToBeSelected
  R_EM01_R7["An Answer is the complete Menu; the Cook accepts, r…"]
  R_EM01_R7 -.->|proposedSameAs| R_ESD_CookCanAcceptAnswer
  R_EM03_R7["The Cook can cancel an open request at any time, wi…"]
  R_EM03_R7 -.->|proposedSameAs| R_ESD_CookCanCancelOnTimeout
  R_EM02_R7["Unanswered after 24 h: cancelled; a provider not ye…"]
  R_ESD_SystemCancelsOnTimeout["System cancels request when answer takes too long"]
  R_EM02_R7 -.->|proposedSameAs| R_ESD_SystemCancelsOnTimeout
  R_EM03_R8["Unanswered after 12 h: cancelled; a provider not ye…"]
  R_EM03_R8 -.->|proposedSameAs| R_ESD_SystemCancelsOnTimeout
  R_EM04_R9["Unanswered: cancelled after 15 min (Community) or 5…"]
  R_EM04_R9 -.->|proposedSameAs| R_ESD_SystemCancelsOnTimeout
  R_EM01_R8["First request times out after 48 h or 24 h before t…"]
  R_EM01_R8 -.->|proposedSameAs| R_ESD_SystemCancelsOnTimeout
  R_EM02_R1["Help with Ingredients goes to the Community and/or …"]
  R_EM02_R1 -.->|proposedSameAs| R_ESD_HelpSubstitutionsProviders
  R_ESD_NoChefIngredientSubstitution["No Chef support for ingredient substitution"]
  R_EM02_R1 -.->|proposedSameAs| R_ESD_NoChefIngredientSubstitution
  R_ESD_NoChefPrepStep["No Chef support for Preparation step preparation st…"]
  R_EM03_R1 -.->|proposedSameAs| R_ESD_NoChefPrepStep
  R_ESD_NoChefPrepStepCatastrophe["No Chef support for Preparation step Catastrophe"]
  R_EM04_R1 -.->|proposedSameAs| R_ESD_NoChefPrepStepCatastrophe
  R_EM04_R7["Notes are kept and shown on future requests"]
  R_EM03_R6["Notes are kept and shown on future requests for the…"]
  R_EM04_R7 -.->|proposedSameAs| R_EM03_R6
  Del_DirectOrdering -->|realises| Imp_Shopping
  Del_KitchenToolOrdering -->|realises| Imp_Shopping
  Del_CookingClub -->|realises| Imp_Community
  Del_Content -->|realises| Imp_Community
  Del_Rating -->|realises| Imp_Community
  Del_MealChooser -->|realises| Imp_EasyToFindRecipes
  Del_AIProposals -->|realises| Imp_EasyToFindRecipes
  Del_Planner -->|realises| Imp_EasyToFindRecipes
  Del_MealChooser -->|realises| Imp_Budget
  Del_AIProposals -->|realises| Imp_Budget
  Del_Planner -->|realises| Imp_Budget
  Del_Timer -->|realises| Imp_CookingSupport
  Del_GrandmaGrandpaAI -->|realises| Imp_CookingSupport
  Del_FamousChefsPartner -->|realises| Imp_CookingSkillLearning
  Del_CookbookPublishing -->|realises| Imp_CookbookPublishing
  Del_NutritionRequirementManagement -->|realises| Imp_FollowsDietryPlans
  Del_MemberManagement -->|realises| Imp_ConvertToPaidPlan
  Imp_PaidMemberRenews["paid member renews"]
  Del_MemberManagement -->|realises| Imp_PaidMemberRenews
  Imp_SeePremiumContent["see premium content"]
  Del_PaywallForPremiumContent -->|realises| Imp_SeePremiumContent
  Imp_PayForAds["pay for ads"]
  Del_AdsManagement -->|realises| Imp_PayForAds
  Del_Timer -->|realises| Imp_SupportsUnexperiencedMembers
  Del_GrandmaGrandpaAI -->|realises| Imp_SupportsUnexperiencedMembers
  Imp_CookbooksMakeCurious["Cookbooks make curious"]
  Del_CookbookPublishing -->|realises| Imp_CookbooksMakeCurious
  Del_MemberManagement -->|realises| Imp_FollowCooks
  Imp_Shopping -->|towardsGoal| Goal_Larder
  Imp_Community -->|towardsGoal| Goal_Larder
  Imp_EasyToFindRecipes -->|towardsGoal| Goal_Larder
  Imp_CookingSupport -->|towardsGoal| Goal_Larder
  Imp_Budget -->|towardsGoal| Goal_Larder
  Imp_CookingSkillLearning -->|towardsGoal| Goal_Larder
  Imp_CookbookPublishing -->|towardsGoal| Goal_Larder
  Imp_FollowsDietryPlans -->|towardsGoal| Goal_Larder
  Imp_SupportsUnexperiencedMembers -->|towardsGoal| Goal_Larder
  Imp_CookbooksMakeCurious -->|towardsGoal| Goal_Larder
  Imp_FollowCooks -->|towardsGoal| Goal_Larder
  Imp_ConvertToPaidPlan -->|towardsGoal| Goal_Larder
  Imp_PaidMemberRenews -->|towardsGoal| Goal_Larder
  Imp_SeePremiumContent -->|towardsGoal| Goal_Larder
  Imp_PayForAds -->|towardsGoal| Goal_Larder
  Sen_A_01["Cook plans Dinner with Parents in Law"]
  Sen_A_01 -->|mentions| Cmd_Plans
  Sen_D_02["Community Administrator plans Competition"]
  Sen_D_02 -->|mentions| Cmd_Plans
  Sen_A_01 -->|mentions| Con_Dinner
  Sen_A_04["Chef provides Help to plan Dinner"]
  Sen_A_04 -->|mentions| Con_Dinner
  Sen_A_01 -->|mentions| Act_ParentsInLaw
  Sen_A_02["Cook needs Help for Meal Planning"]
  Cmd_Needs["needs"]
  Sen_A_02 -->|mentions| Cmd_Needs
  Sen_B_02["Cook needs Help with Ingredients"]
  Sen_B_02 -->|mentions| Cmd_Needs
  Sen_C_02["Cook needs Help for Meal Preparation Step"]
  Sen_C_02 -->|mentions| Cmd_Needs
  Sen_A_02 -->|mentions| Con_Help
  Sen_A_03["Cook asks Chef for Help"]
  Sen_A_03 -->|mentions| Con_Help
  Sen_A_04 -->|mentions| Con_Help
  Sen_B_02 -->|mentions| Con_Help
  Sen_B_03["Cook asks Community for Help with Ingredients"]
  Sen_B_03 -->|mentions| Con_Help
  Sen_B_04["Community provides Help with Ingredients Substitutes"]
  Sen_B_04 -->|mentions| Con_Help
  Sen_C_02 -->|mentions| Con_Help
  Sen_C_03["Cook asks Grandma Avatar for Help with Meal Prepara…"]
  Sen_C_03 -->|mentions| Con_Help
  Sen_C_04["Grandma Avatar provides Help with Meal Preparation …"]
  Sen_C_04 -->|mentions| Con_Help
  Con_Community -->|mentions| Con_Help
  Con_GrandmaAvatar -->|mentions| Con_Help
  Con_Thanks -->|mentions| Con_Help
  Sen_E_03["Cook asks Grandma Avatar for Help with Pictures"]
  Sen_E_03 -->|mentions| Con_Help
  Sen_E_04["Grandma Avatar provides Help to rescue Meal"]
  Sen_E_04 -->|mentions| Con_Help
  Con_Chef -->|mentions| Con_Help
  Msg_APC_CA_In_HelpProvided["receives Help provided (payload help)"]
  Msg_APC_CA_In_HelpProvided -->|mentions| Con_Help
  Msg_APC_CA_Out_HelpProvided["sends Help provided (payload help)"]
  Msg_APC_CA_Out_HelpProvided -->|mentions| Con_Help
  R_ChefHelpOnlyForRequester -->|mentions| Con_Help
  R_OnlyProviderIsAllowedTo["Only provider is allowed to"]
  R_OnlyProviderIsAllowedTo -->|mentions| Con_Help
  Msg_APC_CAS_06["GET /helps"]
  Msg_APC_CAS_06 -->|mentions| Con_Help
  Msg_APC_CAS_07["POST /helps"]
  Msg_APC_CAS_07 -->|mentions| Con_Help
  Msg_APC_CAS_08 -->|mentions| Con_Help
  Msg_APC_CAS_09["PATCH /helps/{helpId}"]
  Msg_APC_CAS_09 -->|mentions| Con_Help
  Msg_APC_CAS_10["DELETE /helps/{helpId}"]
  Msg_APC_CAS_10 -->|mentions| Con_Help
  R_HR_AnsweredNeedsHelp["At least one Help must answer it"]
  R_HR_AnsweredNeedsHelp -->|mentions| Con_Help
  Msg_APC_GA_Out_HelpProvided["sends Help provided (payload Help)"]
  Msg_APC_GA_Out_HelpProvided -->|mentions| Con_Help
  VP_ManagesMedia["Manages media to be used in recipes, help requests,…"]
  VP_ManagesMedia -->|mentions| Con_Help
  Con_Help_LinkType -->|mentions| Con_Help
  Q_ThanksRecipients["Who can a thanks go to — and is it still for a Help?"]
  Q_ThanksRecipients -->|mentions| Con_Help
  Msg_API_CA_Pub_HelpProvided["publishes HelpProvided"]
  Msg_API_CA_Pub_HelpProvided -->|mentions| Con_Help
  R_API_ChefHelpOnlyForRequester -->|mentions| Con_Help
  Msg_CM3_15_Sharing_CookingAssistance["Sharing → Cooking Assistance: GET Help"]
  Msg_CM3_15_Sharing_CookingAssistance -->|mentions| Con_Help
  R_HR2_AnsweredCanStillBeAnswered["Answered help requests can be still answered"]
  R_HR2_AnsweredCanStillBeAnswered -->|mentions| Con_Help
  Sen_A_02 -->|mentions| Con_MealPlanning
  Cmd_Asks["asks"]
  Sen_A_03 -->|mentions| Cmd_Asks
  Sen_B_03 -->|mentions| Cmd_Asks
  Sen_C_03 -->|mentions| Cmd_Asks
  Sen_E_03 -->|mentions| Cmd_Asks
  Sen_A_03 -->|mentions| Act_Chef
  Sen_A_06a["Cook thanks Chef"]
  Sen_A_06a -->|mentions| Act_Chef
  Ev_HelpProvided["Help provided"]
  Ev_HelpProvided -->|mentions| Act_Chef
  R_ESD_ChefNeedsToBeSelected -->|mentions| Act_Chef
  R_ESD_OnlyPremiumAskChef -->|mentions| Act_Chef
  R_ESD_ChefOnlyWhenPremium -->|mentions| Act_Chef
  R_ESD_ChefReviewsGrandmaPlan -->|mentions| Act_Chef
  R_ESD_HelpMealPlanProviders -->|mentions| Act_Chef
  R_ESD_NoChefPrepStepCatastrophe -->|mentions| Act_Chef
  R_ESD_NoChefIngredientSubstitution -->|mentions| Act_Chef
  R_ESD_NoChefPrepStep -->|mentions| Act_Chef
  Story_US_CA_01 -->|mentions| Act_Chef
  Story_US_CA_01a["Request a Menu from a Chef"]
  Story_US_CA_01a -->|mentions| Act_Chef
  Story_US_CA_01b["Answer and decide"]
  Story_US_CA_01b -->|mentions| Act_Chef
  Story_US_CA_01c["Deadlines and resets"]
  Story_US_CA_01c -->|mentions| Act_Chef
  Q_Run_ChefAvailability["How are Chef availability and time zone obtained, a…"]
  Q_Run_ChefAvailability -->|mentions| Act_Chef
  Sen_A_04 -->|mentions| Cmd_Provides
  Sen_B_04 -->|mentions| Cmd_Provides
  Sen_C_04 -->|mentions| Cmd_Provides
  Sen_E_04 -->|mentions| Cmd_Provides
  Sen_A_05a["Cook prepares Meal"]
  Sen_A_05a -->|mentions| Cmd_Prepares
  Sen_B_01["Cook prepares Meal"]
  Sen_B_01 -->|mentions| Cmd_Prepares
  Sen_B_05a["Cook prepares Meal"]
  Sen_B_05a -->|mentions| Cmd_Prepares
  Sen_C_01["Cook prepares Meal"]
  Sen_C_01 -->|mentions| Cmd_Prepares
  Sen_C_05a["Cook prepares Meal"]
  Sen_C_05a -->|mentions| Cmd_Prepares
  Sen_D_04b2a["Cook prepares Meal"]
  Sen_D_04b2a -->|mentions| Cmd_Prepares
  Sen_E_01["Cook prepares Meal"]
  Sen_E_01 -->|mentions| Cmd_Prepares
  Sen_A_05a -->|mentions| Con_Meal
  Sen_B_01 -->|mentions| Con_Meal
  Sen_B_05a -->|mentions| Con_Meal
  Sen_C_01 -->|mentions| Con_Meal
  Sen_C_05a -->|mentions| Con_Meal
  Con_Cook -->|mentions| Con_Meal
  Con_HelpRequest -->|mentions| Con_Meal
  Sen_D_04b2a -->|mentions| Con_Meal
  Sen_D_05a["Other cooks rate Meal"]
  Sen_D_05a -->|mentions| Con_Meal
  Sen_E_01 -->|mentions| Con_Meal
  Sen_E_02a["Cook burns Meal"]
  Sen_E_02a -->|mentions| Con_Meal
  Sen_E_04 -->|mentions| Con_Meal
  Sen_E_05a["Cook rescues Meal"]
  Sen_E_05a -->|mentions| Con_Meal
  Con_Course -->|mentions| Con_Meal
  Sen_A_05b["Cook (prepares Meal) and takes Pictures"]
  Sen_A_05b -->|mentions| Cmd_Takes
  Sen_B_05b["Cook (prepares Meal) and takes Pictures"]
  Sen_B_05b -->|mentions| Cmd_Takes
  Sen_C_05b["Cook (prepares Meal) and takes Pictures"]
  Sen_C_05b -->|mentions| Cmd_Takes
  Sen_E_02b["Cook (burns Meal) and takes Pictures"]
  Sen_E_02b -->|mentions| Cmd_Takes
  Sen_E_05b["Cook (rescues Meal) and takes Pictures"]
  Sen_E_05b -->|mentions| Cmd_Takes
  Sen_A_05b -->|mentions| Con_Pictures
  Sen_A_06b["Cook (thanks Chef) and shares Pictures with Communi…"]
  Sen_A_06b -->|mentions| Con_Pictures
  Sen_B_05b -->|mentions| Con_Pictures
  Sen_B_06b["Cook (thanks Community) and shares Pictures with Co…"]
  Sen_B_06b -->|mentions| Con_Pictures
  Sen_C_05b -->|mentions| Con_Pictures
  Sen_C_06b["Cook (thanks Grandma Avatar) and shares Pictures wi…"]
  Sen_C_06b -->|mentions| Con_Pictures
  Sen_E_02b -->|mentions| Con_Pictures
  Sen_E_03 -->|mentions| Con_Pictures
  Sen_E_05b -->|mentions| Con_Pictures
  Sen_E_06b["Cook (thanks Grandma) and shares Pictures with Comm…"]
  Sen_E_06b -->|mentions| Con_Pictures
  Ev_PicturesTaken["Pictures taken"]
  Ev_PicturesTaken -->|mentions| Con_Pictures
  Msg_CM_07_Media_CookingAssistance["Media → Cooking Assistance: Pictures"]
  Msg_CM_07_Media_CookingAssistance -->|mentions| Con_Pictures
  Msg_CM_11_Media_Sharing["Media → Sharing: Pictures"]
  Msg_CM_11_Media_Sharing -->|mentions| Con_Pictures
  Msg_CM2_07_Media_CookingAssistance["Media → Cooking Assistance: GET Pictures"]
  Msg_CM2_07_Media_CookingAssistance -->|mentions| Con_Pictures
  Msg_CM2_11_Sharing_Media["Sharing → Media: GET Pictures"]
  Msg_CM2_11_Sharing_Media -->|mentions| Con_Pictures
  Sen_A_06a -->|mentions| Cmd_Thanks
  Sen_B_06a["Cook thanks Community"]
  Sen_B_06a -->|mentions| Cmd_Thanks
  Sen_C_06a["Cook thanks Grandma Avatar"]
  Sen_C_06a -->|mentions| Cmd_Thanks
  Sen_E_06a["Cook thanks Grandma"]
  Sen_E_06a -->|mentions| Cmd_Thanks
  Cmd_Shares["shares"]
  Sen_A_06b -->|mentions| Cmd_Shares
  Sen_B_06b -->|mentions| Cmd_Shares
  Sen_C_06b -->|mentions| Cmd_Shares
  Sen_D_04b2b["Cook (prepares Meal) and shares online"]
  Sen_D_04b2b -->|mentions| Cmd_Shares
  Sen_D_05b["Other cooks (rate Meal) and share online"]
  Sen_D_05b -->|mentions| Cmd_Shares
  Sen_E_06b -->|mentions| Cmd_Shares
  Sen_A_06b -->|mentions| Act_Community
  Sen_B_03 -->|mentions| Act_Community
  Sen_B_06a -->|mentions| Act_Community
  Sen_B_06b -->|mentions| Act_Community
  Sen_C_06b -->|mentions| Act_Community
  Sen_E_06b -->|mentions| Act_Community
  R_ESD_HelpMealPlanProviders -->|mentions| Act_Community
  R_ESD_HelpPrepStepProviders -->|mentions| Act_Community
  R_ESD_HelpSubstitutionsProviders -->|mentions| Act_Community
  Story_US_CA_03 -->|mentions| Act_Community
  Story_US_CA_02 -->|mentions| Act_Community
  Story_US_CA_04 -->|mentions| Act_Community
  Sen_B_02 -->|mentions| Con_Ingredients
  Sen_B_03 -->|mentions| Con_Ingredients
  Ev_IngredientsSubstituted["Ingredients substituted"]
  Ev_IngredientsSubstituted -->|mentions| Con_Ingredients
  Msg_CM_02_MealPlanning_CookingAssistance["Meal Planning → Cooking Assistance: Menu, Ingredien…"]
  Msg_CM_02_MealPlanning_CookingAssistance -->|mentions| Con_Ingredients
  Sen_B_04 -->|mentions| Con_IngredientsSubstitutes
  Sen_C_02 -->|mentions| Con_MealPreparationStep
  Sen_C_03 -->|mentions| Con_MealPreparationStep
  Sen_C_04 -->|mentions| Con_MealPreparationStep
  Sen_C_03 -->|mentions| Act_GrandmaAvatar
  Sen_C_06a -->|mentions| Act_GrandmaAvatar
  Sen_E_03 -->|mentions| Act_GrandmaAvatar
  Sen_E_06a -->|mentions| Act_GrandmaAvatar
  Ev_HelpProvided -->|mentions| Act_GrandmaAvatar
  R_ESD_ChefReviewsGrandmaPlan -->|mentions| Act_GrandmaAvatar
  R_ESD_HelpMealPlanProviders -->|mentions| Act_GrandmaAvatar
  R_ESD_HelpPrepStepProviders -->|mentions| Act_GrandmaAvatar
  R_ESD_HelpSubstitutionsProviders -->|mentions| Act_GrandmaAvatar
  Story_US_CA_03 -->|mentions| Act_GrandmaAvatar
  Story_US_CA_02 -->|mentions| Act_GrandmaAvatar
  Story_US_CA_04 -->|mentions| Act_GrandmaAvatar
  Con_Meal -->|mentions| Con_Recipe
  Sen_D_03["Community Administrator selects Recipe for Preparat…"]
  Sen_D_03 -->|mentions| Con_Recipe
  Ev_RecipeSelected["Recipe selected"]
  Ev_RecipeSelected -->|mentions| Con_Recipe
  Ev_IngredientsMissing["Ingredients missing"]
  Ev_IngredientsMissing -->|mentions| Con_Recipe
  Ev_IngredientsSubstituted -->|mentions| Con_Recipe
  Ev_MealPreparationStarted["Meal preparation started"]
  Ev_MealPreparationStarted -->|mentions| Con_Recipe
  Ev_StepUnclear["Step unclear"]
  Ev_StepUnclear -->|mentions| Con_Recipe
  Ev_CatastropheHappened -->|mentions| Con_Recipe
  Ev_HelpRequested -->|mentions| Con_Recipe
  Ev_MealPrepared["Meal prepared"]
  Ev_MealPrepared -->|mentions| Con_Recipe
  Msg_CM_01_RecipeCatalog_MealPlanning["Recipe Catalog → Meal Planning: Recipe"]
  Msg_CM_01_RecipeCatalog_MealPlanning -->|mentions| Con_Recipe
  Msg_CM_02_MealPlanning_CookingAssistance -->|mentions| Con_Recipe
  Msg_CM_09_MealPreparation_CookingAssistance["Meal Preparation → Cooking Assistance: Menu (RM), R…"]
  Msg_CM_09_MealPreparation_CookingAssistance -->|mentions| Con_Recipe
  Msg_CM_10_MealPlanning_MealPreparation["Meal Planning → Meal Preparation: Recipe, Menu"]
  Msg_CM_10_MealPlanning_MealPreparation -->|mentions| Con_Recipe
  Msg_CM2_01_RecipeCatalog_MealPlanning["Recipe Catalog → Meal Planning: GET Recipe"]
  Msg_CM2_01_RecipeCatalog_MealPlanning -->|mentions| Con_Recipe
  Msg_CM2_02_MealPlanning_CookingAssistance["Meal Planning → Cooking Assistance: POST Menu (RM),…"]
  Msg_CM2_02_MealPlanning_CookingAssistance -->|mentions| Con_Recipe
  Msg_CM2_09_MealPreparation_CookingAssistance["Meal Preparation → Cooking Assistance: POST Menu (R…"]
  Msg_CM2_09_MealPreparation_CookingAssistance -->|mentions| Con_Recipe
  VP_ManagesMedia -->|mentions| Con_Recipe
  Con_Recipe_LinkType -->|mentions| Con_Recipe
  R_RC_OnlyOwnerCanChange -->|mentions| Con_Recipe
  R_RC_OnlyOwnerCanDelete -->|mentions| Con_Recipe
  Msg_APC_RC_02["POST /recipes"]
  Msg_APC_RC_02 -->|mentions| Con_Recipe
  Msg_APC_RC_03["GET /recipes/{recipeId}"]
  Msg_APC_RC_03 -->|mentions| Con_Recipe
  Msg_APC_RC_04["PATCH /recipes/{recipeId}"]
  Msg_APC_RC_04 -->|mentions| Con_Recipe
  Msg_ESD_RecipeToHelpRequest["Recipe Catalog → Cooking Assistance: Recipe"]
  Msg_ESD_RecipeToHelpRequest -->|mentions| Con_Recipe
  Msg_ESD_RecipeToHelpRequestCatastrophe["Recipe Catalog → Cooking Assistance: Recipe (catast…"]
  Msg_ESD_RecipeToHelpRequestCatastrophe -->|mentions| Con_Recipe
  R_EM03_R2["A request can only have one step: one numbered step…"]
  R_EM03_R2 -->|mentions| Con_Recipe
  R_EM04_R2["A request describes one catastrophe with one dish; …"]
  R_EM04_R2 -->|mentions| Con_Recipe
  Con_Community -->|mentions| Con_Cook
  Ev_CookRegistered["Cook registered"]
  Ev_CookRegistered -->|mentions| Con_Cook
  R_OnlyWhenCookDeregisters -->|mentions| Con_Cook
  Msg_APC_CP_01["GET /cooks"]
  Msg_APC_CP_01 -->|mentions| Con_Cook
  Msg_APC_CP_02["POST /cooks"]
  Msg_APC_CP_02 -->|mentions| Con_Cook
  Msg_APC_CP_03["GET /cooks/{cookId}"]
  Msg_APC_CP_03 -->|mentions| Con_Cook
  Msg_APC_CP_04["PATCH /cooks/{cookId}"]
  Msg_APC_CP_04 -->|mentions| Con_Cook
  Msg_APC_CP_05["DELETE /cooks/{cookId}"]
  Msg_APC_CP_05 -->|mentions| Con_Cook
  Con_Cook -->|mentions| Con_HelpRequest
  Con_Help -->|mentions| Con_HelpRequest
  Ev_HelpRequested -->|mentions| Con_HelpRequest
  Msg_CM_04_CookingAssistance_GrandmaAvatarAI["Cooking Assistance → Grandma Avatar AI: Help request"]
  Msg_CM_04_CookingAssistance_GrandmaAvatarAI -->|mentions| Con_HelpRequest
  Msg_CM_06_CookingAssistance_Notification["Cooking Assistance → Notification: Help request, He…"]
  Msg_CM_06_CookingAssistance_Notification -->|mentions| Con_HelpRequest
  Msg_CM2_02_MealPlanning_CookingAssistance -->|mentions| Con_HelpRequest
  Msg_CM2_04_CookingAssistance_GrandmaAvatarAI["Cooking Assistance → Grandma Avatar AI: Help reques…"]
  Msg_CM2_04_CookingAssistance_GrandmaAvatarAI -->|mentions| Con_HelpRequest
  Msg_CM2_06_CookingAssistance_Notification["Cooking Assistance → Notification: Help requested (…"]
  Msg_CM2_06_CookingAssistance_Notification -->|mentions| Con_HelpRequest
  Msg_CM2_09_MealPreparation_CookingAssistance -->|mentions| Con_HelpRequest
  Cap_CooksCreateHelpRequestsAndSelectProviders["Cooks can create help requests and select who can a…"]
  Cap_CooksCreateHelpRequestsAndSelectProviders -->|mentions| Con_HelpRequest
  Ev_HelpRequestCreated -->|mentions| Con_HelpRequest
  Msg_APC_CA_Out_HelpRequestCreated["sends Help request created (payload help Request)"]
  Msg_APC_CA_Out_HelpRequestCreated -->|mentions| Con_HelpRequest
  R_OnlyRequesterIsAllowedTo["Only requester is allowed to"]
  R_OnlyRequesterIsAllowedTo -->|mentions| Con_HelpRequest
  R_OnlyInStatusOpen -->|mentions| Con_HelpRequest
  Msg_APC_CAS_01["GET /help-requests"]
  Msg_APC_CAS_01 -->|mentions| Con_HelpRequest
  Msg_APC_CAS_02 -->|mentions| Con_HelpRequest
  Msg_APC_CAS_03 -->|mentions| Con_HelpRequest
  Msg_APC_CAS_04["PATCH /help-requests/{helpRequestId}"]
  Msg_APC_CAS_04 -->|mentions| Con_HelpRequest
  Msg_APC_CAS_05 -->|mentions| Con_HelpRequest
  R_HR_ChefSupportOnlyForMenuProposal -->|mentions| Con_HelpRequest
  R_HR_RecipeMandatoryForPSEAndIS["Mandatory — Preparation Step Explanation — Ingredie…"]
  R_HR_RecipeMandatoryForPSEAndIS -->|mentions| Con_HelpRequest
  R_HR_HowToStepOnlyForPSE["Only for type — Preparation Step Explanation"]
  R_HR_HowToStepOnlyForPSE -->|mentions| Con_HelpRequest
  R_HR_IngredientsOnlyForIS["Only for type — Ingredient Substitute"]
  R_HR_IngredientsOnlyForIS -->|mentions| Con_HelpRequest
  R_HR_ChefHelpExclusive["Chef help is porovided exclusively"]
  R_HR_ChefHelpExclusive -->|mentions| Con_HelpRequest
  R_HR_ChefOnlyForMenuProposal["Only for type — Menu proposal"]
  R_HR_ChefOnlyForMenuProposal -->|mentions| Con_HelpRequest
  R_HR_AnsweredNeedsHelp -->|mentions| Con_HelpRequest
  Msg_APC_GA_In_HelpRequested["receives Help requested (payload Help request)"]
  Msg_APC_GA_In_HelpRequested -->|mentions| Con_HelpRequest
  VP_ManagesMedia -->|mentions| Con_HelpRequest
  Con_HelpRequest_LinkType -->|mentions| Con_HelpRequest
  Msg_APC_NOT_In_HelpRequested["receives Help requested (payload Help request)"]
  Msg_APC_NOT_In_HelpRequested -->|mentions| Con_HelpRequest
  R_HelpRequestsGoToCommunityOrChef["Help requests go to whole community or Chef"]
  R_HelpRequestsGoToCommunityOrChef -->|mentions| Con_HelpRequest
  Msg_API_CA_Pub_HelpRequestCreated["publishes HelpRequestCreated"]
  Msg_API_CA_Pub_HelpRequestCreated -->|mentions| Con_HelpRequest
  R_API_DeleteHelpRequestOnlyOpen["A help request can be deleted only by its requester…"]
  R_API_DeleteHelpRequestOnlyOpen -->|mentions| Con_HelpRequest
  Q_ContractLimitsDiffer["Whose text limits hold for help payloads?"]
  Q_ContractLimitsDiffer -->|mentions| Con_HelpRequest
  Q_ESD_FourBoardsOneProcess["One help process with a type, or four processes?"]
  Q_ESD_FourBoardsOneProcess -->|mentions| Con_HelpRequest
  Q_EM_OccasionInHelpRequest["Where does the Occasion live on a Menu help request?"]
  Q_EM_OccasionInHelpRequest -->|mentions| Con_HelpRequest
  Slice_B3_S01["B3-S01 — Request help Preparation step (RequestHelp…"]
  Slice_B3_S01 -->|mentions| Con_HelpRequest
  Slice_B3_S02["B3-S02 — Provide Help (preparation step)"]
  Slice_B3_S02 -->|mentions| Con_HelpRequest
  Slice_B3_S03["B3-S03 — Cancel help request"]
  Slice_B3_S03 -->|mentions| Con_HelpRequest
  Slice_B3_S04["B3-S04 — Accept help"]
  Slice_B3_S04 -->|mentions| Con_HelpRequest
  Slice_B3_S05["B3-S05 — Reject help"]
  Slice_B3_S05 -->|mentions| Con_HelpRequest
  Slice_B3_S06["B3-S06 — Time out help request (TimeOutDueHelpReque…"]
  Slice_B3_S06 -->|mentions| Con_HelpRequest
  Slice_B2_S01["B2-S01 — Request help ingredients (RequestHelpWithI…"]
  Slice_B2_S01 -->|mentions| Con_HelpRequest
  Slice_B2_S02["B2-S02 — Provide Help (substitutions)"]
  Slice_B2_S02 -->|mentions| Con_HelpRequest
  Slice_B4_S01["B4-S01 — Request help Catastrophe (RequestHelpWithC…"]
  Slice_B4_S01 -->|mentions| Con_HelpRequest
  Slice_B4_S02["B4-S02 — Provide Help (catastrophe)"]
  Slice_B4_S02 -->|mentions| Con_HelpRequest
  Slice_B1_S01["B1-S01 — Request help meal plan (RequestHelpWithMea…"]
  Slice_B1_S01 -->|mentions| Con_HelpRequest
  Slice_B1_S02["B1-S02 — Provide Help (Menu, Chef only)"]
  Slice_B1_S02 -->|mentions| Con_HelpRequest
  As_Impl_HelpEntityInHelpRequest["As_Impl_HelpEntityInHelpRequest"]
  As_Impl_HelpEntityInHelpRequest -->|mentions| Con_HelpRequest
  Con_Cook -->|mentions| Con_Thanks
  Ev_ThanksGiven["Thanks given"]
  Ev_ThanksGiven -->|mentions| Con_Thanks
  Con_Thanks_LinkType -->|mentions| Con_Thanks
  VP_ForTheMomentOnlyThanks["For the moment only thanks"]
  VP_ForTheMomentOnlyThanks -->|mentions| Con_Thanks
  Cap_ProvideThanksVisibleToCommunity -->|mentions| Con_Thanks
  R_SH_OnlyGiverAllowed -->|mentions| Con_Thanks
  Msg_APC_SH_02["POST /thanks"]
  Msg_APC_SH_02 -->|mentions| Con_Thanks
  Msg_APC_SH_03["GET /thanks/{thanksId}"]
  Msg_APC_SH_03 -->|mentions| Con_Thanks
  Msg_APC_SH_04["PATCH /thanks/{thanksId}"]
  Msg_APC_SH_04 -->|mentions| Con_Thanks
  Con_CorrelationId["correlationId"]
  Con_CorrelationId -->|mentions| Con_Thanks
  Con_HelpRequest -->|mentions| Con_Community
  Con_Thanks -->|mentions| Con_Community
  R_HelpRequestsGoToCommunityOrChef -->|mentions| Con_Community
  Cap_ProvideThanksVisibleToCommunity -->|mentions| Con_Community
  Q_ThanksRecipients -->|mentions| Con_Community
  Con_HelpRequest -->|mentions| Con_GrandmaAvatar
  Con_Thanks -->|mentions| Con_GrandmaAvatar
  Con_HelpRequest -->|mentions| Con_Picture
  Con_Help -->|mentions| Con_Picture
  Con_Thanks -->|mentions| Con_Picture
  Con_Help -->|mentions| Con_IngredientSubstitute
  VP_AIProvidedHelp["AI provided help for catastrophe, substitutes, meal…"]
  VP_AIProvidedHelp -->|mentions| Con_IngredientSubstitute
  Con_Help -->|mentions| Con_PreparationStepExplanation
  VP_AIProvidedHelp -->|mentions| Con_PreparationStepExplanation
  Con_Answer["answer"]
  Con_Answer -->|mentions| Con_PreparationStepExplanation
  Con_Help -->|mentions| Con_StepsToMitigateCatastrophe
  Con_IngredientSubstitute -->|mentions| Con_HelpWithIngredients
  Con_PreparationStepExplanation -->|mentions| Con_HelpForMealPreparationStep
  Con_StepsToMitigateCatastrophe -->|mentions| Con_MealPreparationCatastrophe
  VP_AIProvidedHelp -->|mentions| Con_MealPreparationCatastrophe
  Sen_D_01["Cook wnat to compare Meal Preparation Skill with ot…"]
  Cmd_WnatToCompare["wnat to compare"]
  Sen_D_01 -->|mentions| Cmd_WnatToCompare
  Sen_D_01 -->|mentions| Con_MealPreparationSkill
  Sen_D_01 -->|mentions| Act_Cooks_DS
  Sen_D_02 -->|mentions| Con_Competition
  Sen_D_03b2["Cook registers for Competition"]
  Sen_D_03b2 -->|mentions| Con_Competition
  Cmd_Selects["selects"]
  Sen_D_03 -->|mentions| Cmd_Selects
  Sen_D_03 -->|mentions| Con_Preparation
  Cmd_RegistersFor["registers for"]
  Sen_D_03b2 -->|mentions| Cmd_RegistersFor
  Sen_D_04["Community Administrator findes Other cooks for Rati…"]
  Cmd_Findes["findes"]
  Sen_D_04 -->|mentions| Cmd_Findes
  Sen_D_04 -->|mentions| Act_OtherCooks
  Sen_D_04 -->|mentions| Con_Rating
  Con_Online["online"]
  Sen_D_04b2b -->|mentions| Con_Online
  Sen_D_05b -->|mentions| Con_Online
  Cmd_Rate["rate"]
  Sen_D_05a -->|mentions| Cmd_Rate
  Sen_D_06["Community Administrator crowns Winner with Highest …"]
  Cmd_Crowns["crowns"]
  Sen_D_06 -->|mentions| Cmd_Crowns
  Act_Winner["Winner"]
  Sen_D_06 -->|mentions| Act_Winner
  Con_HighestRate["Highest rate"]
  Sen_D_06 -->|mentions| Con_HighestRate
  Cmd_Burns["burns"]
  Sen_E_02a -->|mentions| Cmd_Burns
  Sen_E_05a -->|mentions| Cmd_Rescues
  Ev_CookRegistered -->|mentions| Act_User
  Ev_CookRegistered -->|mentions| Con_User_RM
  Msg_CM2_13_CookProfile_ConsentManagement["Cook Profile → Consent Management: POST Cook (RM), …"]
  Msg_CM2_13_CookProfile_ConsentManagement -->|mentions| Con_User_RM
  Msg_APC_CP_02 -->|mentions| Con_User_RM
  Ev_DinnerPlanned["Dinner planned"]
  Ev_DinnerPlanned -->|mentions| Act_Cook_DS
  Ev_RecipesSearched["Recipes searched"]
  Ev_RecipesSearched -->|mentions| Act_Cook_DS
  Ev_RecipeSelected -->|mentions| Act_Cook_DS
  Ev_IngredientsMissing -->|mentions| Act_Cook_DS
  Ev_MealPlanningStalled["Meal planning stalled"]
  Ev_MealPlanningStalled -->|mentions| Act_Cook_DS
  Ev_HelpRequested -->|mentions| Act_Cook_DS
  Ev_IngredientsSubstituted -->|mentions| Act_Cook_DS
  Ev_PlanSetteled -->|mentions| Act_Cook_DS
  Ev_MealPreparationStarted -->|mentions| Act_Cook_DS
  Ev_StepUnclear -->|mentions| Act_Cook_DS
  Ev_CatastropheHappened -->|mentions| Act_Cook_DS
  Ev_PicturesTaken -->|mentions| Act_Cook_DS
  Ev_StepCompeteted["Step competeted"]
  Ev_StepCompeteted -->|mentions| Act_Cook_DS
  Ev_MealRescued -->|mentions| Act_Cook_DS
  Ev_MealPrepared -->|mentions| Act_Cook_DS
  Ev_ThanksGiven -->|mentions| Act_Cook_DS
  R_ESD_CookCannotAnswerOwn["Cook cannot answer their own request"]
  R_ESD_CookCannotAnswerOwn -->|mentions| Act_Cook_DS
  R_ESD_CookCanAcceptAnswer -->|mentions| Act_Cook_DS
  R_ESD_CookCanCancelOnTimeout -->|mentions| Act_Cook_DS
  Story_US_CA_01 -->|mentions| Act_Cook_DS
  Story_US_CA_03 -->|mentions| Act_Cook_DS
  Story_US_CA_02 -->|mentions| Act_Cook_DS
  Story_US_CA_04 -->|mentions| Act_Cook_DS
  Story_US_CA_01a -->|mentions| Act_Cook_DS
  Story_US_CA_01b -->|mentions| Act_Cook_DS
  Story_US_CA_01c -->|mentions| Act_Cook_DS
  Ev_DinnerPlanned -->|mentions| Con_Guests
  Ev_MealPlanningStalled -->|mentions| Con_Guests
  Ev_DinnerPlanned -->|mentions| Con_Menu
  Con_Dinner -->|mentions| Con_Menu
  Msg_CM_02_MealPlanning_CookingAssistance -->|mentions| Con_Menu
  Msg_CM_10_MealPlanning_MealPreparation -->|mentions| Con_Menu
  Story_US_CA_01 -->|mentions| Con_Menu
  R_EM01_R7 -->|mentions| Con_Menu
  Ev_RecipesSearched -->|mentions| Con_RecipeCatalog
  Ev_MealPlanningStalled -->|mentions| Con_Menu_RM
  Ev_HelpRequested -->|mentions| Con_Menu_RM
  Ev_PlanSetteled -->|mentions| Con_Menu_RM
  Msg_CM_09_MealPreparation_CookingAssistance -->|mentions| Con_Menu_RM
  Msg_CM2_02_MealPlanning_CookingAssistance -->|mentions| Con_Menu_RM
  Msg_CM2_09_MealPreparation_CookingAssistance -->|mentions| Con_Menu_RM
  Ev_HelpRequested -->|mentions| Con_Ingredients_RM
  Msg_CM2_02_MealPlanning_CookingAssistance -->|mentions| Con_Ingredients_RM
  Msg_CM2_09_MealPreparation_CookingAssistance -->|mentions| Con_Ingredients_RM
  Ev_HelpProvided -->|mentions| Act_CommunityCook
  Ev_HelpProvided -->|mentions| Con_HelpRequest_RM
  Ev_HelpProvided -->|mentions| Con_HelpResponse
  Msg_CM_03_CookingAssistance_MealPlanning["Cooking Assistance → Meal Planning: Help response"]
  Msg_CM_03_CookingAssistance_MealPlanning -->|mentions| Con_HelpResponse
  Msg_CM_05_GrandmaAvatarAI_CookingAssistance["Grandma Avatar AI → Cooking Assistance: Help respon…"]
  Msg_CM_05_GrandmaAvatarAI_CookingAssistance -->|mentions| Con_HelpResponse
  Msg_CM_06_CookingAssistance_Notification -->|mentions| Con_HelpResponse
  Msg_CM_08_CookingAssistance_MealPreparation["Cooking Assistance → Meal Preparation: Help response"]
  Msg_CM_08_CookingAssistance_MealPreparation -->|mentions| Con_HelpResponse
  Msg_CM_12_MealPreparation_Sharing["Meal Preparation → Sharing: Help response"]
  Msg_CM_12_MealPreparation_Sharing -->|mentions| Con_HelpResponse
  Msg_CM2_03_CookingAssistance_MealPlanning["Cooking Assistance → Meal Planning: GET Help respon…"]
  Msg_CM2_03_CookingAssistance_MealPlanning -->|mentions| Con_HelpResponse
  Msg_CM2_05_GrandmaAvatarAI_CookingAssistance["Grandma Avatar AI → Cooking Assistance: Help provid…"]
  Msg_CM2_05_GrandmaAvatarAI_CookingAssistance -->|mentions| Con_HelpResponse
  Msg_CM2_06_CookingAssistance_Notification -->|mentions| Con_HelpResponse
  Msg_CM2_08_CookingAssistance_MealPreparation["Cooking Assistance → Meal Preparation: GET Help res…"]
  Msg_CM2_08_CookingAssistance_MealPreparation -->|mentions| Con_HelpResponse
  Msg_CM2_12_Sharing_MealPreparation["Sharing → Meal Preparation: GET Help response"]
  Msg_CM2_12_Sharing_MealPreparation -->|mentions| Con_HelpResponse
  Ev_IngredientsSubstituted -->|mentions| Con_HelpResponse_RM
  Ev_PlanSetteled -->|mentions| Con_HelpResponse_RM
  Ev_StepCompeteted -->|mentions| Con_HelpResponse_RM
  Ev_MealRescued -->|mentions| Con_HelpResponse_RM
  Ev_PlanSetteled -->|mentions| Con_MealPlan
  R_MealPlanCreatedEmpty["Meal plan can be created empty and then filled step…"]
  R_MealPlanCreatedEmpty -->|mentions| Con_MealPlan
  R_OnlyOwnerCanChange -->|mentions| Con_MealPlan
  R_OnlyOwnerCanDelete -->|mentions| Con_MealPlan
  Msg_APC_MPL_01["GET /meal-plans"]
  Msg_APC_MPL_01 -->|mentions| Con_MealPlan
  Msg_APC_MPL_02["POST /meal-plans"]
  Msg_APC_MPL_02 -->|mentions| Con_MealPlan
  Msg_APC_MPL_03["GET /meal-plans/{mealPlanId}"]
  Msg_APC_MPL_03 -->|mentions| Con_MealPlan
  Msg_APC_MPL_04["PATCH /meal-plans/{mealPlanId}"]
  Msg_APC_MPL_04 -->|mentions| Con_MealPlan
  Msg_APC_MPL_05["DELETE /meal-plans/{mealPlanId}"]
  Msg_APC_MPL_05 -->|mentions| Con_MealPlan
  Q_MealPlanCompleteness["Is a meal plan that lacks occasion, servings, meal …"]
  Q_MealPlanCompleteness -->|mentions| Con_MealPlan
  Ev_CatastropheHappened -->|mentions| Con_Catastrophe
  Ev_HelpRequested -->|mentions| Con_Catastrophe
  Story_US_CA_04 -->|mentions| Con_Catastrophe
  R_EM04_R2 -->|mentions| Con_Catastrophe
  Ev_HelpRequested -->|mentions| Con_Pictures_RM
  Ev_ThanksGiven -->|mentions| Con_Pictures_RM
  Msg_CM2_09_MealPreparation_CookingAssistance -->|mentions| Con_Pictures_RM
  Ev_ThanksGiven -->|mentions| Con_HelpProvider
  Cap_CooksCreateHelpRequestsAndSelectProviders -->|mentions| Con_HelpProvider
  R_ChefHelpOnlyForRequester -->|mentions| Con_HelpProvider
  R_OnlyProviderIsAllowedTo -->|mentions| Con_HelpProvider
  Msg_APC_CAS_06 -->|mentions| Con_HelpProvider
  Story_US_CA_02 -->|mentions| Con_HelpProvider
  Con_Menu -->|mentions| Con_Course
  Con_MealPlan -->|mentions| Con_Course
  R_MP_SameStepInParallel -->|mentions| Con_Course
  R_MP2_DishesServedInParallel["Served in parallel at the same course"]
  R_MP2_DishesServedInParallel -->|mentions| Con_Course
  Con_Recipe -->|mentions| Con_Ingredient
  Con_Step -->|mentions| Con_Ingredient
  Con_Substitute -->|mentions| Con_Ingredient
  Msg_APC_RC_07["POST /recipes/{recipeId}/ingredients"]
  Msg_APC_RC_07 -->|mentions| Con_Ingredient
  Msg_APC_RC_09["PATCH /recipes/{recipeId}/ingredients/{ingredientId}"]
  Msg_APC_RC_09 -->|mentions| Con_Ingredient
  R_EM02_R2["A request covers one ingredient in any recipe, with…"]
  R_EM02_R2 -->|mentions| Con_Ingredient
  Con_Recipe -->|mentions| Con_Step
  Con_PreparationStepExplanation -->|mentions| Con_Step
  Con_IngredientSubstitute -->|mentions| Con_Substitute
  Con_Substitutes -->|mentions| Con_Substitute
  Con_Help -->|mentions| Con_MenuProposal
  Con_Answer -->|mentions| Con_MenuProposal
  Con_MenuProposal -->|mentions| Con_HelpMealPlan
  VP_AIProvidedHelp -->|mentions| Con_HelpMealPlan
  Msg_CM3_12_Sharing_MealPreparation["Sharing → Meal Preparation: GET Help Meal"]
  Msg_CM3_12_Sharing_MealPreparation -->|mentions| Con_HelpMealPlan
  Q_HelpMealSticky["What is 'Help Meal' on the Sharing → Meal Preparati…"]
  Q_HelpMealSticky -->|mentions| Con_HelpMealPlan
  Msg_CM_13_CookProfile_ConsentManagement["Cook Profile → Consent Management: Consent"]
  Msg_CM_13_CookProfile_ConsentManagement -->|mentions| Con_Consent
  Msg_CM_14_ConsentManagement_Sharing["Consent Management → Sharing: Consent"]
  Msg_CM_14_ConsentManagement_Sharing -->|mentions| Con_Consent
  Msg_CM2_13_CookProfile_ConsentManagement -->|mentions| Con_Consent
  Msg_CM2_14_Sharing_ConsentManagement["Sharing → Consent Management: GET Consent"]
  Msg_CM2_14_Sharing_ConsentManagement -->|mentions| Con_Consent
  R_RevokesConsent["Revokes consent"]
  R_RevokesConsent -->|mentions| Con_Consent
  Msg_APC_CM_01["GET /consents"]
  Msg_APC_CM_01 -->|mentions| Con_Consent
  Msg_APC_CM_02["POST /consents"]
  Msg_APC_CM_02 -->|mentions| Con_Consent
  Msg_APC_CM_03["GET /consents/{consentId}"]
  Msg_APC_CM_03 -->|mentions| Con_Consent
  Msg_APC_CM_04["DELETE /consents/{consentId}"]
  Msg_APC_CM_04 -->|mentions| Con_Consent
  R_TH_CookOnlyIfConsentForMentioning["only if consent is given for mentioning"]
  R_TH_CookOnlyIfConsentForMentioning -->|mentions| Con_Consent
  Q_ConsentForMentioning["Which consent is 'consent for mentioning'?"]
  Q_ConsentForMentioning -->|mentions| Con_Consent
  R_API_ConsentRevocationLogical["Revoking a consent keeps the record (revokedAt set,…"]
  R_API_ConsentRevocationLogical -->|mentions| Con_Consent
  Msg_CM2_04_CookingAssistance_GrandmaAvatarAI -->|mentions| Ev_HelpRequested
  Msg_CM2_06_CookingAssistance_Notification -->|mentions| Ev_HelpRequested
  Msg_APC_GA_In_HelpRequested -->|mentions| Ev_HelpRequested
  Msg_APC_NOT_In_HelpRequested -->|mentions| Ev_HelpRequested
  Msg_API_GA_Sub_HelpRequested["consumes HelpRequested"]
  Msg_API_GA_Sub_HelpRequested -->|mentions| Ev_HelpRequested
  Msg_API_NOT_Sub_HelpRequested["consumes HelpRequested"]
  Msg_API_NOT_Sub_HelpRequested -->|mentions| Ev_HelpRequested
  Msg_ESD_HelpRequestedToNotification["Cooking Assistance → Notification: Help requested"]
  Msg_ESD_HelpRequestedToNotification -->|mentions| Ev_HelpRequested
  Slice_B3_S01 -->|mentions| Ev_HelpRequested
  Slice_B2_S01 -->|mentions| Ev_HelpRequested
  Slice_B4_S01 -->|mentions| Ev_HelpRequested
  Slice_B1_S01 -->|mentions| Ev_HelpRequested
  Msg_CM2_05_GrandmaAvatarAI_CookingAssistance -->|mentions| Ev_HelpProvided
  Msg_CM2_06_CookingAssistance_Notification -->|mentions| Ev_HelpProvided
  Msg_APC_CA_In_HelpProvided -->|mentions| Ev_HelpProvided
  Msg_APC_CA_Out_HelpProvided -->|mentions| Ev_HelpProvided
  Msg_APC_GA_Out_HelpProvided -->|mentions| Ev_HelpProvided
  Msg_APC_NOT_In_HelpProvided["receives Help provided (payload Help provided)"]
  Msg_APC_NOT_In_HelpProvided -->|mentions| Ev_HelpProvided
  Msg_API_CA_Pub_HelpProvided -->|mentions| Ev_HelpProvided
  Msg_API_CA_Sub_HelpProvided["consumes HelpProvided"]
  Msg_API_CA_Sub_HelpProvided -->|mentions| Ev_HelpProvided
  Msg_API_GA_Pub_HelpProvided["publishes HelpProvided"]
  Msg_API_GA_Pub_HelpProvided -->|mentions| Ev_HelpProvided
  Msg_API_NOT_Sub_HelpProvided["consumes HelpProvided"]
  Msg_API_NOT_Sub_HelpProvided -->|mentions| Ev_HelpProvided
  Slice_B3_S02 -->|mentions| Ev_HelpProvided
  Slice_B2_S02 -->|mentions| Ev_HelpProvided
  Slice_B4_S02 -->|mentions| Ev_HelpProvided
  Slice_B1_S02 -->|mentions| Ev_HelpProvided
  R_ConsentTextsOnlyViaBackend["Creation and change of consent texts only via backe…"]
  R_ConsentTextsOnlyViaBackend -->|mentions| Con_ConsentText_APC
  Msg_APC_CM_05["GET /consents/consent-texts"]
  Msg_APC_CM_05 -->|mentions| Con_ConsentText_APC
  Msg_APC_CM_06["GET /consents/consent-texts/{consentTextId}"]
  Msg_APC_CM_06 -->|mentions| Con_ConsentText_APC
  Msg_APC_CM_01 -->|mentions| Con_Subject
  Con_Consent -->|mentions| Con_Subject
  Con_ConsentId["consent Id"]
  Msg_APC_CM_03 -->|mentions| Con_ConsentId
  Msg_APC_CM_04 -->|mentions| Con_ConsentId
  Con_Consent -->|mentions| Con_ConsentId
  Msg_APC_CM_04 -->|mentions| R_RevokesConsent
  Msg_APC_CM_05 -->|mentions| R_ConsentTextsOnlyViaBackend
  Con_ConsentTextId["consent Text Id"]
  Msg_APC_CM_06 -->|mentions| Con_ConsentTextId
  Con_ConsentText -->|mentions| Con_ConsentTextId
  Con_Consent -->|mentions| Con_ConsentText
  Q_ConsentForMentioning -->|mentions| Con_ConsentText
  Q_ConsentTextSnapshot["Must a consent keep the wording accepted at grant t…"]
  Q_ConsentTextSnapshot -->|mentions| Con_ConsentText
  Con_GivenAt["givenAt"]
  Con_Consent -->|mentions| Con_GivenAt
  Con_RevokedAt["revokedAt"]
  Con_Consent -->|mentions| Con_RevokedAt
  Con_ConsentText -->|mentions| Con_Text
  Msg_APC_CA_Out_HelpRequestCreated -->|mentions| Ev_HelpRequestCreated
  Msg_API_CA_Pub_HelpRequestCreated -->|mentions| Ev_HelpRequestCreated
  Q_Run_OccasionBroadcast["Should HelpRequestCreated broadcast the Occasion (d…"]
  Q_Run_OccasionBroadcast -->|mentions| Ev_HelpRequestCreated
  R_OnlyRequesterIsAllowedTo -->|mentions| Con_Requester
  R_ChefHelpOnlyForRequester -->|mentions| Con_Requester
  Msg_APC_CAS_01 -->|mentions| Con_Requester
  Con_HelpRequest -->|mentions| Con_Requester
  R_OnlyInStatusOpen -->|mentions| Con_Status
  Msg_APC_CAS_01 -->|mentions| Con_Status
  Con_HelpRequest -->|mentions| Con_Status
  R_HR_AnsweredNeedsHelp -->|mentions| Con_Status
  Q_ESD_CancelledStatus["Is 'cancelled' a Help Request status?"]
  Q_ESD_CancelledStatus -->|mentions| Con_Status
  Q_EM_PerProviderState["Does a request to two providers carry one state or …"]
  Q_EM_PerProviderState -->|mentions| Con_Status
  Q_EM_RejectVsCancelWords["closed, cancelled, withdrawn, times out — how many …"]
  Q_EM_RejectVsCancelWords -->|mentions| Con_Status
  Msg_APC_CAS_03 -->|mentions| Con_HelpRequestId
  Msg_APC_CAS_04 -->|mentions| Con_HelpRequestId
  Msg_APC_CAS_06 -->|mentions| Con_HelpRequestId
  Con_HelpRequest -->|mentions| Con_HelpRequestId
  Con_Link_Notif["link"]
  Con_Link_Notif -->|mentions| Con_HelpRequestId
  Con_CorrelationId -->|mentions| Con_HelpRequestId
  Msg_APC_CAS_04 -->|mentions| R_OnlyRequesterIsAllowedTo
  Msg_APC_CAS_05 -->|mentions| R_OnlyRequesterIsAllowedTo
  Msg_APC_CAS_05 -->|mentions| Con_AggregateID
  Msg_APC_CAS_05 -->|mentions| R_OnlyInStatusOpen
  Msg_APC_CAS_06 -->|mentions| Con_Type
  Con_HelpRequest -->|mentions| Con_Type
  R_HR_ChefSupportOnlyForMenuProposal -->|mentions| Con_Type
  R_HR_RecipeMandatoryForPSEAndIS -->|mentions| Con_Type
  R_HR_HowToStepOnlyForPSE -->|mentions| Con_Type
  R_HR_IngredientsOnlyForIS -->|mentions| Con_Type
  R_HR_ChefOnlyForMenuProposal -->|mentions| Con_Type
  R_H_AnswerTypeSameAsRequestType["Must be the same as request type"]
  R_H_AnswerTypeSameAsRequestType -->|mentions| Con_Type
  Msg_APC_CAS_06 -->|mentions| R_ChefHelpOnlyForRequester
  Con_HelpId["help Id"]
  Msg_APC_CAS_08 -->|mentions| Con_HelpId
  Msg_APC_CAS_09 -->|mentions| Con_HelpId
  Msg_APC_CAS_10 -->|mentions| Con_HelpId
  Con_Help -->|mentions| Con_HelpId
  Msg_APC_CAS_09 -->|mentions| R_OnlyProviderIsAllowedTo
  Msg_APC_CAS_10 -->|mentions| R_OnlyProviderIsAllowedTo
  Con_HelpRequest -->|mentions| Con_Title
  Con_HelpRequest -->|mentions| Con_Description
  Con_HelpRequest -->|mentions| Con_Recipe_HR
  R_HR_RecipeMandatoryForPSEAndIS -->|mentions| Con_Recipe_HR
  Con_CourseMeal -->|mentions| Con_Recipe_HR
  Msg_APC_MPR_01["POST /preparations"]
  Msg_APC_MPR_01 -->|mentions| Con_Recipe_HR
  Con_MealPreparation_Agg -->|mentions| Con_Recipe_HR
  R_H_SameRecipeAsRequest["Same recipe as in request"]
  R_H_SameRecipeAsRequest -->|mentions| Con_Recipe_HR
  Con_HelpRequest -->|mentions| Con_HowToStep
  R_HR_HowToStepOnlyForPSE -->|mentions| Con_HowToStep
  R_H_SameHowToAsRequest["Same howTo as in request"]
  R_H_SameHowToAsRequest -->|mentions| Con_HowToStep
  Con_HelpRequest -->|mentions| Con_Ingredients_HR
  R_HR_IngredientsOnlyForIS -->|mentions| Con_Ingredients_HR
  R_H_SameIngredientIdAsRequest["Same ingredientId as in request"]
  R_H_SameIngredientIdAsRequest -->|mentions| Con_Ingredients_HR
  Con_HelpRequest -->|mentions| Con_PreferredProvider
  R_HR_ChefHelpExclusive -->|mentions| Con_PreferredProvider
  R_HR_ChefOnlyForMenuProposal -->|mentions| Con_PreferredProvider
  R_ESD_ChefNeedsToBeSelected -->|mentions| Con_PreferredProvider
  Q_EM_PerProviderState -->|mentions| Con_PreferredProvider
  R_HR_ChefSupportOnlyForMenuProposal -->|mentions| Con_Chef_HRProvider
  R_HR_ChefHelpExclusive -->|mentions| Con_Chef_HRProvider
  R_API_ChefHelpOnlyForRequester -->|mentions| Con_Chef_HRProvider
  R_API_AvatarIgnoresChefOnly["The Grandma Avatar does not answer requests whose o…"]
  R_API_AvatarIgnoresChefOnly -->|mentions| Con_Chef_HRProvider
  Msg_APC_CP_01 -->|mentions| Con_Name
  Con_Cook -->|mentions| Con_Name
  Con_Email["email"]
  Msg_APC_CP_01 -->|mentions| Con_Email
  Con_Cook -->|mentions| Con_Email
  Msg_APC_CP_03 -->|mentions| Con_CookId
  Msg_APC_CP_04 -->|mentions| Con_CookId
  Msg_APC_CP_05 -->|mentions| Con_CookId
  Con_Cook -->|mentions| Con_CookId
  Msg_APC_CP_05 -->|mentions| R_OnlyWhenCookDeregisters
  R_API_DeregisterOwnProfileOnly -->|mentions| R_OnlyWhenCookDeregisters
  Con_GivenName["givenName"]
  Con_Cook -->|mentions| Con_GivenName
  Con_Cook -->|mentions| Con_MemberSince
  Con_Cook -->|mentions| Con_Status_Cook
  R_DietMostRestrictive["diet is searched by the most restrictive"]
  R_DietMostRestrictive -->|mentions| Con_Diet
  Msg_APC_MPL_01 -->|mentions| Con_Diet
  Con_Recipe -->|mentions| Con_Diet
  VP_SearchRecipesByMealIngredientsDiets -->|mentions| Con_Diet
  Msg_APC_RC_01["GET /recipes"]
  Msg_APC_RC_01 -->|mentions| Con_Diet
  Con_Occasion["Occasion"]
  Msg_APC_MPL_01 -->|mentions| Con_Occasion
  Con_MealPlan -->|mentions| Con_Occasion
  Story_US_CA_01 -->|mentions| Con_Occasion
  R_EM01_R1["A request covers exactly one Occasion"]
  R_EM01_R1 -->|mentions| Con_Occasion
  Q_EM_OccasionInHelpRequest -->|mentions| Con_Occasion
  Msg_APC_MPL_01 -->|mentions| R_DietMostRestrictive
  Msg_APC_MPL_02 -->|mentions| R_MealPlanCreatedEmpty
  Con_MealPlanId["meal plan Id"]
  Msg_APC_MPL_03 -->|mentions| Con_MealPlanId
  Msg_APC_MPL_04 -->|mentions| Con_MealPlanId
  Msg_APC_MPL_05 -->|mentions| Con_MealPlanId
  Con_MealPlan -->|mentions| Con_MealPlanId
  Msg_APC_MPL_04 -->|mentions| R_OnlyOwnerCanChange
  Msg_APC_MPL_05 -->|mentions| R_OnlyOwnerCanDelete
  Con_MealPlan -->|mentions| Con_Owner
  Con_MealPlan -->|mentions| Con_Servings
  Con_MealPlan -->|mentions| Con_MealType_MP
  Con_MealPlan -->|mentions| Con_HowToServe
  Con_Course -->|mentions| Con_CourseStep
  R_MP_SameStepInParallel -->|mentions| Con_CourseStep
  Q_HelpDishIsStep["Is the Help model's 'dish' the serving step?"]
  Q_HelpDishIsStep -->|mentions| Con_CourseStep
  Con_Course -->|mentions| Con_CourseMeal
  Q_HelpDishIsStep -->|mentions| Con_CourseMeal
  R_MP2_DishesServedInParallel -->|mentions| Con_CourseMeal
  R_400WhenLastStep["400 when last step"]
  R_400WhenLastStep -->|mentions| Con_HowToStep_MPC
  R_400WhenFirstStep["400 when first step"]
  R_400WhenFirstStep -->|mentions| Con_HowToStep_MPC
  Msg_APC_MPR_03["GET /preparations/{preparationId}/how-to-steps/{ste…"]
  Msg_APC_MPR_03 -->|mentions| Con_HowToStep_MPC
  Msg_APC_MPR_04["PATCH /preparations/{preparationId}/how-to-steps/ne…"]
  Msg_APC_MPR_04 -->|mentions| Con_HowToStep_MPC
  Msg_APC_MPR_05["PATCH /preparations/{preparationId}/how-to-steps/pr…"]
  Msg_APC_MPR_05 -->|mentions| Con_HowToStep_MPC
  Msg_APC_RC_11["GET /recipes/{recipeId}/how-to-steps"]
  Msg_APC_RC_11 -->|mentions| Con_HowToStep_MPC
  Msg_APC_RC_12["POST /recipes/{recipeId}/how-to-steps"]
  Msg_APC_RC_12 -->|mentions| Con_HowToStep_MPC
  Msg_APC_RC_13["GET /recipes/{recipeId}/how-to-steps/{howToStepId}"]
  Msg_APC_RC_13 -->|mentions| Con_HowToStep_MPC
  Msg_APC_RC_14["PATCH /recipes/{recipeId}/how-to-steps/{howToStepId}"]
  Msg_APC_RC_14 -->|mentions| Con_HowToStep_MPC
  Msg_APC_MPR_01 -->|mentions| Con_Preparation_MPC
  Msg_APC_MPR_02["GET /preparations/{preparationId}"]
  Msg_APC_MPR_02 -->|mentions| Con_Preparation_MPC
  Con_PreparationId["preparation Id"]
  Msg_APC_MPR_02 -->|mentions| Con_PreparationId
  Msg_APC_MPR_03 -->|mentions| Con_PreparationId
  Con_MealPreparation_Agg -->|mentions| Con_PreparationId
  Msg_APC_MPR_03 -->|mentions| Con_StepId
  Msg_APC_MPR_04 -->|mentions| Con_StepId
  Msg_APC_MPR_05 -->|mentions| Con_StepId
  Msg_APC_MPR_04 -->|mentions| R_400WhenLastStep
  Msg_APC_MPR_05 -->|mentions| R_400WhenFirstStep
  Con_MealPreparation_Agg -->|mentions| Con_CurrentStep
  Con_CurrentStep -->|mentions| Con_HowToStepId
  Con_HowToStep_Recipe -->|mentions| Con_HowToStepId
  Msg_APC_RC_13 -->|mentions| Con_HowToStepId
  Msg_APC_RC_14 -->|mentions| Con_HowToStepId
  Msg_APC_RC_15["DELETE /recipes/{recipeId}/how-to-steps/{howToStepI…"]
  Msg_APC_RC_15 -->|mentions| Con_HowToStepId
  R_API_PrepStartsAtFirstStep["A new preparation starts at the recipe's first step…"]
  R_API_PrepStartsAtFirstStep -->|mentions| Con_HowToStepId
  Con_SequenceNumber["sequence Number"]
  Con_CurrentStep -->|mentions| Con_SequenceNumber
  Con_HowToStep_Recipe -->|mentions| Con_SequenceNumber
  Msg_APC_MED_01["GET /images"]
  Con_BusinessObjectId["business object id"]
  Msg_APC_MED_01 -->|mentions| Con_BusinessObjectId
  Msg_APC_MED_01 -->|mentions| Con_BusinessObjectType
  Msg_APC_MED_01 -->|mentions| Con_Media
  Q_RecipeImagesNoOperation["How are a recipe's main image, further images and s…"]
  Q_RecipeImagesNoOperation -->|mentions| Con_Media
  R_API_MediaDeleteAdminOnly["Deleting an image requires an admin scope"]
  R_API_MediaDeleteAdminOnly -->|mentions| Con_Media
  Msg_APC_MED_02["POST /images"]
  Msg_APC_MED_02 -->|mentions| Con_Image
  Msg_APC_MED_03["GET /images/{mediaId}"]
  Msg_APC_MED_03 -->|mentions| Con_Image
  Msg_APC_MED_04["DELETE /images/{mediaId}"]
  Msg_APC_MED_04 -->|mentions| Con_Image
  Con_MainImage["main image"]
  Con_MainImage -->|mentions| Con_Image
  Con_Illustration["illustration"]
  Con_Illustration -->|mentions| Con_Image
  Con_FurtherImage -->|mentions| Con_Image
  Con_Pictures_Thanks -->|mentions| Con_Image
  Con_Images_Help["images"]
  Con_Images_Help -->|mentions| Con_Image
  Con_Picture -->|mentions| Con_Image
  Con_MediaId["media Id"]
  Msg_APC_MED_03 -->|mentions| Con_MediaId
  Msg_APC_MED_04 -->|mentions| Con_MediaId
  Con_Media -->|mentions| Con_MediaId
  Con_Media -->|mentions| Con_MediaContent
  Con_Links["links"]
  Con_Media -->|mentions| Con_Links
  Q_MediaLinksAfterUpload["How are an image's business-object links changed af…"]
  Q_MediaLinksAfterUpload -->|mentions| Con_Links
  R_Media2_ExtensibleEnum["Modeled as extensible enum"]
  R_Media2_ExtensibleEnum -->|mentions| Con_Links
  Con_Links -->|mentions| Con_LinkType
  Q_MediaExtensibleEnumWhat["Which value set is 'modeled as extensible enum'?"]
  Q_MediaExtensibleEnumWhat -->|mentions| Con_LinkType
  Con_Url["url"]
  Con_Links -->|mentions| Con_Url
  Q_VideosLater["We will handle videos later"]
  Idea_CookingVideos["Cooking Videos"]
  Q_VideosLater -->|mentions| Idea_CookingVideos
  R_NotificationsOnlyOnEvents["Notifications are exclusively created on events"]
  R_NotificationsOnlyOnEvents -->|mentions| Con_Notification
  Msg_APC_NOTS_01["GET /notifications/"]
  Msg_APC_NOTS_01 -->|mentions| Con_Notification
  Msg_APC_NOTS_02["GET /notifications/{notificationId}"]
  Msg_APC_NOTS_02 -->|mentions| Con_Notification
  Msg_APC_NOTS_03["DELETE /notifications/{notificationId}"]
  Msg_APC_NOTS_03 -->|mentions| Con_Notification
  Msg_APC_NOTS_04["PUT /notifications/{notificationId}/status"]
  Msg_APC_NOTS_04 -->|mentions| Con_Notification
  Q_NotifPerReceiverState["Is a notification's read status and deletion per re…"]
  Q_NotifPerReceiverState -->|mentions| Con_Notification
  Msg_APC_NOT_In_HelpProvided -->|mentions| Con_HelpProvidedPayload
  Msg_APC_NOTS_01 -->|mentions| Con_Receiver
  Con_Notification -->|mentions| Con_Receiver
  R_HelpRequestsGoToCommunityOrChef -->|mentions| Con_Receiver
  Con_Delivery["delivery"]
  Con_Delivery -->|mentions| Con_Receiver
  Msg_APC_NOTS_01 -->|mentions| Con_Status_Notif
  Msg_APC_NOTS_04 -->|mentions| Con_Status_Notif
  Con_Notification -->|mentions| Con_Status_Notif
  Q_NotifPerReceiverState -->|mentions| Con_Status_Notif
  Con_NotificationId["Notification Id"]
  Msg_APC_NOTS_02 -->|mentions| Con_NotificationId
  Msg_APC_NOTS_03 -->|mentions| Con_NotificationId
  Con_Notification -->|mentions| Con_NotificationId
  Con_Notification -->|mentions| Con_Title_Notif
  Con_Notification -->|mentions| Con_Text_Notif
  Con_Notification -->|mentions| Con_Link_Notif
  R_HelpRequestsGoToCommunityOrChef -->|mentions| Con_Chef
  Con_Recipe -->|mentions| Con_RecipeId
  Msg_APC_RC_03 -->|mentions| Con_RecipeId
  Msg_APC_RC_04 -->|mentions| Con_RecipeId
  Msg_APC_RC_05["DELETE /recipes/{recipeId}"]
  Msg_APC_RC_05 -->|mentions| Con_RecipeId
  Msg_APC_RC_06["GET /recipes/{recipeId}/ingredients"]
  Msg_APC_RC_06 -->|mentions| Con_RecipeId
  Msg_APC_RC_07 -->|mentions| Con_RecipeId
  Msg_APC_RC_08["GET /recipes/{recipeId}/ingredients/{ingredientId}"]
  Msg_APC_RC_08 -->|mentions| Con_RecipeId
  Msg_APC_RC_09 -->|mentions| Con_RecipeId
  Msg_APC_RC_10["DELETE /recipes/{recipeId}/ingredients/{ingredientI…"]
  Msg_APC_RC_10 -->|mentions| Con_RecipeId
  Msg_APC_RC_11 -->|mentions| Con_RecipeId
  Msg_APC_RC_12 -->|mentions| Con_RecipeId
  Msg_APC_RC_13 -->|mentions| Con_RecipeId
  Msg_APC_RC_14 -->|mentions| Con_RecipeId
  Msg_APC_RC_15 -->|mentions| Con_RecipeId
  Msg_APC_RC_16["GET /recipes/{recipeId}/meals"]
  Msg_APC_RC_16 -->|mentions| Con_RecipeId
  Msg_APC_RC_17["PUT /recipes/{recipeId}/meals"]
  Msg_APC_RC_17 -->|mentions| Con_RecipeId
  Con_Recipe -->|mentions| Con_MainImage
  Q_RecipeImagesNoOperation -->|mentions| Con_MainImage
  Con_Recipe -->|mentions| Con_Owner_Recipe
  R_RC_OnlyOwnerCanChange -->|mentions| Con_Owner_Recipe
  R_RC_OnlyOwnerCanDelete -->|mentions| Con_Owner_Recipe
  Con_Recipe -->|mentions| Con_RecipeName
  Con_Subtitle["subtitle"]
  Con_Recipe -->|mentions| Con_Subtitle
  Con_PreparationTime["Preparation time"]
  Con_Recipe -->|mentions| Con_PreparationTime
  Q_PreparationTimeUnit["Is preparation time hours:minutes?"]
  Q_PreparationTimeUnit -->|mentions| Con_PreparationTime
  Con_Recipe -->|mentions| Con_HowToStep_Recipe
  Con_Recipe -->|mentions| Con_MealType_Recipe
  Con_Recipe -->|mentions| Con_FurtherImage
  Q_RecipeImagesNoOperation -->|mentions| Con_FurtherImage
  Con_Recipe -->|mentions| Con_Servings_Recipe
  Con_Ingredient -->|mentions| Con_IngredientId
  Msg_APC_RC_08 -->|mentions| Con_IngredientId
  Msg_APC_RC_09 -->|mentions| Con_IngredientId
  Msg_APC_RC_10 -->|mentions| Con_IngredientId
  Con_Ingredient -->|mentions| Con_IngredientName
  Con_Ingredient -->|mentions| Con_IngredientValue
  Con_Unit["Unit"]
  Con_Ingredient -->|mentions| Con_Unit
  Q_UnitSpelling["Which spelling of the gram units is meant — Gram/Ki…"]
  Q_UnitSpelling -->|mentions| Con_Unit
  Con_SubstituteIngredient -->|mentions| Con_Unit
  Con_HowToStep_Recipe -->|mentions| Con_StepDescription
  Con_HowToStep_Recipe -->|mentions| Con_Illustration
  Q_RecipeImagesNoOperation -->|mentions| Con_Illustration
  VP_SearchRecipesByMealIngredientsDiets -->|mentions| Con_Meal_RC
  Msg_APC_RC_01 -->|mentions| Con_Meal_RC
  Msg_APC_RC_16 -->|mentions| Con_Meal_RC
  Msg_APC_RC_17 -->|mentions| Con_Meal_RC
  VP_SearchRecipesByMealIngredientsDiets -->|mentions| Con_Ingredients_RC
  Msg_APC_RC_01 -->|mentions| Con_Ingredients_RC
  Msg_APC_RC_06 -->|mentions| Con_Ingredients_RC
  Msg_APC_RC_08 -->|mentions| Con_Ingredients_RC
  Msg_APC_RC_01 -->|mentions| Con_Recipes
  Msg_APC_RC_04 -->|mentions| R_RC_OnlyOwnerCanChange
  Msg_APC_RC_09 -->|mentions| R_RC_OnlyOwnerCanChange
  Msg_APC_RC_14 -->|mentions| R_RC_OnlyOwnerCanChange
  Msg_APC_RC_17 -->|mentions| R_RC_OnlyOwnerCanChange
  R_API_OwnerOnlyNestedCreate -->|mentions| R_RC_OnlyOwnerCanChange
  Msg_APC_RC_05 -->|mentions| R_RC_OnlyOwnerCanDelete
  Msg_APC_RC_10 -->|mentions| R_RC_OnlyOwnerCanDelete
  Msg_APC_RC_15 -->|mentions| R_RC_OnlyOwnerCanDelete
  R_SH_OnlyGiverAllowed -->|mentions| Con_Giver
  Msg_APC_SH_01["GET /thanks"]
  Msg_APC_SH_01 -->|mentions| Con_Giver
  Con_Thanks -->|mentions| Con_Giver
  Q_SharingPatchNoGiverRule["May anyone but the giver change a thanks?"]
  Q_SharingPatchNoGiverRule -->|mentions| R_SH_OnlyGiverAllowed
  Msg_APC_SH_05["DELETE /thanks/{thanksId}"]
  Msg_APC_SH_05 -->|mentions| R_SH_OnlyGiverAllowed
  Con_Recipient["recipient"]
  Msg_APC_SH_01 -->|mentions| Con_Recipient
  Con_Thanks -->|mentions| Con_Recipient
  Q_ThanksRecipients -->|mentions| Con_Recipient
  Msg_APC_SH_01 -->|mentions| Con_Consents_SH
  Con_ThanksId["thanks Id"]
  Msg_APC_SH_03 -->|mentions| Con_ThanksId
  Msg_APC_SH_04 -->|mentions| Con_ThanksId
  Msg_APC_SH_05 -->|mentions| Con_ThanksId
  Con_Thanks -->|mentions| Con_ThanksId
  Msg_APC_SH_02 -->|mentions| Ev_ThanksGiven
  R_TH_ChefNameOnlyIfChef["only if type is Chef"]
  R_TH_ChefNameOnlyIfChef -->|mentions| Con_ChefName
  Con_Recipient -->|mentions| Con_ChefName
  R_TH_ChefNameOnlyIfChef -->|mentions| Con_Chef_RecipientType
  R_TH_CookOnlyIfConsentForMentioning -->|mentions| Con_MentionedCook
  Con_Recipient -->|mentions| Con_MentionedCook
  Q_RecipientCookTwice["What is a recipient of type Cook that contains 0..*…"]
  Q_RecipientCookTwice -->|mentions| Con_MentionedCook
  Con_ThanksText["thanks Text"]
  Con_Thanks -->|mentions| Con_ThanksText
  Con_Thanks -->|mentions| Con_Pictures_Thanks
  Con_Recipient -->|mentions| Con_RecipientType
  Rel_ThanksToCommunity["Thanks to Community"]
  Q_ThanksRecipients -->|mentions| Rel_ThanksToCommunity
  Rel_ThanksForHelp["Thanks for Help"]
  Q_ThanksRecipients -->|mentions| Rel_ThanksForHelp
  Q_ConsentForMentioning -->|mentions| R_TH_CookOnlyIfConsentForMentioning
  Ctx_ConsentManagement["Consent Management"]
  Q_ConsentForMentioning -->|mentions| Ctx_ConsentManagement
  Art_API_ConsentManagement_OAS["Consent Management API — OpenAPI 3.1, version 1.0.0…"]
  Art_API_ConsentManagement_OAS -->|mentions| Ctx_ConsentManagement
  Q_RecipientCookTwice -->|mentions| Con_Cook_RecipientType
  Art_API_Notifications_OAS["Notifications API — OpenAPI 3.1, version 1.0.0 (not…"]
  Ctx_Notification["Notification"]
  Art_API_Notifications_OAS -->|mentions| Ctx_Notification
  Art_API_Notifications_AAS["Notifications — AsyncAPI 3.1, version 1.0.0 (notifi…"]
  Art_API_Notifications_AAS -->|mentions| Ctx_Notification
  R_INV_21["INV-21: Community members are notified of every req…"]
  R_INV_21 -->|mentions| Ctx_Notification
  Backlog_07["#7 O-11 HelpRequestCreated broadcasts the Occasion …"]
  Backlog_07 -->|mentions| Ctx_Notification
  Q_Run_NotificationMessageTypes["Which message types does the Notification context o…"]
  Q_Run_NotificationMessageTypes -->|mentions| Ctx_Notification
  Q_Run_PictureLinksUnresolved["Who resolves picture links (O-4)?"]
  Q_Run_PictureLinksUnresolved -->|mentions| Ctx_Notification
  Gap_INV21PolicyPart["INV-21's notification policy is the Notification co…"]
  Gap_INV21PolicyPart -->|mentions| Ctx_Notification
  Q_NotifCommunityChefResolution["How is 'the whole community or Chef' resolved into …"]
  Q_NotifCommunityChefResolution -->|mentions| R_HelpRequestsGoToCommunityOrChef
  Q_ESD_CookNotifiedWho["Which cook is notified when help is requested?"]
  Q_ESD_CookNotifiedWho -->|mentions| R_HelpRequestsGoToCommunityOrChef
  Art_API_CookProfile_OAS["Cook Profile API — OpenAPI 3.1, version 1.0.0 (cook…"]
  Art_API_CookProfile_OAS -->|mentions| Ctx_CookProfile
  R_INV_28["INV-28: Only a premium Cook can request; an open re…"]
  R_INV_28 -->|mentions| Ctx_CookProfile
  Backlog_01["#1 INV-28 premium end closes an open meal-plan requ…"]
  Backlog_01 -->|mentions| Ctx_CookProfile
  Q_Run_PremiumEndCookProfile["When premium ends, how does Cook Assistance learn i…"]
  Q_Run_PremiumEndCookProfile -->|mentions| Ctx_CookProfile
  Gap_QS12NoSlice["QS-12 (erasure on Cook deregistered) has no slice —…"]
  Gap_QS12NoSlice -->|mentions| Ctx_CookProfile
  Q_CookProfileContractSourceMismatch["Was the Cook Profile contract generated from a diff…"]
  Q_CookProfileContractSourceMismatch -->|mentions| Msg_APC_CP_03
  Q_CookProfileContractSourceMismatch -->|mentions| Msg_APC_CP_04
  Q_CookProfileContractSourceMismatch -->|mentions| Msg_APC_CP_05
  Art_API_CookingAssistance_AAS["Cooking Assistance — AsyncAPI 3.1, version 1.0.0 (c…"]
  Art_API_CookingAssistance_AAS -->|mentions| Ctx_CookingAssistance
  Art_API_CookingAssistance_OAS["Cooking Assistance API — OpenAPI 3.1, version 1.0.0…"]
  Art_API_CookingAssistance_OAS -->|mentions| Ctx_CookingAssistance
  Art_Impl_TraceabilityReport["Cook Assistance traceability report (docs/cooking-a…"]
  Art_Impl_TraceabilityReport -->|mentions| Ctx_CookingAssistance
  Art_Impl_Invariants["Cook Assistance invariants and acceptance scenarios…"]
  Art_Impl_Invariants -->|mentions| Ctx_CookingAssistance
  Art_Impl_BoardsSlices["Cook Assistance design-level boards, slices and sli…"]
  Art_Impl_BoardsSlices -->|mentions| Ctx_CookingAssistance
  Art_Impl_DesignBrief["Cook Assistance detail design brief (docs/cooking-a…"]
  Art_Impl_DesignBrief -->|mentions| Ctx_CookingAssistance
  Art_Impl_QualityScenariosMd["Cook Assistance quality scenarios (docs/cooking-ass…"]
  Art_Impl_QualityScenariosMd -->|mentions| Ctx_CookingAssistance
  Art_Impl_Readiness["Cook Assistance Example Mapping readiness (docs/coo…"]
  Art_Impl_Readiness -->|mentions| Ctx_CookingAssistance
  Art_Impl_ApiChangelog["Cook Assistance API changelog (docs/cooking-assista…"]
  Art_Impl_ApiChangelog -->|mentions| Ctx_CookingAssistance
  Art_Impl_Ledger["Cook Assistance implementation ledger (docs/cooking…"]
  Art_Impl_Ledger -->|mentions| Ctx_CookingAssistance
  Art_Impl_IntentInventoryInc4["Cook Assistance intent inventory, increment 4 (docs…"]
  Art_Impl_IntentInventoryInc4 -->|mentions| Ctx_CookingAssistance
  Art_Impl_AcceptanceFeatures["Cook Assistance acceptance features (larder-app/src…"]
  Art_Impl_AcceptanceFeatures -->|mentions| Ctx_CookingAssistance
  QG_1_Maintainability["Maintainability"]
  QG_1_Maintainability -->|mentions| Ctx_CookingAssistance
  QG_2_Reliability["Reliability"]
  QG_2_Reliability -->|mentions| Ctx_CookingAssistance
  QG_3_Security["Security"]
  QG_3_Security -->|mentions| Ctx_CookingAssistance
  QS_01["QS-01"]
  QS_01 -->|mentions| Ctx_CookingAssistance
  QS_02["QS-02"]
  QS_02 -->|mentions| Ctx_CookingAssistance
  QS_03["QS-03"]
  QS_03 -->|mentions| Ctx_CookingAssistance
  QS_04["QS-04"]
  QS_04 -->|mentions| Ctx_CookingAssistance
  QS_05["QS-05"]
  QS_05 -->|mentions| Ctx_CookingAssistance
  QS_06["QS-06"]
  QS_06 -->|mentions| Ctx_CookingAssistance
  QS_07["QS-07"]
  QS_07 -->|mentions| Ctx_CookingAssistance
  QS_08["QS-08"]
  QS_08 -->|mentions| Ctx_CookingAssistance
  QS_09["QS-09"]
  QS_09 -->|mentions| Ctx_CookingAssistance
  QS_10["QS-10"]
  QS_10 -->|mentions| Ctx_CookingAssistance
  QS_11["QS-11"]
  QS_11 -->|mentions| Ctx_CookingAssistance
  QS_12["QS-12"]
  QS_12 -->|mentions| Ctx_CookingAssistance
  QS_13["QS-13"]
  QS_13 -->|mentions| Ctx_CookingAssistance
  QS_14["QS-14"]
  QS_14 -->|mentions| Ctx_CookingAssistance
  QS_15["QS-15"]
  QS_15 -->|mentions| Ctx_CookingAssistance
  QS_16["QS-16"]
  QS_16 -->|mentions| Ctx_CookingAssistance
  Msg_API_CA_Pub_HelpRequestCreated -->|mentions| Msg_APC_CA_Out_HelpRequestCreated
  Msg_API_CA_Pub_HelpProvided -->|mentions| Msg_APC_CA_Out_HelpProvided
  Msg_API_CA_Sub_HelpProvided -->|mentions| Msg_APC_CA_In_HelpProvided
  Q_HelpProvidedConsumers["Do Meal Planning, Meal Preparation and Sharing cons…"]
  Q_HelpProvidedConsumers -->|mentions| Msg_CM2_03_CookingAssistance_MealPlanning
  Q_HelpProvidedConsumers -->|mentions| Msg_CM2_08_CookingAssistance_MealPreparation
  Q_HelpProvidedConsumers -->|mentions| Msg_CM2_12_Sharing_MealPreparation
  Q_HelpRequestReopens["Does deleting the last Help reopen its request?"]
  Q_HelpRequestStateNames["Open / Answered, or REQUESTED / PROVIDED?"]
  Q_HelpRequestReopens -->|mentions| Q_HelpRequestStateNames
  Q_ESD_CancelledStatus -->|mentions| Q_HelpRequestStateNames
  Art_API_GrandmaAvatar_AAS["Grandma Avatar — AsyncAPI 3.1, version 1.0.0 (grand…"]
  Art_API_GrandmaAvatar_AAS -->|mentions| Ctx_GrandmaAvatarAI
  Backlog_25["#25 Upstream wording: graph R5.E2/R7 and Ex_EM01_R7…"]
  Backlog_25 -->|mentions| Ctx_GrandmaAvatarAI
  Q_Run_GrandmaAvatarNames["What are the Grandma Avatar exchange and message na…"]
  Q_Run_GrandmaAvatarNames -->|mentions| Ctx_GrandmaAvatarAI
  Msg_API_GA_Sub_HelpRequested -->|mentions| Msg_APC_GA_In_HelpRequested
  Msg_API_GA_Pub_HelpProvided -->|mentions| Msg_APC_GA_Out_HelpProvided
  Art_API_MealPlanning_OAS["Meal Planning API — OpenAPI 3.1, version 1.0.0 (mea…"]
  Art_API_MealPlanning_OAS -->|mentions| Ctx_MealPlanning
  Art_API_MealPreparation_OAS["Meal Preparation API — OpenAPI 3.1, version 1.0.0 (…"]
  Art_API_MealPreparation_OAS -->|mentions| Ctx_MealPreparation
  R_API_PrepStartsAtFirstStep -->|mentions| Con_MealPreparation_Agg
  Art_API_Media_OAS["Media API — OpenAPI 3.1, version 1.0.0 (media.opena…"]
  Art_API_Media_OAS -->|mentions| Ctx_Media
  Q_Run_PictureLinksUnresolved -->|mentions| Ctx_Media
  Q_MediaLinksAfterUpload -->|mentions| Q_RecipeImagesNoOperation
  Msg_API_NOT_Sub_HelpRequested -->|mentions| Msg_APC_NOT_In_HelpRequested
  Msg_API_NOT_Sub_HelpProvided -->|mentions| Msg_APC_NOT_In_HelpProvided
  Q_PlatformName["Is the platform 'Larder' or 'Community Cooking'?"]
  Q_LarderTwoSenses["'Larder' — the product, or the pantry?"]
  Q_PlatformName -->|mentions| Q_LarderTwoSenses
  Art_API_RecipeCatalog_OAS["Recipe Catalog API — OpenAPI 3.1, version 1.0.0 (re…"]
  Art_API_RecipeCatalog_OAS -->|mentions| Ctx_RecipeCatalog
  Backlog_25 -->|mentions| Ctx_RecipeCatalog
  Q_Run_RecipeCatalogL3["How does Cook Assistance read the Recipe Catalog to…"]
  Q_Run_RecipeCatalogL3 -->|mentions| Ctx_RecipeCatalog
  Con_Gram_Unit["Gram"]
  Q_UnitSpelling -->|mentions| Con_Gram_Unit
  Con_Kilogram_Unit["Kilogram"]
  Q_UnitSpelling -->|mentions| Con_Kilogram_Unit
  Q_HelpMealSticky -->|mentions| Msg_CM3_12_Sharing_MealPreparation
  Con_Cook -->|mentions| Con_FamilyName
  Con_SubscriptionTier["subscription Tier"]
  Con_Cook -->|mentions| Con_SubscriptionTier
  Con_Help -->|mentions| Con_HelpRequestRef
  Con_Help -->|mentions| Con_HelpRequester
  R_H_CookCanAnswerOwnExceptChef["A cook can answer their own request - except for Ch…"]
  R_H_CookCanAnswerOwnExceptChef -->|mentions| Con_HelpRequester
  Con_AnswerTitle["answer title"]
  Con_Help -->|mentions| Con_AnswerTitle
  Con_Help -->|mentions| Con_HelpProviderType
  Con_Help -->|mentions| Con_HelpProvider_Help
  R_H_CookCanAnswerOwnExceptChef -->|mentions| Con_HelpProvider_Help
  Con_IsAccepted["isAccepted"]
  Con_Help -->|mentions| Con_IsAccepted
  R_HR2_AtLeastOneHelpAccepted -->|mentions| Con_IsAccepted
  Q_HRClosedTransition["When does a Help Request become Closed?"]
  Q_HRClosedTransition -->|mentions| Con_IsAccepted
  R_ESD_CookCanAcceptAnswer -->|mentions| Con_IsAccepted
  R_H_CookCanAnswerOwnExceptChef -->|mentions| Con_Chef_HPType
  Con_Help -->|mentions| Con_Answer
  Con_Answer -->|mentions| Con_AnswerType
  R_H_AnswerTypeSameAsRequestType -->|mentions| Con_AnswerType
  Con_Substitutes -->|mentions| Con_AnswerType
  Con_PreparationStepExplanation -->|mentions| Con_AnswerType
  Con_CatastropheMitigation -->|mentions| Con_AnswerType
  Con_MenuProposal -->|mentions| Con_AnswerType
  Con_Answer -->|mentions| Con_Substitutes
  Con_Answer -->|mentions| Con_CatastropheMitigation
  Con_Substitutes -->|mentions| Con_Recipe_Help
  Con_PreparationStepExplanation -->|mentions| Con_Recipe_Help
  Con_CatastropheMitigation -->|mentions| Con_Recipe_Help
  R_H_SameRecipeAsRequest -->|mentions| Con_Recipe_Help
  Con_Substitute -->|mentions| Con_SubstitutedIngredient
  R_H_SameIngredientIdAsRequest -->|mentions| Con_SubstitutedIngredient
  Con_Substitute -->|mentions| Con_SubstituteIngredient
  Con_SubstituteIngredient -->|mentions| Con_SubstituteName
  Con_SubstituteIngredient -->|mentions| Con_SubstituteValue
  Con_PreparationStepExplanation -->|mentions| Con_HowToStep_Help
  R_H_SameHowToAsRequest -->|mentions| Con_HowToStep_Help
  Con_PreparationStepExplanation -->|mentions| Con_PSEDescription
  Con_PreparationStepExplanation -->|mentions| Con_Images_Help
  Con_Explanation["explanation"]
  Con_CatastropheMitigation -->|mentions| Con_Explanation
  Con_MenuProposal -->|mentions| Con_Note
  Con_MenuProposal -->|mentions| Con_Servings_Help
  Con_MenuProposal -->|mentions| Con_MealType_Help
  Con_MenuProposal -->|mentions| Con_HowToServe_Help
  Con_MenuProposal -->|mentions| Con_Course_Help
  R_H_SameStepInParallel -->|mentions| Con_Course_Help
  Con_Course_Help -->|mentions| Con_Dish_Help
  R_H_SameStepInParallel -->|mentions| Con_Dish_Help
  Q_HelpDishIsStep -->|mentions| Con_Dish_Help
  Con_Course_Help -->|mentions| Con_CourseRecipe_Help
  Con_Answered_HRStatus["Answered"]
  R_HR2_AtLeastOneHelpAccepted -->|mentions| Con_Answered_HRStatus
  R_HR2_AnsweredCanStillBeAnswered -->|mentions| Con_Answered_HRStatus
  Con_Closed_HRStatus["Closed"]
  Q_HRClosedTransition -->|mentions| Con_Closed_HRStatus
  Q_HRClosedTransition -->|mentions| R_HR2_AnsweredCanStillBeAnswered
  R_INV_04["INV-04: An answer may include pictures; accepting a…"]
  R_INV_04 -->|mentions| R_HR2_AnsweredCanStillBeAnswered
  Q_MediaExtensibleEnumWhat -->|mentions| R_Media2_ExtensibleEnum
  Con_Notification -->|mentions| Con_Delivery
  Con_Delivery -->|mentions| Con_DeliveryStatus
  Con_AudienceType["audience Type"]
  Con_Notification -->|mentions| Con_AudienceType
  Q_DistributionList["Distribution list not yet to be implemented"]
  Q_DistributionList -->|mentions| Con_Community_AudienceType
  UI_ShowHelpRequest -->|mentions| Con_HelpRequestMealPlan_RM
  UI_ShowHelp -->|mentions| Con_HelpMealPlan_RM
  Msg_ESD_RecipeToHelpRequest -->|mentions| Con_HelpRequestMealPlan
  R_ESD_CookCannotAnswerOwn -->|mentions| Con_HelpRequestMealPlan
  Msg_ESD_HelpRequestedToNotification -->|mentions| Ev_CookNotified
  Q_ESD_CookNotifiedWho -->|mentions| Ev_CookNotified
  R_INV_21 -->|mentions| Ev_CookNotified
  R_ESD_OnlyPremiumAskChef -->|mentions| Con_Premium_SubscriptionTier
  R_ESD_ChefOnlyWhenPremium -->|mentions| Con_Premium_SubscriptionTier
  R_EM01_R3 -->|mentions| Con_Premium_SubscriptionTier
  R_ESD_ChefReviewsGrandmaPlan -->|mentions| Con_HelpMealPlan_ESD
  R_ESD_HelpMealPlanProviders -->|mentions| Con_HelpMealPlan_ESD
  R_ESD_CookCanAcceptAnswer -->|mentions| Con_HelpMealPlan_ESD
  R_ESD_SystemCancelsOnTimeout -->|mentions| Cmd_CancelHelpRequest
  R_ESD_CookCanCancelOnTimeout -->|mentions| Cmd_CancelHelpRequest
  Q_ESD_CancelActor["Who cancels a help request — the Cook, the System, …"]
  Q_ESD_CancelActor -->|mentions| Cmd_CancelHelpRequest
  Slice_B3_S03 -->|mentions| Cmd_CancelHelpRequest
  HS_ESD_DefineTimeouts["Define timeouts"]
  HS_ESD_DefineTimeouts -->|mentions| R_ESD_SystemCancelsOnTimeout
  Q_ESD_CancelActor -->|mentions| R_ESD_SystemCancelsOnTimeout
  Cmd_TimeOutHelpRequest["Time out help request"]
  Cmd_TimeOutHelpRequest -->|mentions| R_ESD_SystemCancelsOnTimeout
  R_INV_09["INV-09: Unanswered after 12 h: cancelled; a provide…"]
  R_INV_09 -->|mentions| R_ESD_SystemCancelsOnTimeout
  HS_ESD_DefineTimeouts -->|mentions| R_ESD_CookCanCancelOnTimeout
  Q_ESD_CancelActor -->|mentions| R_ESD_CookCanCancelOnTimeout
  R_INV_08["INV-08: The Cook can cancel an open request at any …"]
  R_INV_08 -->|mentions| R_ESD_CookCanCancelOnTimeout
  Q_ESD_AcceptNoCommand["Where is accepting an answer on the timeline?"]
  Q_ESD_AcceptNoCommand -->|mentions| R_ESD_CookCanAcceptAnswer
  Cmd_AcceptHelp["Accept help"]
  Cmd_AcceptHelp -->|mentions| R_ESD_CookCanAcceptAnswer
  R_INV_05["INV-05: An answer may include pictures; accepting a…"]
  R_INV_05 -->|mentions| R_ESD_CookCanAcceptAnswer
  Q_ESD_AcceptNoCommand -->|mentions| Q_HRClosedTransition
  Q_ESD_CancelledStatus -->|mentions| Ev_HelpRequestCancelled
  Q_EM_RejectVsCancelWords -->|mentions| Ev_HelpRequestCancelled
  Slice_B3_S03 -->|mentions| Ev_HelpRequestCancelled
  Q_ESD_RecipeIntoMealPlanRequest["Does a meal-plan help request carry a recipe?"]
  Q_ESD_RecipeIntoMealPlanRequest -->|mentions| Msg_ESD_RecipeToHelpRequest
  Q_ESD_RecipeIntoMealPlanRequest -->|mentions| R_HR_RecipeMandatoryForPSEAndIS
  Q_ESD_CatastropheRecipe["Is the recipe optional only for catastrophes — and …"]
  Q_ESD_CatastropheRecipe -->|mentions| R_HR_RecipeMandatoryForPSEAndIS
  Q_ESD_ShieldLegend["What does the lilac shield sticky mean — invariant,…"]
  Q_GlossaryMarkers["What do blue, green, grey and the ⊞ marker mean on …"]
  Q_ESD_ShieldLegend -->|mentions| Q_GlossaryMarkers
  R_ESD_HelpPrepStepProviders -->|mentions| Con_HelpPreparationStep_ESD
  UI_ShowHelpRequest -->|mentions| Con_HelpRequestCatastrophe_RM
  UI_ShowHelp -->|mentions| Con_HelpCatastrophe_RM
  Msg_ESD_RecipeToHelpRequestCatastrophe -->|mentions| Con_HelpRequestCatastrophe
  R_ESD_NoChefPrepStepCatastrophe -->|mentions| R_HR_ChefSupportOnlyForMenuProposal
  R_ESD_NoChefIngredientSubstitution -->|mentions| R_HR_ChefSupportOnlyForMenuProposal
  R_ESD_NoChefPrepStep -->|mentions| R_HR_ChefSupportOnlyForMenuProposal
  R_INV_32["INV-32: The Chef proposes the courses and a recipe …"]
  R_INV_32 -->|mentions| R_HR_ChefSupportOnlyForMenuProposal
  UI_ShowHelpRequest -->|mentions| Con_HelpRequestIngredient_RM
  Q_ESD_CopyResidues["Are the other-type stickies on the Catastrophe and …"]
  Q_ESD_CopyResidues -->|mentions| Con_HelpRequestIngredient_RM
  UI_ShowHelp -->|mentions| Con_HelpSubstitutions_RM
  Msg_ESD_RecipeIngredientToHelpRequest["Recipe Catalog → Cooking Assistance: Recipe Ingredi…"]
  Msg_ESD_RecipeIngredientToHelpRequest -->|mentions| Con_RecipeIngredient_RM
  Msg_ESD_RecipeIngredientToHelpRequest -->|mentions| Con_HelpRequestIngredients
  R_ESD_HelpSubstitutionsProviders -->|mentions| Con_HelpSubstitutions_ESD
  UI_ShowHelpRequest -->|mentions| Con_HelpRequestPreparationStep_RM
  UI_ShowHelp -->|mentions| Con_HelpPreparationStep_RM
  Msg_ESD_RecipePrepStepToHelpRequest["Recipe Catalog → Cooking Assistance: Recipe Prepara…"]
  Msg_ESD_RecipePrepStepToHelpRequest -->|mentions| Con_RecipePreparationStep_RM
  Msg_ESD_RecipePrepStepToHelpRequest -->|mentions| Con_HelpRequestPreparationStep
  Q_ESD_CopyResidues -->|mentions| Con_HelpRequestPreparationStep
  Q_ESD_CopyResidues -->|mentions| R_ESD_NoChefPrepStepCatastrophe
  R_INV_18["INV-18: Catastrophe help goes to the Community and/…"]
  R_INV_18 -->|mentions| R_ESD_NoChefPrepStepCatastrophe
  Q_ESD_CopyResidues -->|mentions| R_ESD_HelpPrepStepProviders
  R_INV_01["INV-01: Help with a preparation step goes to the Co…"]
  R_INV_01 -->|mentions| R_ESD_HelpPrepStepProviders
  Q_ESD_FourBoardsOneProcess -->|mentions| Cmd_RequestHelpMealPlan
  Slice_B1_S01 -->|mentions| Cmd_RequestHelpMealPlan
  Q_ESD_FourBoardsOneProcess -->|mentions| Cmd_RequestHelpCatastrophe
  Slice_B4_S01 -->|mentions| Cmd_RequestHelpCatastrophe
  Q_ESD_FourBoardsOneProcess -->|mentions| Cmd_RequestHelpIngredients
  Slice_B2_S01 -->|mentions| Cmd_RequestHelpIngredients
  Q_ESD_FourBoardsOneProcess -->|mentions| Cmd_RequestHelpPreparationStep
  Slice_B3_S01 -->|mentions| Cmd_RequestHelpPreparationStep
  Q_ESD_CatastropheRecipe -->|mentions| Msg_ESD_RecipeToHelpRequestCatastrophe
  Q_ESD_CatastropheRecipe -->|mentions| Q_ESD_RecipeIntoMealPlanRequest
  Q_EM01_Q1["Must the Chef's Menu respect the Occasion's dietary…"]
  Q_EM01_Q1 -->|mentions| R_EM01_R2
  R_INV_32 -->|mentions| R_EM01_R2
  Q_EM01_Q2["May a reset push the deadline past the Occasion?"]
  Q_EM01_Q2 -->|mentions| R_EM01_R7
  R_INV_34["INV-34: An Answer is the complete Menu; the Cook ac…"]
  R_INV_34 -->|mentions| R_EM01_R7
  Q_EM01_Q2 -->|mentions| R_EM01_R8
  R_INV_35["INV-35: First request times out after 48 h or 24 h …"]
  R_INV_35 -->|mentions| R_EM01_R8
  Story_US_CA_03 -->|mentions| Con_PreparationStep_EM
  R_EM03_R2 -->|mentions| Con_PreparationStep_EM
  Story_US_CA_03 -->|mentions| Con_Request_EM
  Story_US_CA_04 -->|mentions| Con_Request_EM
  Story_US_CA_03 -->|mentions| Con_Note_EM
  Story_US_CA_02 -->|mentions| Con_Note_EM
  Story_US_CA_04 -->|mentions| Con_Note_EM
  R_EM03_R5["Not accepted: sent again to the same providers with…"]
  R_EM03_R5 -->|mentions| Con_Note_EM
  R_EM04_R6["Not accepted: sent again to the same providers with…"]
  R_EM04_R6 -->|mentions| Con_Note_EM
  R_EM02_R5["Rejected substitutes are kept as notes and not prop…"]
  R_EM02_R5 -->|mentions| Con_Note_EM
  R_EM03_R6 -->|mentions| Con_Note_EM
  R_EM04_R7 -->|mentions| Con_Note_EM
  R_EM03_R7 -->|mentions| Con_Note_EM
  Con_Deadline_EM["Deadline"]
  Story_US_CA_03 -->|mentions| Con_Deadline_EM
  Story_US_CA_02 -->|mentions| Con_Deadline_EM
  Story_US_CA_04 -->|mentions| Con_Deadline_EM
  R_EM01_R8 -->|mentions| Con_Deadline_EM
  R_EM02_R7 -->|mentions| Con_Deadline_EM
  R_EM02_R4["Not accepted: the request stays open and goes to th…"]
  R_EM02_R4 -->|mentions| Con_Deadline_EM
  R_EM03_R8 -->|mentions| Con_Deadline_EM
  R_EM03_R5 -->|mentions| Con_Deadline_EM
  R_EM04_R9 -->|mentions| Con_Deadline_EM
  R_EM04_R6 -->|mentions| Con_Deadline_EM
  Q_EM03_Q1["Are notes shown only for the same step of the same …"]
  Q_EM03_Q1 -->|mentions| R_EM03_R6
  R_INV_07["INV-07: Notes are kept and shown on future requests…"]
  R_INV_07 -->|mentions| R_EM03_R6
  Q_EM02_Q1["If both providers stay silent, should Lena be offer…"]
  Q_EM02_Q1 -->|mentions| R_EM02_R7
  R_INV_17["INV-17: Unanswered after 24 h: cancelled; a provide…"]
  R_INV_17 -->|mentions| R_EM02_R7
  Q_EM04_Q1["Is the Community also notified when Lena asked only…"]
  R_EM04_R4["Community members are notified of every request sen…"]
  Q_EM04_Q1 -->|mentions| R_EM04_R4
  R_INV_21 -->|mentions| R_EM04_R4
  Con_Deadline_EM -->|mentions| HS_ESD_DefineTimeouts
  R_EM01_R8 -->|mentions| HS_ESD_DefineTimeouts
  R_EM01_R9["A new request needs at least 48 h before the Occasi…"]
  R_EM01_R9 -->|mentions| HS_ESD_DefineTimeouts
  R_EM02_R7 -->|mentions| HS_ESD_DefineTimeouts
  R_EM03_R8 -->|mentions| HS_ESD_DefineTimeouts
  R_EM04_R9 -->|mentions| HS_ESD_DefineTimeouts
  Cmd_TimeOutHelpRequest -->|mentions| HS_ESD_DefineTimeouts
  R_INV_09 -->|mentions| HS_ESD_DefineTimeouts
  R_EM01_R3 -->|mentions| Con_Premium_CookStatus
  Q_EM_PerProviderState -->|mentions| R_EM04_R9
  R_INV_26["INV-26: Unanswered: cancelled after 15 min (Communi…"]
  R_INV_26 -->|mentions| R_EM04_R9
  Q_EM_PerProviderState -->|mentions| R_EM04_R6
  R_INV_23["INV-23: Not accepted: sent again to the same provid…"]
  R_INV_23 -->|mentions| R_EM04_R6
  Q_EM_OccasionInHelpRequest -->|mentions| R_EM01_R1
  R_INV_27["INV-27: A request covers exactly one Occasion"]
  R_INV_27 -->|mentions| R_EM01_R1
  Q_EM_PicturesPerType["Which kinds of request may carry pictures?"]
  R_EM03_R3["A request is text only"]
  Q_EM_PicturesPerType -->|mentions| R_EM03_R3
  R_INV_03["INV-03: A request is text only"]
  R_INV_03 -->|mentions| R_EM03_R3
  R_EM04_R3["A catastrophe request can contain photos"]
  Q_EM_PicturesPerType -->|mentions| R_EM04_R3
  R_INV_20["INV-20: A catastrophe request can contain photos"]
  R_INV_20 -->|mentions| R_EM04_R3
  Rel_HR2_ContainsPicture["Help Request contains picture"]
  Q_EM_PicturesPerType -->|mentions| Rel_HR2_ContainsPicture
  Q_EM_RejectVsCancelWords -->|mentions| Q_ESD_CancelledStatus
  Slice_B3_S02 -->|mentions| Cmd_ProvideHelp
  Slice_B2_S02 -->|mentions| Cmd_ProvideHelp
  Slice_B4_S02 -->|mentions| Cmd_ProvideHelp
  Slice_B1_S02 -->|mentions| Cmd_ProvideHelp
  Slice_B3_S04 -->|mentions| Cmd_AcceptHelp
  Ev_HelpAccepted["Help accepted"]
  Slice_B3_S04 -->|mentions| Ev_HelpAccepted
  Slice_B3_S04 -->|mentions| Q_ESD_AcceptNoCommand
  Cmd_RejectHelp["Reject help"]
  Slice_B3_S05 -->|mentions| Cmd_RejectHelp
  Ev_HelpRejected["Help rejected"]
  Slice_B3_S05 -->|mentions| Ev_HelpRejected
  Slice_B3_S06 -->|mentions| Cmd_TimeOutHelpRequest
  Ev_HelpRequestTimedOut["Help request timed out"]
  Slice_B3_S06 -->|mentions| Ev_HelpRequestTimedOut
  R_INV_01 -->|mentions| R_EM03_R1
  R_INV_02["INV-02: A request can only have one step: one numbe…"]
  R_INV_02 -->|mentions| R_EM03_R2
  R_EM03_R4["An answer may include pictures; accepting an answer…"]
  R_INV_04 -->|mentions| R_EM03_R4
  R_INV_05 -->|mentions| R_EM03_R4
  R_INV_06["INV-06: Not accepted: sent again to the same provid…"]
  R_INV_06 -->|mentions| R_EM03_R5
  R_INV_08 -->|mentions| R_EM03_R7
  R_INV_16["INV-16: The Cook can cancel an open request at any …"]
  R_INV_16 -->|mentions| R_EM03_R7
  R_INV_25["INV-25: The Cook can cancel an open request at any …"]
  R_INV_25 -->|mentions| R_EM03_R7
  R_INV_09 -->|mentions| R_EM03_R8
  R_INV_10["INV-10: Help with Ingredients goes to the Community…"]
  R_INV_10 -->|mentions| R_EM02_R1
  R_INV_11["INV-11: A request covers one ingredient in any reci…"]
  R_INV_11 -->|mentions| R_EM02_R2
  R_INV_12["INV-12: An answer can propose several substitutes, …"]
  R_EM02_R3["An answer can propose several substitutes, each one…"]
  R_INV_12 -->|mentions| R_EM02_R3
  R_INV_13["INV-13: An answer can propose several substitutes, …"]
  R_INV_13 -->|mentions| R_EM02_R3
  R_INV_14["INV-14: Not accepted: the request stays open and go…"]
  R_INV_14 -->|mentions| R_EM02_R4
  R_INV_15["INV-15: Rejected substitutes are kept as notes and …"]
  R_INV_15 -->|mentions| R_EM02_R5
  R_INV_18 -->|mentions| R_EM04_R1
  R_INV_19["INV-19: A request describes one catastrophe with on…"]
  R_INV_19 -->|mentions| R_EM04_R2
  R_INV_22["INV-22: Accepting an answer closes the whole request"]
  R_INV_22 -->|mentions| R_EM04_R5
  R_INV_24["INV-24: Notes are kept and shown on future requests"]
  R_INV_24 -->|mentions| R_EM04_R7
  R_INV_28 -->|mentions| R_EM01_R3
  R_INV_29["INV-29: A Cook picks a Chef by name and can have se…"]
  R_INV_29 -->|mentions| R_EM01_R4
  R_INV_30["INV-30: Only Chefs who can answer in time can be se…"]
  R_EM01_R5["Only Chefs who can answer in time can be selected, …"]
  R_INV_30 -->|mentions| R_EM01_R5
  R_INV_31["INV-31: A new request needs at least 48 h before th…"]
  R_INV_31 -->|mentions| R_EM01_R9
  R_INV_33["INV-33: A Chef can review any Menu from the Grandma…"]
  R_INV_33 -->|mentions| R_EM01_R6
  R_INV_36["INV-36: A Cook never answers their own request"]
  R_INV_36 -->|mentions| R_ESD_CookCannotAnswerOwn
  R_INV_28 -->|mentions| R_ESD_OnlyPremiumAskChef
  R_INV_28 -->|mentions| R_ESD_ChefOnlyWhenPremium
  R_INV_29 -->|mentions| R_ESD_ChefNeedsToBeSelected
  R_INV_33 -->|mentions| R_ESD_ChefReviewsGrandmaPlan
  R_INV_37["INV-37: An answer must match its request (same type…"]
  R_INV_37 -->|mentions| R_H_AnswerTypeSameAsRequestType
  R_INV_37 -->|mentions| R_H_SameRecipeAsRequest
  R_INV_37 -->|mentions| R_H_SameHowToAsRequest
  R_INV_37 -->|mentions| R_H_SameIngredientIdAsRequest
  R_INV_05 -->|mentions| R_HR2_AtLeastOneHelpAccepted
  R_INV_01 -->|mentions| R_ESD_NoChefPrepStep
  R_INV_10 -->|mentions| R_ESD_NoChefIngredientSubstitution
  R_INV_10 -->|mentions| R_ESD_HelpSubstitutionsProviders
  Scn_US_CA_01a_R1_E1["Lena asks Marco for a Menu for 'Mother-in-law visit…"]
  Ex_EM01_R1_E1["Lena asks Marco for a Menu for 'Mother-in-law visit…"]
  Scn_US_CA_01a_R1_E1 -->|mentions| Ex_EM01_R1_E1
  Scn_US_CA_01a_R1_E2["Menus for Saturday dinner and Sunday lunch are two …"]
  Ex_EM01_R1_E2["Lena needs Menus for Saturday dinner and Sunday lun…"]
  Scn_US_CA_01a_R1_E2 -->|mentions| Ex_EM01_R1_E2
  Scn_US_CA_01a_R1_E3["Lena's Occasion is named '   '"]
  Ex_Impl_US_CA_01_R1_E3["Lena's Occasion is named '   ' → refused, the Occas…"]
  Scn_US_CA_01a_R1_E3 -->|mentions| Ex_Impl_US_CA_01_R1_E3
  Scn_US_CA_01a_R1_E4["Lena's Occasion has the <field> '  '"]
  Ex_Impl_US_CA_01_R1_E4["Lena's Occasion lists the dietary need '  ' or has …"]
  Scn_US_CA_01a_R1_E4 -->|mentions| Ex_Impl_US_CA_01_R1_E4
  Scn_US_CA_01a_R1_E5["Lena's Occasion has 101 guests"]
  Ex_Impl_US_CA_01_R1_E5["Lena's Occasion has 101 guests → refused, an Occasi…"]
  Scn_US_CA_01a_R1_E5 -->|mentions| Ex_Impl_US_CA_01_R1_E5
  Scn_US_CA_01a_R3_E1["Tom on the free plan asks Marco"]
  Ex_EM01_R3_E1["Tom (free plan) asks Marco → no request, upgrade of…"]
  Scn_US_CA_01a_R3_E1 -->|mentions| Ex_EM01_R3_E1
  Scn_US_CA_01a_R3_E2["Lena's premium ended yesterday"]
  Ex_EM01_R3_E2["Lena's premium ended yesterday → no request, upgrad…"]
  Scn_US_CA_01a_R3_E2 -->|mentions| Ex_EM01_R3_E2
  Scn_US_CA_01a_R3_E3["Lena's premium ends while her request is open"]
  Ex_EM01_R3_E3["Lena's premium ends Tuesday, request open → closed …"]
  Scn_US_CA_01a_R3_E3 -->|mentions| Ex_EM01_R3_E3
  Backlog_01 -->|mentions| Ex_EM01_R3_E3
  Scn_US_CA_01a_R4_E1["Lena picks Marco"]
  Ex_EM01_R4_E1["Lena picks Marco → only Marco receives it"]
  Scn_US_CA_01a_R4_E1 -->|mentions| Ex_EM01_R4_E1
  Scn_US_CA_01a_R4_E2["Lena asks Marco and Ana and accepts Marco's Menu"]
  Ex_EM01_R4_E2["Lena asks Marco and Ana, accepts Marco's Menu → Mar…"]
  Scn_US_CA_01a_R4_E2 -->|mentions| Ex_EM01_R4_E2
  Scn_US_CA_01a_R4_E3["Lena closes Ana's request herself"]
  Ex_EM01_R4_E3["Lena closes Ana's request herself → closed, Ana told"]
  Scn_US_CA_01a_R4_E3 -->|mentions| Ex_EM01_R4_E3
  Scn_US_CA_01a_R4_E4["Lena, who is also a Chef, picks herself"]
  Ex_Impl_US_CA_01_R4_E4["Lena, who is also a Chef, picks herself → refused, …"]
  Scn_US_CA_01a_R4_E4 -->|mentions| Ex_Impl_US_CA_01_R4_E4
  Scn_US_CA_01a_R5_E1["Sam in New York can answer in time"]
  Ex_EM01_R5_E1["Deadline Fri 19:00 CET; Sam in New York works Thu u…"]
  Scn_US_CA_01a_R5_E1 -->|mentions| Ex_EM01_R5_E1
  Backlog_02["#2 INV-30 Chef availability/time zone; `nextChef` (…"]
  Backlog_02 -->|mentions| Ex_EM01_R5_E1
  Scn_US_CA_01a_R5_E2["Sam is away until Saturday"]
  Ex_EM01_R5_E2["Sam is away until Saturday → Sam is not listed"]
  Scn_US_CA_01a_R5_E2 -->|mentions| Ex_EM01_R5_E2
  Backlog_02 -->|mentions| Ex_EM01_R5_E2
  Scn_US_CA_01a_R9_E1["Asked Thursday 19:00 for Saturday 19:00"]
  Ex_EM01_R9_E1["Asked Thu 19:00 for Sat 19:00 → sent, deadline Fri …"]
  Scn_US_CA_01a_R9_E1 -->|mentions| Ex_EM01_R9_E1
  Scn_US_CA_01a_R9_E2["Asked Thursday 20:00 for Saturday 19:00"]
  Ex_EM01_R9_E2["Asked Thu 20:00 for Sat 19:00 → refused, 48 h needed"]
  Scn_US_CA_01a_R9_E2 -->|mentions| Ex_EM01_R9_E2
  Scn_US_CA_01b_R2_E1["Marco proposes starter, main and dessert"]
  Ex_EM01_R2_E1["Marco proposes starter, main and dessert → 3 course…"]
  Scn_US_CA_01b_R2_E1 -->|mentions| Ex_EM01_R2_E1
  Scn_US_CA_01b_R2_E2["Marco proposes main and dessert only"]
  Ex_EM01_R2_E2["Marco proposes main and dessert only → valid 2-cour…"]
  Scn_US_CA_01b_R2_E2 -->|mentions| Ex_EM01_R2_E2
  Scn_US_CA_01b_R2_E3["A crème fraîche substitute is never asked of Marco"]
  Ex_EM01_R2_E3["Lena asks Marco for a crème fraîche substitute → no…"]
  Scn_US_CA_01b_R2_E3 -->|mentions| Ex_EM01_R2_E3
  Scn_US_CA_01b_R2_E4["Marco proposes 11 courses"]
  Ex_Impl_US_CA_01_R2_E4["Marco proposes 11 courses → refused, a Menu has at …"]
  Scn_US_CA_01b_R2_E4 -->|mentions| Ex_Impl_US_CA_01_R2_E4
  Scn_US_CA_01b_R2_E5["Marco's Menu serves 101"]
  Ex_Impl_US_CA_01_R2_E5["Marco's Menu serves 101 → refused, a Menu serves 1 …"]
  Scn_US_CA_01b_R2_E5 -->|mentions| Ex_Impl_US_CA_01_R2_E5
  Scn_US_CA_01b_R6_E1["Lena asks Marco to review Grandma's 'Lasagne and sa…"]
  Ex_EM01_R6_E1["Grandma proposed 'Lasagne and salad'; Lena asks Mar…"]
  Scn_US_CA_01b_R6_E1 -->|mentions| Ex_EM01_R6_E1
  Scn_US_CA_01b_R6_E2["Lena has no Grandma Menu"]
  Ex_EM01_R6_E2["Lena has no Grandma Menu → review option not offered"]
  Scn_US_CA_01b_R6_E2 -->|mentions| Ex_EM01_R6_E2
  Backlog_03["#3 @planned 01b R6.E2 (review option is the client'…"]
  Backlog_03 -->|mentions| Ex_EM01_R6_E2
  Q_Run_ReviewOptionR6E2["Is offering the review option (US-CA-01 R6.E2) the …"]
  Q_Run_ReviewOptionR6E2 -->|mentions| Ex_EM01_R6_E2
  Scn_US_CA_01b_R7_E1["Lena accepts Marco's Menu"]
  Ex_EM01_R7_E1["Lena accepts Marco's Menu → request closed"]
  Scn_US_CA_01b_R7_E1 -->|mentions| Ex_EM01_R7_E1
  Scn_US_CA_01b_R7_E2["Lena never responds"]
  Ex_EM01_R7_E2["Lena never responds → Menu stays with her, nothing …"]
  Scn_US_CA_01b_R7_E2 -->|mentions| Ex_EM01_R7_E2
  Scn_US_CA_01b_R7_E3["Lena rejects on Wednesday 18:00"]
  Ex_EM01_R7_E3["Lena rejects Wed 18:00 → stays open; Marco may answ…"]
  Scn_US_CA_01b_R7_E3 -->|mentions| Ex_EM01_R7_E3
  Scn_US_CA_01b_R7_E4["Lena rejects and passes it to Ana"]
  Ex_EM01_R7_E4["Lena rejects and passes it to Ana → Ana gets it, do…"]
  Scn_US_CA_01b_R7_E4 -->|mentions| Ex_EM01_R7_E4
  Backlog_02 -->|mentions| Ex_EM01_R7_E4
  Scn_US_CA_01b_R7_E5["Lena tries to pass it to Sam, away next week"]
  Ex_EM01_R7_E5["Lena tries to pass it to Sam, away next week → Sam …"]
  Scn_US_CA_01b_R7_E5 -->|mentions| Ex_EM01_R7_E5
  Backlog_02 -->|mentions| Ex_EM01_R7_E5
  Scn_US_CA_01b_R7_E6["Lena rejects on Friday 21:00 with the Occasion on S…"]
  Ex_EM01_R7_E6["Lena rejects Fri 21:00, Occasion Sat 19:00 → deadli…"]
  Scn_US_CA_01b_R7_E6 -->|mentions| Ex_EM01_R7_E6
  Backlog_25 -->|mentions| Ex_EM01_R7_E6
  Q_Run_GraphWording["Which wording of US-CA-03 R5.E2/R7 and Ex_EM01_R7_E…"]
  Q_Run_GraphWording -->|mentions| Ex_EM01_R7_E6
  Scn_US_CA_01b_R7_E7["Lena cancels before any answer"]
  Ex_EM01_R7_E7["Lena cancels before any answer → withdrawn, Marco t…"]
  Scn_US_CA_01b_R7_E7 -->|mentions| Ex_EM01_R7_E7
  Scn_US_CA_01b_R7_E8["Marco sends a second Menu before Lena decides"]
  Ex_Impl_US_CA_01_R7_E8["Marco sends a second Menu before Lena decides on hi…"]
  Scn_US_CA_01b_R7_E8 -->|mentions| Ex_Impl_US_CA_01_R7_E8
  Scn_US_CA_01c_R8_E1["Asked Monday 18:00"]
  Ex_EM01_R8_E1["Asked Mon 18:00 → deadline Wed 18:00"]
  Scn_US_CA_01c_R8_E1 -->|mentions| Ex_EM01_R8_E1
  Scn_US_CA_01c_R8_E2["Asked Thursday 10:00 for Saturday 19:00"]
  Ex_EM01_R8_E2["Asked Thu 10:00 → deadline Fri 19:00"]
  Scn_US_CA_01c_R8_E2 -->|mentions| Ex_EM01_R8_E2
  Scn_US_CA_01c_R8_E3_L22["Marco silent until Wednesday 18:00 — the request ti…"]
  Ex_EM01_R8_E3["Marco silent until Wed 18:00 → times out, Ana sugge…"]
  Scn_US_CA_01c_R8_E3_L22 -->|mentions| Ex_EM01_R8_E3
  Scn_US_CA_01c_R8_E3_L29["Marco silent until Wednesday 18:00"]
  Scn_US_CA_01c_R8_E3_L29 -->|mentions| Ex_EM01_R8_E3
  Backlog_02 -->|mentions| Ex_EM01_R8_E3
  Scn_US_CA_01c_R8_E4["Lena takes Ana on Wednesday 18:00"]
  Ex_EM01_R8_E4["Lena takes Ana Wed 18:00 → Ana's deadline Fri 18:00"]
  Scn_US_CA_01c_R8_E4 -->|mentions| Ex_EM01_R8_E4
  Backlog_02 -->|mentions| Ex_EM01_R8_E4
  Scn_US_CA_01c_R8_E5["Lena takes Ana on Friday 19:00"]
  Ex_EM01_R8_E5["Lena takes Ana Fri 19:00 → deadline Sun 19:00, note…"]
  Scn_US_CA_01c_R8_E5 -->|mentions| Ex_EM01_R8_E5
  Backlog_02 -->|mentions| Ex_EM01_R8_E5
  Backlog_25 -->|mentions| Ex_EM01_R8_E5
  Q_Run_GraphWording -->|mentions| Ex_EM01_R8_E5
  Scn_US_CA_01c_R8_E6["Marco answers Wednesday 17:58"]
  Ex_EM01_R8_E6["Marco answers Wed 17:58 → answer counts, no timeout"]
  Scn_US_CA_01c_R8_E6 -->|mentions| Ex_EM01_R8_E6
  Scn_US_CA_01c_R8_E7["Lena rejects Marco's Menu Thursday 20:00, Occasion …"]
  Ex_Impl_US_CA_01_R8_E7["Lena rejects Marco's Menu Thu 20:00, Occasion Sat 1…"]
  Scn_US_CA_01c_R8_E7 -->|mentions| Ex_Impl_US_CA_01_R8_E7
  Scn_US_CA_02_R1_E1["Lena asks Grandma for a crème fraîche substitute"]
  Ex_EM02_R1_E1["Lena asks Grandma for a crème fraîche substitute → …"]
  Scn_US_CA_02_R1_E1 -->|mentions| Ex_EM02_R1_E1
  Scn_US_CA_02_R1_E2["Lena asks the Community and Grandma together"]
  Ex_EM03_R1_E2["Lena asks the Community and Grandma together → both…"]
  Scn_US_CA_02_R1_E2 -->|mentions| Ex_EM03_R1_E2
  Scn_US_CA_03_R1_E2["Lena asks the Community and Grandma together"]
  Scn_US_CA_03_R1_E2 -->|mentions| Ex_EM03_R1_E2
  Scn_US_CA_04_R1_E2["Lena asks the Community and Grandma together"]
  Scn_US_CA_04_R1_E2 -->|mentions| Ex_EM03_R1_E2
  Scn_US_CA_02_R1_E3["Tom on the free plan asks the Community"]
  Ex_EM02_R1_E3["Tom (free plan) asks the Community → request sent"]
  Scn_US_CA_02_R1_E3 -->|mentions| Ex_EM02_R1_E3
  Scn_US_CA_02_R1_E4["Asking chef Marco is refused"]
  Ex_EM02_R1_E4["Lena looks for help providers → Chef Marco not offe…"]
  Scn_US_CA_02_R1_E4 -->|mentions| Ex_EM02_R1_E4
  Scn_US_CA_04_R1_E4["Asking chef Marco is refused"]
  Scn_US_CA_04_R1_E4 -->|mentions| Ex_EM02_R1_E4
  Scn_US_CA_02_R2_E1["200 g crème fraîche in tomato soup, the shop has no…"]
  Ex_EM02_R2_E1["200 g crème fraîche in tomato soup, shop has none →…"]
  Scn_US_CA_02_R2_E1 -->|mentions| Ex_EM02_R2_E1
  Scn_US_CA_02_R2_E2["Bacon in carbonara for a vegetarian guest"]
  Ex_EM02_R2_E2["Bacon in carbonara for a vegetarian guest → shows '…"]
  Scn_US_CA_02_R2_E2 -->|mentions| Ex_EM02_R2_E2
  Scn_US_CA_02_R2_E3["Crème fraîche and bacon mean two requests"]
  Ex_EM02_R2_E3["Crème fraîche and bacon → two requests"]
  Scn_US_CA_02_R2_E3 -->|mentions| Ex_EM02_R2_E3
  Scn_US_CA_02_R3_E1["Grandma proposes yogurt, quark and sour cream; Lena…"]
  Ex_EM02_R3_E1["Grandma proposes yogurt, quark, sour cream; Lena ta…"]
  Scn_US_CA_02_R3_E1 -->|mentions| Ex_EM02_R3_E1
  Scn_US_CA_02_R3_E2["Jonas proposes yogurt, Mia mascarpone; Lena takes J…"]
  Ex_EM02_R3_E2["Jonas proposes yogurt, Mia mascarpone; Lena takes J…"]
  Scn_US_CA_02_R3_E2 -->|mentions| Ex_EM02_R3_E2
  Scn_US_CA_02_R3_E3["Grandma proposes a mix or quark; Lena takes the mix"]
  Ex_EM02_R3_E3["Grandma proposes '100 g mascarpone + 100 g yogurt' …"]
  Scn_US_CA_02_R3_E3 -->|mentions| Ex_EM02_R3_E3
  Scn_US_CA_02_R3_E4["Lena accepted the mix but cooks with mascarpone only"]
  Ex_EM02_R3_E4["Lena accepted the mix but cooks with mascarpone onl…"]
  Scn_US_CA_02_R3_E4 -->|mentions| Ex_EM02_R3_E4
  Scn_US_CA_02_R3_E5["Both asked, Lena accepts Grandma's quark"]
  Ex_EM02_R3_E5["Both asked, Lena accepts Grandma's quark → closed f…"]
  Scn_US_CA_02_R3_E5 -->|mentions| Ex_EM02_R3_E5
  Scn_US_CA_02_R4_E1["Lena doesn't accept Grandma's sour cream on Monday …"]
  Ex_EM02_R4_E1["Lena doesn't accept Grandma's sour cream, Mon 11:00…"]
  Scn_US_CA_02_R4_E1 -->|mentions| Ex_EM02_R4_E1
  Scn_US_CA_02_R4_E2["Jonas finds no good substitute for saffron"]
  Ex_EM02_R4_E2["Jonas: 'no good substitute for saffron' → not accep…"]
  Scn_US_CA_02_R4_E2 -->|mentions| Ex_EM02_R4_E2
  Scn_US_CA_02_R4_E3["Both asked, nothing accepted"]
  Ex_EM03_R5_E2["Both asked, nothing accepted → sent again to both"]
  Scn_US_CA_02_R4_E3 -->|mentions| Ex_EM03_R5_E2
  Scn_US_CA_03_R5_E2["Nothing accepted while both were asked"]
  Scn_US_CA_03_R5_E2 -->|mentions| Ex_EM03_R5_E2
  Backlog_25 -->|mentions| Ex_EM03_R5_E2
  Q_Run_GraphWording -->|mentions| Ex_EM03_R5_E2
  Scn_US_CA_02_R5_E1["Lena rejects mascarpone, too heavy"]
  Ex_EM02_R5_E1["Lena rejects mascarpone, too heavy → note 'mascarpo…"]
  Scn_US_CA_02_R5_E1 -->|mentions| Ex_EM02_R5_E1
  Scn_US_CA_02_R5_E2["The request sent again shows the note and keeps mas…"]
  Ex_EM02_R5_E2["Request sent again → Community sees note, no mascar…"]
  Scn_US_CA_02_R5_E2 -->|mentions| Ex_EM02_R5_E2
  Scn_US_CA_02_R5_E3["Next week, crème fraîche in mushroom sauce"]
  Ex_EM02_R5_E3["Next week: crème fraîche in mushroom sauce → note c…"]
  Scn_US_CA_02_R5_E3 -->|mentions| Ex_EM02_R5_E3
  Scn_US_CA_02_R6_E1["Lena cancels: found it at her neighbour's"]
  Ex_EM02_R6_E1["Lena cancels: 'found it at my neighbour's' → closed…"]
  Scn_US_CA_02_R6_E1 -->|mentions| Ex_EM02_R6_E1
  Scn_US_CA_02_R6_E2["Lena cancels without a note"]
  Ex_EM03_R7_E2["Lena cancels without a note → closed"]
  Scn_US_CA_02_R6_E2 -->|mentions| Ex_EM03_R7_E2
  Scn_US_CA_03_R7_E2["Lena cancels without a note"]
  Scn_US_CA_03_R7_E2 -->|mentions| Ex_EM03_R7_E2
  Backlog_25 -->|mentions| Ex_EM03_R7_E2
  Q_Run_GraphWording -->|mentions| Ex_EM03_R7_E2
  Scn_US_CA_02_R7_E1["Only the Community asked on Monday at 18:00, silent…"]
  Ex_EM02_R7_E1["Only Community asked Mon 18:00, silent until Tue 18…"]
  Scn_US_CA_02_R7_E1 -->|mentions| Ex_EM02_R7_E1
  Scn_US_CA_02_R7_E2["Only Grandma asked on Monday at 10:00, silent until…"]
  Ex_EM02_R7_E2["Only Grandma asked Mon 10:00, silent until Tue 10:0…"]
  Scn_US_CA_02_R7_E2 -->|mentions| Ex_EM02_R7_E2
  Scn_US_CA_02_R7_E3["Both asked, both silent for 24 hours"]
  Ex_EM02_R7_E3["Both asked, both silent 24 h → cancelled, Lena told"]
  Scn_US_CA_02_R7_E3 -->|mentions| Ex_EM02_R7_E3
  Scn_US_CA_02_R7_E4["Jonas answers on Tuesday at 17:59"]
  Ex_EM02_R7_E4["Jonas answers Tue 17:59 → answer counts"]
  Scn_US_CA_02_R7_E4 -->|mentions| Ex_EM02_R7_E4
  Scn_US_CA_03_R1_E1["Lena asks Grandma about step 4 of her Hollandaise"]
  Ex_EM03_R1_E1["Lena asks Grandma about step 4 of Hollandaise → Gra…"]
  Scn_US_CA_03_R1_E1 -->|mentions| Ex_EM03_R1_E1
  Scn_US_CA_03_R1_E3["Tom on the free plan asks about step 2 of his bread"]
  Ex_EM03_R1_E3["Tom (free plan) asks about step 2 of his bread → re…"]
  Scn_US_CA_03_R1_E3 -->|mentions| Ex_EM03_R1_E3
  Scn_US_CA_03_R1_E4["Marco, the chef who proposed the Hollandaise, is no…"]
  Ex_EM03_R1_E4["Marco proposed the Hollandaise; Lena looks for help…"]
  Scn_US_CA_03_R1_E4 -->|mentions| Ex_EM03_R1_E4
  Scn_US_CA_03_R2_E1["Lena's request shows the recipe, the step and her q…"]
  Ex_EM03_R2_E1["Step 4: 'How do I keep the sauce from splitting?' →…"]
  Scn_US_CA_03_R2_E1 -->|mentions| Ex_EM03_R2_E1
  Scn_US_CA_03_R2_E2["Unsure about steps 4 and 6 means two requests"]
  Ex_EM03_R2_E2["Unsure about steps 4 and 6 → two requests"]
  Scn_US_CA_03_R2_E2 -->|mentions| Ex_EM03_R2_E2
  Scn_US_CA_03_R2_E3["Lena cannot add step 6 to her open request on step 4"]
  Ex_EM03_R2_E3["Lena tries to add step 6 to her open request on ste…"]
  Scn_US_CA_03_R2_E3 -->|mentions| Ex_EM03_R2_E3
  Scn_US_CA_03_R3_E1["A photo cannot be attached to the request"]
  Ex_EM03_R3_E1["Lena tries to attach a photo of the split sauce → n…"]
  Scn_US_CA_03_R3_E1 -->|mentions| Ex_EM03_R3_E1
  Scn_US_CA_03_R4_E1["Grandma answers with three photos"]
  Ex_EM03_R4_E1["Grandma: 'butter in a thin stream' + 3 photos → Len…"]
  Scn_US_CA_03_R4_E1 -->|mentions| Ex_EM03_R4_E1
  Scn_US_CA_03_R4_E3_L65["Jonas and Mia both answer"]
  Ex_EM03_R4_E3["Jonas and Mia answer; Lena accepts Mia's → closed"]
  Scn_US_CA_03_R4_E3_L65 -->|mentions| Ex_EM03_R4_E3
  Scn_US_CA_03_R4_E3_L72["Lena accepts Mia's answer"]
  Scn_US_CA_03_R4_E3_L72 -->|mentions| Ex_EM03_R4_E3
  Scn_US_CA_03_R4_E2["Lena accepts Grandma's answer"]
  Ex_EM03_R4_E2["Lena accepts Grandma's answer → closed"]
  Scn_US_CA_03_R4_E2 -->|mentions| Ex_EM03_R4_E2
  Scn_US_CA_03_R4_E4["Accepting Grandma's answer closes the request for t…"]
  Ex_EM03_R4_E4["Both asked, Lena accepts Grandma's → closed for Com…"]
  Scn_US_CA_03_R4_E4 -->|mentions| Ex_EM03_R4_E4
  Scn_US_CA_03_R5_E1["Lena rejects Grandma's answer with a note"]
  Ex_EM03_R5_E1["Fri 20:00, Lena: 'warm water didn't help' → sent ag…"]
  Scn_US_CA_03_R5_E1 -->|mentions| Ex_EM03_R5_E1
  Scn_US_CA_03_R6_E1["Next month the note is shown again"]
  Ex_EM03_R6_E1["Next month Lena asks about step 4 again → note 'war…"]
  Scn_US_CA_03_R6_E1 -->|mentions| Ex_EM03_R6_E1
  Scn_US_CA_03_R7_E1["Lena cancels with a note"]
  Ex_EM03_R7_E1["Lena cancels: 'an ice cube saved it' → closed, prov…"]
  Scn_US_CA_03_R7_E1 -->|mentions| Ex_EM03_R7_E1
  Backlog_25 -->|mentions| Ex_EM03_R7_E1
  Q_Run_GraphWording -->|mentions| Ex_EM03_R7_E1
  Scn_US_CA_03_R8_E1["Only the Community was asked and stayed silent"]
  Ex_EM03_R8_E1["Only Community asked Fri 18:00, silent until Sat 06…"]
  Scn_US_CA_03_R8_E1 -->|mentions| Ex_EM03_R8_E1
  Scn_US_CA_03_R8_E2["Only Grandma was asked and stayed silent"]
  Ex_EM03_R8_E2["Only Grandma asked Fri 18:00, silent until Sat 06:0…"]
  Scn_US_CA_03_R8_E2 -->|mentions| Ex_EM03_R8_E2
  Scn_US_CA_03_R8_E3["Both were asked and both stayed silent"]
  Ex_EM03_R8_E3["Both asked, both silent 12 h → cancelled, Lena told"]
  Scn_US_CA_03_R8_E3 -->|mentions| Ex_EM03_R8_E3
  Scn_US_CA_03_R8_E4["An answer one minute before the deadline counts"]
  Ex_EM03_R8_E4["Jonas answers Sat 05:59 → answer counts"]
  Scn_US_CA_03_R8_E4 -->|mentions| Ex_EM03_R8_E4
  Scn_US_CA_03_S3_E1["Lena cannot answer her own request"]
  Ex_Impl_US_CA_03_S3_E1["Lena tries to answer her own request about step 4 →…"]
  Scn_US_CA_03_S3_E1 -->|mentions| Ex_Impl_US_CA_03_S3_E1
  Scn_US_CA_03_S3_E2["An answer about another step is refused"]
  Ex_Impl_US_CA_03_S3_E2["Grandma answers Lena's step-4 request with an expla…"]
  Scn_US_CA_03_S3_E2 -->|mentions| Ex_Impl_US_CA_03_S3_E2
  Scn_US_CA_03_S3_E3["An answer with 11 photos is refused"]
  Ex_Impl_US_CA_03_S3_E3["Grandma's answer carries 11 photos → refused and se…"]
  Scn_US_CA_03_S3_E3 -->|mentions| Ex_Impl_US_CA_03_S3_E3
  Scn_US_CA_03_S3_E4["A rejected answer is never accepted later"]
  Ex_Impl_US_CA_03_S3_E4["Lena rejected Grandma's answer ('warm water didn't …"]
  Scn_US_CA_03_S3_E4 -->|mentions| Ex_Impl_US_CA_03_S3_E4
  Scn_US_CA_04_R1_E1["Saturday 18:40, Lena asks Grandma about her burnt r…"]
  Ex_EM04_R1_E1["Sat 18:40, Lena asks Grandma about her burnt roast …"]
  Scn_US_CA_04_R1_E1 -->|mentions| Ex_EM04_R1_E1
  Scn_US_CA_04_R1_E3["Tom on the free plan asks about his collapsed souff…"]
  Ex_EM04_R1_E3["Tom (free plan) asks about his collapsed soufflé → …"]
  Scn_US_CA_04_R1_E3 -->|mentions| Ex_EM04_R1_E3
  Scn_US_CA_04_R2_E1["Roast chicken burnt on the bottom, guests at 19:00"]
  Ex_EM04_R2_E1["'Roast chicken burnt on the bottom, guests at 19:00…"]
  Scn_US_CA_04_R2_E1 -->|mentions| Ex_EM04_R2_E1
  Scn_US_CA_04_R2_E2["Lena adds her recipe"]
  Ex_EM04_R2_E2["Lena adds her recipe 'Roast chicken' → recipe shown"]
  Scn_US_CA_04_R2_E2 -->|mentions| Ex_EM04_R2_E2
  Scn_US_CA_04_R2_E3["Lena gives no recipe"]
  Ex_EM04_R2_E3["Lena gives no recipe → sent without recipe"]
  Scn_US_CA_04_R2_E3 -->|mentions| Ex_EM04_R2_E3
  Scn_US_CA_04_R2_E4["The rice burns too"]
  Ex_EM04_R2_E4["The rice burns too → second request"]
  Scn_US_CA_04_R2_E4 -->|mentions| Ex_EM04_R2_E4
  Scn_US_CA_04_R3_E1["Lena adds a photo of the burnt bottom"]
  Ex_EM04_R3_E1["Lena adds a photo of the burnt bottom → providers s…"]
  Scn_US_CA_04_R3_E1 -->|mentions| Ex_EM04_R3_E1
  Scn_US_CA_04_R4_E1["Lena asks the Community at 18:40"]
  Ex_EM04_R4_E1["Lena asks the Community at 18:40 → Jonas and Mia no…"]
  Scn_US_CA_04_R4_E1 -->|mentions| Ex_EM04_R4_E1
  Scn_US_CA_04_R5_E1["Grandma's mitigation accepted at 18:44"]
  Ex_EM04_R5_E1["Grandma: 'cut off the burnt part, make a fresh sauc…"]
  Scn_US_CA_04_R5_E1 -->|mentions| Ex_EM04_R5_E1
  Scn_US_CA_04_R5_E2["Both asked; Lena accepts Jonas's answer at 18:45"]
  Ex_EM04_R5_E2["Both asked; Lena accepts Jonas's answer 18:45 → clo…"]
  Scn_US_CA_04_R5_E2 -->|mentions| Ex_EM04_R5_E2
  Scn_US_CA_04_R6_E1["18:47 'still tastes smoky'"]
  Ex_EM04_R6_E1["18:47 Lena: 'still tastes smoky' → sent again to Gr…"]
  Scn_US_CA_04_R6_E1 -->|mentions| Ex_EM04_R6_E1
  Scn_US_CA_04_R6_E2["Both asked, nothing accepted at 18:47"]
  Ex_EM04_R6_E2["Both asked, nothing accepted 18:47 → Community unti…"]
  Scn_US_CA_04_R6_E2 -->|mentions| Ex_EM04_R6_E2
  Scn_US_CA_04_R7_E1["Next month, burnt roast chicken again, with the rec…"]
  Ex_EM04_R7_E1["Next month: burnt roast chicken again → note 'still…"]
  Scn_US_CA_04_R7_E1 -->|mentions| Ex_EM04_R7_E1
  Scn_US_CA_04_R8_E1["18:50 Lena cancels: 'ordered pizza'"]
  Ex_EM04_R8_E1["18:50 Lena cancels: 'ordered pizza' → closed, provi…"]
  Scn_US_CA_04_R8_E1 -->|mentions| Ex_EM04_R8_E1
  Scn_US_CA_04_R9_E1["Only the Community asked at 18:40, silent until 18:…"]
  Ex_EM04_R9_E1["Only Community asked 18:40, silent until 18:55 → ca…"]
  Scn_US_CA_04_R9_E1 -->|mentions| Ex_EM04_R9_E1
  Scn_US_CA_04_R9_E2["Only Grandma asked at 18:40, silent until 18:45"]
  Ex_EM04_R9_E2["Only Grandma asked 18:40, silent until 18:45 → canc…"]
  Scn_US_CA_04_R9_E2 -->|mentions| Ex_EM04_R9_E2
  Scn_US_CA_04_R9_E3["Both asked, Grandma silent at 18:45"]
  Ex_EM04_R9_E3["Both asked, Grandma silent at 18:45 → only Grandma'…"]
  Scn_US_CA_04_R9_E3 -->|mentions| Ex_EM04_R9_E3
  Scn_US_CA_04_R9_E4["Both asked, both silent until 18:55"]
  Ex_EM04_R9_E4["Both asked, both silent until 18:55 → cancelled, Le…"]
  Scn_US_CA_04_R9_E4 -->|mentions| Ex_EM04_R9_E4
  Scn_US_CA_04_R9_E5["Jonas answers at 18:54"]
  Ex_EM04_R9_E5["Jonas answers 18:54 → answer counts"]
  Scn_US_CA_04_R9_E5 -->|mentions| Ex_EM04_R9_E5
  Scn_US_CA_04_S1_E1["Lena asks for help with the title '   '"]
  Ex_Impl_US_CA_04_S1_E1["Lena asks for help with the title '   ' → refused, …"]
  Scn_US_CA_04_S1_E1 -->|mentions| Ex_Impl_US_CA_04_S1_E1
  Scn_US_CA_04_S1_E3["Lena asks for help with a title of only non-breakin…"]
  Ex_Impl_US_CA_04_S1_E3["Lena asks for help with a title of only non-breakin…"]
  Scn_US_CA_04_S1_E3 -->|mentions| Ex_Impl_US_CA_04_S1_E3
  Scn_US_CA_04_S1_E2["Jonas answers with the explanation '  '"]
  Ex_Impl_US_CA_04_S1_E2["Jonas answers with the explanation '  ' → refused, …"]
  Scn_US_CA_04_S1_E2 -->|mentions| Ex_Impl_US_CA_04_S1_E2
  Backlog_01 -->|mentions| R_INV_28
  Q_Run_PremiumEndCookProfile -->|mentions| R_INV_28
  Backlog_02 -->|mentions| R_INV_30
  Q_Run_ChefAvailability -->|mentions| R_INV_30
  Q_Run_MealPlanToAnyUUID["May a meal plan be addressed to any UUID as Chef (O…"]
  Q_Run_MealPlanToAnyUUID -->|mentions| R_INV_30
  Gap_INV30Missing["INV-30 (Chef availability, time zone) not built"]
  Gap_INV30Missing -->|mentions| R_INV_30
  Backlog_03 -->|mentions| R_INV_33
  Q_Run_ReviewOptionR6E2 -->|mentions| R_INV_33
  Backlog_04["#4 QS-12 (Cook deregistered, erasure) and QS-13 (au…"]
  Backlog_04 -->|mentions| QS_12
  Backlog_17["#17 Logging/tracing: framework 500s, personal data …"]
  Backlog_17 -->|mentions| QS_12
  Q_Run_SlicesForQS12QS13["Which slices realise QS-12 (erasure on Cook deregis…"]
  Q_Run_SlicesForQS12QS13 -->|mentions| QS_12
  Gap_QS12NoSlice -->|mentions| QS_12
  Backlog_04 -->|mentions| QS_13
  Q_Run_SlicesForQS12QS13 -->|mentions| QS_13
  Gap_QS13NoSlice["QS-13 (audit trail) has no slice — not verified"]
  Gap_QS13NoSlice -->|mentions| QS_13
  Backlog_05["#5 O-9 blank Occasion texts; O-10 guests/servings b…"]
  R_INV_40["INV-40: Texts are not blank"]
  Backlog_05 -->|mentions| R_INV_40
  Backlog_06["#6 Text normalisation: O-1/INV-15 and O-8/INV-40 ac…"]
  Backlog_06 -->|mentions| R_INV_40
  Q_Run_BlankOccasionTexts["May an Occasion's texts be blank (O-9)?"]
  Q_Run_BlankOccasionTexts -->|mentions| R_INV_40
  Q_Run_TextNormalisation["Which characters count as blank (NBSP, zero-width),…"]
  Q_Run_TextNormalisation -->|mentions| R_INV_40
  Backlog_05 -->|mentions| R_INV_27
  Q_Run_BlankOccasionTexts -->|mentions| R_INV_27
  Q_Run_GuestServingBounds["What bounds hold for guests and servings (O-10)?"]
  Q_Run_GuestServingBounds -->|mentions| R_INV_27
  Q_Run_BudgetAsDouble["Is the budget a double on the wire (O-18)?"]
  Q_Run_BudgetAsDouble -->|mentions| R_INV_27
  Q_Run_OccasionBroadcast -->|mentions| R_INV_27
  Backlog_05 -->|mentions| R_INV_32
  Q_Run_GuestServingBounds -->|mentions| R_INV_32
  Backlog_05 -->|mentions| R_INV_36
  Q_Run_MealPlanToOneself["May a Cook address a meal plan to themself?"]
  Q_Run_MealPlanToOneself -->|mentions| R_INV_36
  Backlog_05 -->|mentions| R_INV_34
  Q_Run_SecondMenuBeforeRejection["May a Chef send a second Menu before a rejection (O…"]
  Q_Run_SecondMenuBeforeRejection -->|mentions| R_INV_34
  Backlog_06 -->|mentions| R_INV_15
  Q_Run_TextNormalisation -->|mentions| R_INV_15
  Backlog_06 -->|mentions| R_INV_11
  Backlog_06 -->|mentions| R_INV_12
  Backlog_06 -->|mentions| R_INV_06
  Backlog_07 -->|mentions| R_INV_21
  Q_Run_NotificationMessageTypes -->|mentions| R_INV_21
  Gap_INV21PolicyPart -->|mentions| R_INV_21
  Backlog_08["#8 Unbound send channel holds later messages; relay…"]
  Backlog_08 -->|mentions| QS_04
  Q_Run_UnboundSendChannel["What happens to later messages when a send channel …"]
  Q_Run_UnboundSendChannel -->|mentions| QS_04
  Backlog_14["#14 QS-15 major-version route with 6 months' deprec…"]
  Backlog_14 -->|mentions| QS_15
  Q_Run_MajorVersionRoute["What is the major-version route, and when do the IN…"]
  Q_Run_MajorVersionRoute -->|mentions| QS_15
  Q_Run_QS15DeprecationPolicy["What deprecation policy backs QS-15 (6 months)?"]
  Q_Run_QS15DeprecationPolicy -->|mentions| QS_15
  Backlog_15["#15 Read-side cost: `listHelpRequests` ~5 queries p…"]
  Backlog_15 -->|mentions| QS_03
  Backlog_24["#24 Operations: dead-letter replay tool; outbox pol…"]
  Backlog_24 -->|mentions| QS_03
  Q_Run_OperationsVerifications["Who verifies QS-03 in production, QS-06 and QS-14 a…"]
  Q_Run_OperationsVerifications -->|mentions| QS_03
  Backlog_15 -->|mentions| QS_11
  Backlog_16["#16 Poller limits: claim batch starvation; fake `fi…"]
  Backlog_16 -->|mentions| QS_09
  Backlog_17 -->|mentions| QS_14
  Backlog_22["#22 Unexplained slow/flaky runs (455 s context star…"]
  Backlog_22 -->|mentions| QS_14
  Backlog_24 -->|mentions| QS_14
  Q_Run_UnboundSendChannel -->|mentions| QS_14
  Q_Run_OperationsVerifications -->|mentions| QS_14
  Backlog_22 -->|mentions| QS_16
  Backlog_24 -->|mentions| QS_06
  Q_Run_OperationsVerifications -->|mentions| QS_06
  Q_Run_MealPlanToAnyUUID -->|mentions| R_INV_29
  Q_Run_ErrorContractGaps["How does the error contract cover NoHelpProviderCho…"]
  Q_Run_ErrorContractGaps -->|mentions| Art_API_CookingAssistance_OAS
  Gap_SpecsNotReingested["Final specs (OpenAPI 1.0.27, AsyncAPI 1.0.22) not i…"]
  Gap_SpecsNotReingested -->|mentions| Art_API_CookingAssistance_OAS
  Q_Run_ClosedEnums["Are the specs' enums closed, and how does a consume…"]
  Q_Run_ClosedEnums -->|mentions| Art_API_CookingAssistance_AAS
  Q_Run_AsyncAPIVersionModelina["AsyncAPI 3.1.0 or 3.0.0, given Modelina's support?"]
  Q_Run_AsyncAPIVersionModelina -->|mentions| Art_API_CookingAssistance_AAS
  Gap_SpecsNotReingested -->|mentions| Art_API_CookingAssistance_AAS
  R_INV_38["INV-38: At most 10 pictures"]
  Q_Run_PictureLinksUnresolved -->|mentions| R_INV_38
  Q_Run_GovernanceG1["How are the governance issues settled: ADR0005 vs M…"]
  D_ADR0005["D_ADR0005"]
  Q_Run_GovernanceG1 -->|mentions| D_ADR0005
  Gap_MicroUINotBuilt["Cook Assistance micro-UI not built (backend only)"]
  Q_Run_MicroUI["When and how is the Cook Assistance micro-UI built?"]
  Gap_MicroUINotBuilt -->|mentions| Q_Run_MicroUI
  D_SADR0004["D_SADR0004"]
  As_Impl_HelpEntityInHelpRequest -->|mentions| D_SADR0004
  D_SADR0008["D_SADR0008"]
  As_Impl_HelpEntityInHelpRequest -->|mentions| D_SADR0008
  Cmd_RegisterCook["Register cook"]
  Cmd_RegisterCook -->|triggers| Ev_CookRegistered
  Cmd_PlanDinner -->|triggers| Ev_DinnerPlanned
  Cmd_SearchRecipes -->|triggers| Ev_RecipesSearched
  Cmd_SearchRecipes -->|triggers| Ev_RecipeSelected
  Cmd_SearchIngredients["Search Ingredients"]
  Cmd_SearchIngredients -->|triggers| Ev_IngredientsMissing
  Cmd_PrepareMeal -->|triggers| Ev_MealPlanningStalled
  Cmd_RequestHelp -->|triggers| Ev_HelpRequested
  Cmd_RequestHelpMealPlan -->|triggers| Ev_HelpRequested
  Cmd_RequestHelpCatastrophe -->|triggers| Ev_HelpRequested
  Cmd_RequestHelpIngredients -->|triggers| Ev_HelpRequested
  Cmd_RequestHelpPreparationStep -->|triggers| Ev_HelpRequested
  Cmd_ProvideHelp -->|triggers| Ev_HelpProvided
  Cmd_RequestHelp -->|triggers| Ev_HelpProvided
  Cmd_SubstituteIngredients -->|triggers| Ev_IngredientsSubstituted
  Cmd_PlanMeal["Plan meal"]
  Cmd_PlanMeal -->|triggers| Ev_PlanSetteled
  Cmd_PrepareMeal -->|triggers| Ev_MealPreparationStarted
  Cmd_PrepareMeal -->|triggers| Ev_StepUnclear
  Cmd_PrepareMeal -->|triggers| Ev_CatastropheHappened
  Cmd_TakePictures -->|triggers| Ev_PicturesTaken
  Cmd_PrepareMeal -->|triggers| Ev_StepCompeteted
  Cmd_PrepareMeal -->|triggers| Ev_MealRescued
  Cmd_PrepareMeal -->|triggers| Ev_MealPrepared
  Cmd_ProvideThanks -->|triggers| Ev_ThanksGiven
  Cmd_CancelHelpRequest -->|triggers| Ev_HelpRequestCancelled
  Cmd_AcceptHelp -->|triggers| Ev_HelpAccepted
  Cmd_RejectHelp -->|triggers| Ev_HelpRejected
  Cmd_TimeOutHelpRequest -->|triggers| Ev_HelpRequestTimedOut
```

Dotted edges are **proposed**, not confirmed.


## Findings

### Orphans

Nothing in the graph references these, and they reference nothing. Each absence means something.

- `App` — only in Larder Business Model Canvas (attached image), Larder Business Model Canvas v2 (attached image)
- `Cloud service` — only in Larder Business Model Canvas (attached image), Larder Business Model Canvas v2 (attached image)
- `Daily for sharing` — only in Larder Business Model Canvas (attached image), Larder Business Model Canvas v2 (attached image)
- `Licenses` — only in Larder Business Model Canvas (attached image), Larder Business Model Canvas v2 (attached image)
- `Marketing` — only in Larder Business Model Canvas v2 (attached image)
- `Monthly member fee` — only in Larder Business Model Canvas (attached image), Larder Business Model Canvas v2 (attached image)
- `Software development` — only in Larder Business Model Canvas (attached image), Larder Business Model Canvas v2 (attached image)
- `Software maintainance` — only in Larder Business Model Canvas (attached image), Larder Business Model Canvas v2 (attached image)
- `Weekly for creating` — only in Larder Business Model Canvas (attached image), Larder Business Model Canvas v2 (attached image)

### Ideas nothing picked up

Brainstormed, and no later artifact references them. Dropped on purpose, or dropped by accident?

- `Grill master`
- `Comments`
- `Smart kitchen`
- `Store recipes`
- `Left over optimizations`
- `Voice control`
- `Historical recipes`
- `Dinner-party planner`
- `Aller-genes`
- `Search with cooking time`
- `Making Photos`
- `Remix of recipes`
- `Login with social account`
- `Sharing on Instagram`
- `Food pairing`
- `Necessary stuff`
- `Cooking Videos`
- `Fridge-photo recipe generation`
- `Cooking Calendar`

### Claims on record

Asserted by an artifact, with a date. Where a subject carries two different claims, both stand and the dates are the story.

- `18:50 Lena cancels: "ordered pizza" → closed, providers see the note` — **18:50 Lena cancels: "ordered pizza" → closed, providers see the note** (Example Map US-CA-04 — Meal Preparation Catastrophe (attached image), 2026-10-27); **18:50 Lena cancels: "ordered pizza" → cancelled, providers see the note** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Ads management` — **generic** (Larder capability map (attached image), 2026-10-10)
- `Both asked, nothing accepted → sent again to both` — **Both asked, nothing accepted → sent again to both** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27); **Both asked, Jonas answered, nothing accepted; Lena rejects Jonas's answer → sent again to both** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Catastrophe` — **something that went wrong with one dish; a recipe can be given.** (Example Map US-CA-04 — Meal Preparation Catastrophe (attached image), 2026-10-27)
- `Catastrophe happened` — **CATASTROPHE** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Community Engagement` — **core** (Larder capability map v2 (attached image), 2026-10-10)
- `Content Creation` — **core** (Larder capability map (attached image), 2026-10-10)
- `Cook` — **active, inActive, premium** (Cook model — aggregate and value objects (image 2), 2026-10-10)
- `Cook Assistance` — **https://w3id.org/dkg/graph/larder#Ctx_CookingHelp** (Cook Assistance implementation ledger (docs/cooking-assistance/implementation-log.md), 2026-12-28)
- `Cook Profile` — **Commodity - only for requirements** (Cook Profile — API Product Canvas (sync) v1.0.0 (image 1), 2026-10-10)
- `Cookbook publishing` — **https://w3id.org/dkg/graph/larder#Imp_CookbooksMakeCurious** (Larder impact map v3 (attached image), 2026-10-10)
- `Cookbook publishing` — **supporting** (Larder capability map (attached image), 2026-10-10)
- `Cooking aids` — **generic** (Larder capability map v2 (attached image), 2026-10-10)
- `Course contains Meal` — **1..*** (Visual Glossary v2 — meals, menus and help providers (attached image), 2026-10-10)
- `Deadline` — **12 h, reset whenever the request is sent again.** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27); **15 min Community, 5 min Grandma, reset whenever the request is sent again.** (Example Map US-CA-04 — Meal Preparation Catastrophe (attached image), 2026-10-27); **24 h, reset whenever the request is sent again.** (Example Map US-CA-02 — Help with Ingredients (attached image), 2026-10-27) ← **changed**
- `Dinner planned` — **Plan CREATED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Direct ordering` — **generic** (Larder capability map (attached image), 2026-10-10)
- `Famous chefs partner` — **core** (Larder capability map v2 (attached image), 2026-10-10); **supporting** (Larder capability map (attached image), 2026-10-10) ← **changed**
- `Find easily recipes` — **https://w3id.org/dkg/graph/larder#Act_YoungFamily** (Larder impact map (attached image), 2026-10-10); **https://w3id.org/dkg/graph/larder#Act_Single** (Larder impact map (attached image), 2026-10-10) ← **changed**
- `GET /cooks/{cookId}` — **GET /cooks/{cookId}** (Cook Profile — API Product Canvas (sync) v1.0.0 (image 1), 2026-10-10); **GET /cook/{cookId}** (Cook Profile API — OpenAPI 3.1, version 1.0.0 (cook-profile.openapi.yaml), 2026-10-10) ← **changed**
- `Grandma / Grandpa` — **supporting** (Larder capability map (attached image), 2026-10-10); **core** (Larder capability map v2 (attached image), 2026-10-10) ← **changed**
- `Grandma / Grandpa AI` — **https://w3id.org/dkg/graph/larder#Imp_SupportsUnexperiencedMembers** (Larder impact map v3 (attached image), 2026-10-10)
- `Help` — **https://w3id.org/dkg/ns#AggregateRoot** (Help model — aggregate, entities, value objects and invariants (image 3), 2026-10-10); **https://w3id.org/dkg/ns#Entity** (Cook Assistance detail design brief (docs/cooking-assistance/design/design-brief.md), 2026-12-28) ← **changed**
- `Help Request` — **https://w3id.org/dkg/graph/larder#Con_HelpProvider** (Visual Glossary — help, thanks and pictures (image 4), 2026-10-10); **https://w3id.org/dkg/graph/larder#Con_HelpProvider** (Help Request model — aggregate, value objects and invariants (image 3), 2026-10-10); **Open, Answered** (Help Request model — aggregate, value objects and invariants (image 3), 2026-10-10) ← **changed**
- `Help Request contains Picture` — **0..10** (Visual Glossary v2 — meals, menus and help providers (attached image), 2026-10-10)
- `Help Request contains picture` — **0..*** (Help Request model v2 — aggregate, value objects and invariants (image 4), 2026-10-10)
- `Help provided` — **Help PROVIDED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Help provider` — **the Community or the Grandma Avatar, one or both.** (Example Map US-CA-02 — Help with Ingredients (attached image), 2026-10-27)
- `Help requested` — **Help REQUESTED** (Larder EventStorming board v2 (two photos), 2026-10-10); **https://w3id.org/dkg/graph/larder#Ctx_GrandmaAvatarAI** (Larder context map (attached image), 2026-10-10); **Help REQUESTED** (Cooking Assistance — EventStorming detail board: help with a meal plan (EventStormingDetail.jpg), 2026-10-27) ← **changed**
- `Ingredients substituted` — **Plan SETTLED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Jonas answers 18:54 → answer counts` — **Jonas answers 18:54 → answer counts** (Example Map US-CA-04 — Meal Preparation Catastrophe (attached image), 2026-10-27); **Jonas answers 18:54 → Jonas's answer counts** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Jonas: "no good substitute for saffron" → not accepted, stays open` — **Jonas: "no good substitute for saffron" → not accepted, stays open** (Example Map US-CA-02 — Help with Ingredients (attached image), 2026-10-27); **Jonas: "no good substitute for saffron", and proposes the closest he knows (1 g turmeric) → not accepted, stays open** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Kitchen tool ordering` — **generic** (Larder capability map (attached image), 2026-10-10)
- `Larder - recipe sharing platform with min. 2,500 paying members in two years` — **min. 2,500 paying members in two years** (Larder impact map v3 (attached image), 2026-10-10); **min. 2,500 members in two years** (Larder impact map v2 (attached image), 2026-10-10) ← **changed**
- `Learn cooking` — **https://w3id.org/dkg/graph/larder#Act_Cook** (Larder impact map (attached image), 2026-10-10)
- `Lena asks the Community at 18:40 → Jonas and Mia notified at 18:40` — **Lena asks the Community at 18:40 → Jonas and Mia notified at 18:40** (Example Map US-CA-04 — Meal Preparation Catastrophe (attached image), 2026-10-27); **Lena asks the Community at 18:40 → the request announced at 18:40 names the Community among the asked providers, for its members to be notified** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Lena cancels without a note → closed` — **Lena cancels without a note → closed** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27); **Lena cancels without a note → cancelled** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Lena cancels: "an ice cube saved it" → closed, providers see the note` — **Lena cancels: "an ice cube saved it" → closed, providers see the note** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27); **Lena cancels: "an ice cube saved it" → cancelled, providers see the note** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Lena looks for help providers → Chef Marco not offered` — **Lena looks for help providers → Chef Marco not offered** (Example Map US-CA-02 — Help with Ingredients (attached image), 2026-10-27); **Lena asks chef Marco about her burnt roast chicken → the request is refused (a chef never helps with a catastrophe); nobody receives it** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28); **Lena asks chef Marco for a substitute → the request is refused (a chef never helps with ingredients); nobody receives it** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Lena rejects Fri 21:00, Occasion Sat 19:00 → deadline Sun 21:00, note "22 h to the Occasion"` — **Lena rejects Fri 21:00, Occasion Sat 19:00 → deadline Sun 21:00, note "22 h to the Occasion"** (Example Map US-CA-01 — Help with Menu (attached image), 2026-10-27); **Lena rejects Fri 21:00, Occasion Sat 19:00 → the request is cancelled — no time left before the Occasion; Lena is told** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Lena takes Ana Fri 19:00 → deadline Sun 19:00, note "24 h to the Occasion"` — **Lena takes Ana Fri 19:00 → deadline Sun 19:00, note "24 h to the Occasion"** (Example Map US-CA-01 — Help with Menu (attached image), 2026-10-27); **Lena takes Ana Fri 19:00 → the request is cancelled — no time left; Lena is told** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Lena tries to add step 6 to her open request on step 4 → not added, new request offered` — **Lena tries to add step 6 to her open request on step 4 → not added, new request offered** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27); **Lena tries to add step 6 to her open request on step 4 → nothing is added; the request stays about step 4 only** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Lena tries to attach a photo of the split sauce → not added, sent as text` — **Lena tries to attach a photo of the split sauce → not added, sent as text** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27); **Lena tries to attach a photo of the split sauce → the request with the photo is refused (text only); sent without the photo, it is accepted** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Marco proposed the Hollandaise; Lena looks for help → Marco not offered` — **Marco proposed the Hollandaise; Lena looks for help → Marco not offered** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27); **Marco proposed the Hollandaise; Lena looks for help → a request to chef Marco is refused (a chef only helps with a menu proposal); nobody receives it** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Meal Chooser` — **supporting** (Larder capability map v3 (attached image), 2026-10-10); **core** (Larder capability map (attached image), 2026-10-10) ← **changed**
- `Meal Plan model — aggregate, entity and value objects (image 2)` — **https://w3id.org/dkg/graph/larder#Ctx_MealPlanning** (Statement in session — Annegret Junker, 2026-10-10 18:28, 2026-10-10)
- `Meal planning stalled` — **Plan STALLED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Meal preparation model — aggregate, entity and value objects (image 2)` — **https://w3id.org/dkg/graph/larder#Ctx_MealPreparation** (Statement in session — Annegret Junker, 2026-10-10 18:31, 2026-10-10)
- `Meal preparation started` — **Preparation STARTED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Meal prepared` — **Meal PREPARED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Meal rescued` — **Meal RESCUED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Media model — aggregate and value objects (image 2)` — **https://w3id.org/dkg/graph/larder#Ctx_Media** (Statement in session — Annegret Junker, 2026-10-10 18:30, 2026-10-10)
- `Member management` — **https://w3id.org/dkg/graph/larder#Imp_FollowCooks** (Larder impact map v3 (attached image), 2026-10-10)
- `Member management` — **generic** (Larder capability map (attached image), 2026-10-10)
- `Menu` — **one meal with several courses and a recipe for each, proposed by the Chef.** (Example Map US-CA-01 — Help with Menu (attached image), 2026-10-27)
- `Next month: burnt roast chicken again → note "still tastes smoky" shown` — **Next month: burnt roast chicken again → note "still tastes smoky" shown** (Example Map US-CA-04 — Meal Preparation Catastrophe (attached image), 2026-10-27); **Next month: burnt roast chicken again, with the recipe "Roast chicken" → note "still tastes smoky" shown** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Next week: crème fraîche in mushroom sauce → note carried over, no mascarpone` — **Next week: crème fraîche in mushroom sauce → note carried over, no mascarpone** (Example Map US-CA-02 — Help with Ingredients (attached image), 2026-10-27); **Next week: crème fraîche in mushroom sauce → note carried over; a proposed mascarpone is not refused (S4)** (Cook Assistance invariants and acceptance scenarios (docs/cooking-assistance/design/invariants.md), 2026-12-28) ← **changed**
- `Note` — **what didn't work or why Lena cancelled; kept for future requests on the same step.** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27); **a rejected substitute and why, or a reason for cancelling; rejections are remembered for future requests.** (Example Map US-CA-02 — Help with Ingredients (attached image), 2026-10-27); **what didn't work or why Lena cancelled; kept for future requests.** (Example Map US-CA-04 — Meal Preparation Catastrophe (attached image), 2026-10-27) ← **changed**
- `Notification` — **NEW, READ** (Notification model — aggregate and value objects (image 3), 2026-10-10)
- `Nutrition requirement management` — **supporting** (Larder capability map v2 (attached image), 2026-10-10); **core** (Larder capability map (attached image), 2026-10-10) ← **changed**
- `Occasion` — **why and when the Cook is cooking: date, guests, dietary needs, budget, tastes.** (Example Map US-CA-01 — Help with Menu (attached image), 2026-10-27)
- `Paywall for premium content` — **generic** (Larder capability map (attached image), 2026-10-10)
- `Planner` — **supporting** (Larder capability map (attached image), 2026-10-10)
- `Preparation step` — **a numbered step of a recipe.** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27)
- `Proposals based on larder, etc.` — **core** (Larder capability map (attached image), 2026-10-10)
- `Provide cooking support` — **https://w3id.org/dkg/graph/larder#Act_Single** (Larder impact map (attached image), 2026-10-10); **https://w3id.org/dkg/graph/larder#Act_YoungFamily** (Larder impact map (attached image), 2026-10-10); **https://w3id.org/dkg/graph/larder#Act_Cook** (Larder impact map (attached image), 2026-10-10) ← **changed**
- `Publish their own cookbook` — **https://w3id.org/dkg/graph/larder#Act_Cook** (Larder impact map (attached image), 2026-10-10)
- `Rating` — **core** (Larder capability map (attached image), 2026-10-10); **supporting** (Larder capability map v2 (attached image), 2026-10-10) ← **changed**
- `Request` — **can contain photos.** (Example Map US-CA-04 — Meal Preparation Catastrophe (attached image), 2026-10-27); **text only; answers may include pictures.** (Example Map US-CA-03 — Help for Meal Preparation (attached image), 2026-10-27) ← **changed**
- `Shop easily ingredients and tools with discount` — **https://w3id.org/dkg/graph/larder#Act_KitchenWareRetailer** (Larder impact map (attached image), 2026-10-10)
- `Step competeted` — **Step COMPLETED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Step unclear` — **Step UNCLEAR** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Thanks contains Picture` — **0..10** (Visual Glossary v2 — meals, menus and help providers (attached image), 2026-10-10)
- `Thanks contains pictures` — **1** (Thanks model — aggregate, entity, value objects and invariants (image 2), 2026-10-10)
- `Thanks given` — **Thanks GIVEN** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `Timer` — **generic** (Larder capability map (attached image), 2026-10-10)
- `Timer` — **https://w3id.org/dkg/graph/larder#Imp_SupportsUnexperiencedMembers** (Larder impact map v3 (attached image), 2026-10-10)
- `Use effective limited budget` — **https://w3id.org/dkg/graph/larder#Act_YoungFamily** (Larder impact map (attached image), 2026-10-10); **https://w3id.org/dkg/graph/larder#Act_Single** (Larder impact map (attached image), 2026-10-10) ← **changed**
- `User` — **https://w3id.org/dkg/graph/larder#Act_Cook_DS** (Larder EventStorming board (attached image), 2026-10-10)
- `consumes HelpProvided` — **queue cooking-assistance.help-provided bound to exchange cooking-assistance** (Cooking Assistance — AsyncAPI 3.1, version 1.0.0 (cooking-assistance.asyncapi.yaml), 2026-10-10)
- `consumes HelpProvided` — **HelpProvided requires helpRequestStatus (ANSWERED)** (Notifications — AsyncAPI 3.1, version 1.0.0 (notifications.asyncapi.yaml), 2026-10-10)
- `consumes HelpRequested` — **exchange cook-assistance · routing key help.requested · HelpRequested** (Grandma Avatar — AsyncAPI 3.1, version 1.0.0 (grandma.asyncapi.yaml), 2026-10-10)
- `course contains dish` — **1..*** (Meal Plan model v2 — aggregate, entity and value objects (image 5), 2026-10-10)
- `course contains meal` — **1** (Meal Plan model — aggregate, entity and value objects (image 2), 2026-10-10)
- `plan setteled` — **Plan SETTLED** (Larder EventStorming board v2 (two photos), 2026-10-10)
- `publishes HelpProvided` — **exchange cook-assistance · routing key help.provided** (Grandma Avatar — AsyncAPI 3.1, version 1.0.0 (grandma.asyncapi.yaml), 2026-10-10); **HelpProvided without helpRequestStatus** (Grandma Avatar — AsyncAPI 3.1, version 1.0.0 (grandma.asyncapi.yaml), 2026-10-10) ← **changed**
- `publishes HelpRequestCreated` — **exchange cooking-assistance · routing key cooking-assistance.help-request.created · HelpRequestCreated** (Cooking Assistance — AsyncAPI 3.1, version 1.0.0 (cooking-assistance.asyncapi.yaml), 2026-10-10)
- `see premium content` — **https://w3id.org/dkg/graph/larder#Act_Convertable** (Larder impact map v3 (attached image), 2026-10-10)

### Merges awaiting a decision

- `Larder - recipe sharing platform with min. 2,500 paying members in two years` ~ `Larder` — No metric stated on the map.
- `Shop easily ingredients and tools with discount` ~ `Shopping` — proposedSameAs Cluster_Shopping: exact word; brainstorm cluster vs impact (cross-class)
- `Use of community shared recipes` ~ `Community` — proposedSameAs Cluster_Community: exact word; brainstorm cluster vs impact (cross-class)
- `Community` ~ `Community` — blue sticky; written 'Com-munity' across two lines
- `Provide cooking support` ~ `Cooking Support` — proposedSameAs Cluster_CookingSupport: case-only difference; cluster vs impact (cross-class)
- `Cooking Support` ~ `Cooking Support` — proposedSameAs Cluster_CookingSupport: exact words; key activity vs brainstorm cluster
- `Find easily recipes` ~ `Recipe Search` — proposedSameAs Cluster_RecipeSearch: same intent, different words; cluster vs impact
- `Recipe Search` ~ `Recipe Search` — proposedSameAs Cluster_RecipeSearch: exact words; key activity vs brainstorm cluster
- `Use effective limited budget` ~ `Budget` — proposedSameAs Idea_Budget: exact word; idea/concept vs impact (cross-class)
- `Learn cooking` ~ `Cooking skill learning` — proposedSameAs Idea_CookingSkillLearning: exact words; idea vs impact (cross-class)
- `Publish their own cookbook` ~ `Cookbook publishing` — proposedSameAs Idea_CookbookPublishing: exact words; idea vs impact (cross-class)
- `Cookbook publishing` ~ `Cookbook publishing` — proposedSameAs Idea_CookbookPublishing: exact words; idea to deliverable — never auto-merged for brainstorm ideas
- `Direct ordering` ~ `Order ingredients directly` — proposedSameAs Idea_OrderIngredientsDirectly: idea to deliverable; 'ingredients' dropped — scope may have widened
- `Kitchen tool ordering` ~ `Kitchen tools` — proposedSameAs Idea_KitchenTools: idea to deliverable; noun became an ordering feature
- `Cooking club` ~ `Cooking Club` — proposedSameAs Idea_CookingClub: case-only difference; idea to deliverable — never auto-merged for brainstorm ideas
- `Content` ~ `Content Creation` — proposedSameAs Cluster_ContentCreation: containment; 'Content' vs 'Content Creation' cluster
- `Content Creation` ~ `Content Creation` — proposedSameAs Cluster_ContentCreation: exact words; key activity vs brainstorm cluster
- `Rating` ~ `Rating` — proposedSameAs Idea_Rating: exact word; brainstorm had it under Content Rating, map under Community
- `Meal Chooser` ~ `Meal Chooser` — proposedSameAs Idea_MealChooser: exact words; idea to deliverable
- `Timer` ~ `Timer` — proposedSameAs Idea_Timer: exact word; brainstorm had it under Helper, map under Cooking support
- `Grandma / Grandpa AI` ~ `Ask grandma` — proposedSameAs Idea_AskGrandma: one deliverable may absorb two stickies and add 'AI'
- `Grandma / Grandpa AI` ~ `Grandpa shows how to do it` — proposedSameAs Idea_AskGrandma: one deliverable may absorb two stickies and add 'AI'
- `Planner` ~ `Planner` — proposedSameAs Cluster_Planner: exact word; brainstorm cluster became a single deliverable
- `Planner` ~ `Planner` — blue sticky
- `Famous chefs partner` ~ `Famous chefs as partner` — proposedSameAs Idea_FamousChefsAsPartner: near-match ('as' dropped); idea to deliverable
- `Chefs as senior partner` ~ `Famous chefs as partner` — proposedSameAs Idea_FamousChefsAsPartner: containment; brainstorm actor 'Famous chefs as partner' vs map actor 'Chefs'
- `Were the blue brainstorm stickies left off the impact map on purpose?` ~ `What does a blue sticky mean, versus yellow?` — None of the 8 blue ideas has a counterpart among the 12 deliverables.
- `supports unexperienced members` ~ `Provide cooking support` — green sticky; impacted actors not traceable through the crossing lines
- `Cooking support` ~ `Provide cooking support` — proposedSameAs Imp_CookingSupport: cross-class; that impact is absent from impact map v3
- `Cooking aids` ~ `Provide cooking support` — generic
- `follows dietry plans` ~ `Dietary requirements` — green sticky; impacted actors not traceable through the crossing lines
- `Nutrition requirement management` ~ `Dietary requirements` — green sticky; v3 number box: 1 (meaning not stated on the map)
- `Recipes for specialized nutrition requirements` ~ `Dietary requirements` — proposedSameAs Del_NutritionRequirementManagement: proposition vs deliverable; specialized nutrition
- `Diet` ~ `Dietary requirements` — proposedSameAs Idea_DietaryRequirements: brainstorm 'Dietary requirements'; impact map v3 'follows dietry plans'
- `Follow cooks` ~ `Followers` — green sticky; impacted actors not traceable through the crossing lines
- `Which actors does each v3 impact serve?` ~ `Which actors hang off which impacts?` — ~40 crossing lines. Only Propects → convert to paid plan and Convertable → paid member renews / see premium content were traced. Six new impacts have no actor in the graph. The v1 actor edges were not re-confirmed on v3.
- `Singles` ~ `Single` — proposedSameAs Act_Single: segment plural vs impact-map actor singular
- `Young families` ~ `Young family` — proposedSameAs Act_YoungFamily: segment plural vs impact-map actor singular
- `Grocery stores` ~ `Grocery store` — proposedSameAs Act_GroceryStore: plural partner vs impact-map actor
- `Cooks` ~ `Cook as author` — proposedSameAs Act_Cook: plural partner vs impact-map actor, now 'Cook as author'
- `Cook` ~ `Cook as author` — proposedSameAs Act_Cook: story Cook vs impact-map actor now 'Cook as author' (alt 'Cook'); the story's cook needs help and authors nothing — one word, possibly two senses
- `Cooks` ~ `Cooks` — Same word as the Key Partner 'Cooks' on this canvas; kept as two nodes (resource vs partner).
- `Cooks` ~ `Cooks` — proposedSameAs Act_Cooks: exact word 'Cooks' but canvas v1 Key Partner (dropped on v2) vs peers to compare with — one word, two senses
- `Easy to find recipes` ~ `Find easily recipes` — proposedSameAs Imp_EasyToFindRecipes: claim of worth vs behaviour change (cross-class); v1 wrote 'Easy-to find recipes'
- `Cooking support` ~ `Cooking Support` — proposedSameAs Imp_CookingSupport: cross-class; that impact is absent from impact map v3
- `Cooking Help` ~ `Cooking Support` — bubble drawn twice on the board
- `Recipes for specialized nutrition requirements` ~ `Nutrition requirement management` — proposedSameAs Del_NutritionRequirementManagement: proposition vs deliverable; specialized nutrition
- `Nutrition requirement management` ~ `Nutrition requirement management` — core
- `Content Rating` ~ `Content Rating` — proposedSameAs Cluster_ContentRating: exact words; key activity vs brainstorm cluster
- `AI search support` ~ `AI proposals` — proposedSameAs Del_AIProposals: near: AI for search vs AI for proposals
- `AI proposals` ~ `AI proposals` — blue sticky; written 'AI pro-posals' across two lines
- `Proposals based on larder, etc.` ~ `AI proposals` — core
- `Planner` ~ `Planner` — blue sticky
- `Planner` ~ `Planner` — supporting
- `Community` ~ `Use of community shared recipes` — blue sticky; written 'Com-munity' across two lines
- `Community Engagement` ~ `Use of community shared recipes` — core
- `Famous chefs partner` ~ `Famous chefs partner` — supporting
- `Member management` ~ `Member management` — generic
- `Ads management` ~ `Ads management` — generic
- `Meal Chooser` ~ `Meal Chooser` — core
- `Direct ordering` ~ `Direct ordering` — generic
- `Kitchen tool ordering` ~ `Kitchen tool ordering` — generic
- `Timer` ~ `Timer` — generic
- `Grandma / Grandpa` ~ `Grandma / Grandpa AI` — supporting
- `Grandma Avatar` ~ `Grandma / Grandpa AI` — proposedSameAs Cap_GrandmaGrandpaAI: story actor vs core capability 'Grandma / Grandpa' (was '... AI') (cross-class)
- `Cookbook publishing` ~ `Cookbook publishing` — supporting
- `Paywall for premium content` ~ `Paywall for premium content` — generic
- `Rating` ~ `Rating` — core
- `Rating` ~ `Content Rating` — level 1
- `Cooking aids` ~ `Timer` — generic
- `Cooking aids` ~ `Cooking support` — generic
- `Community Engagement` ~ `Community` — core
- `Community` ~ `Community` — proposedSameAs CR_Community: story actor vs canvas v2 customer relationship (cross-class)
- `Proposals based on larder, etc.` ~ `Search with things I already have` — core
- `Proposals based on larder, etc.` ~ `Larder tracker` — core
- `Chef` ~ `Chefs as senior partner` — proposedSameAs Act_Chefs: singular vs 'Chefs as senior partner' (alt 'Chefs'); story chef helps one cook
- `Meal Planning` ~ `Planner` — proposedSameAs Cap_Planner: work object vs capability 'Planner' (cross-class)
- `Grandma Avatar` ~ `Grandma / Grandpa` — proposedSameAs Cap_GrandmaGrandpaAI: story actor vs core capability 'Grandma / Grandpa' (was '... AI') (cross-class)
- `Grandma Avatar AI` ~ `Grandma / Grandpa` — proposedSameAs Act_GrandmaAvatar: actor/external system on stories, board and glossary becomes a context behind an ACL (cross-class)
- `AI to provide help` ~ `Grandma / Grandpa` — proposedSameAs Cap_GrandmaGrandpaAI: canvas core function vs core capability 'Grandma / Grandpa' (was '… AI'); the capability map dropped 'AI', the canvas keeps it
- `Cook` ~ `Cook` — proposedSameAs Act_Cook_DS: glossary term vs story actor (cross-class)
- `Cook` ~ `Cook` — a value of recipient type ('is' arrow)
- `Community` ~ `Community` — proposedSameAs Act_Community: glossary term vs story actor (cross-class)
- `Community Administrator` ~ `Community` — proposedSameAs Act_Community: containment; administrator of the community vs the community
- `Community Cook` ~ `Community` — proposedSameAs Act_Community: board 'Community Cook' vs story 'Community'
- `Help provider` ~ `Community` — read model (green)
- `Grandma Avatar` ~ `Grandma Avatar` — proposedSameAs Act_GrandmaAvatar: glossary term vs story actor (cross-class)
- `Grandma Avatar AI` ~ `Grandma Avatar` — proposedSameAs Act_GrandmaAvatar: actor/external system on stories, board and glossary becomes a context behind an ACL (cross-class)
- `Picture` ~ `Pictures` — proposedSameAs Con_Pictures: singular term vs plural story work object
- `Pictures` ~ `Pictures` — read model (green)
- `image` ~ `Pictures` — proposedSameAs Con_Pictures: stories/board 'Pictures' — two words, one concept? (image vs picture)
- `pictures` ~ `Pictures` — example https://larder.org/media/images/b009a5d1-0205-4b0c-af82-822229cf243a (the Recipe model's image example)
- `Ingredient Substitute` ~ `Ingredients Substitutes` — proposedSameAs Con_IngredientsSubstitutes: singular term vs story B 'Ingredients Substitutes'
- `Substitute` ~ `Ingredients Substitutes` — yellow box on glossary v2
- `substitutes` ~ `Ingredients Substitutes` — proposedSameAs Con_IngredientsSubstitutes: story B work object 'Ingredients Substitutes'
- `Help for Meal Preparation Step` ~ `Meal Preparation Step` — proposedSameAs Con_MealPreparationStep: containment; story C work object
- `Step` ~ `Meal Preparation Step` — yellow box on glossary v2
- `howto Step` ~ `Meal Preparation Step` — entity inside Recipe — distinct node from the Help Request model's 'howTo Step', which is a reference (VO)
- `Help with Ingredients` ~ `Ingredients` — proposedSameAs Con_Ingredients: containment; story B work object
- `Ingredients` ~ `Ingredients` — read model (green)
- `Ingredient` ~ `Ingredients` — yellow box on glossary v2
- `ingredients` ~ `Ingredients` — references (example: a UUID)
- `Ingredients` ~ `Ingredients` — parameter of GET /recipes; also responses of GET …/ingredients and GET …/ingredients/{ingredientId} (plural on a single-item GET)
- `Thanks` ~ `thanks` — proposedSameAs Cmd_Thanks: noun term vs story verb (cross-class)
- `Provide thanks` ~ `thanks` — proposedSameAs Cmd_Thanks: board command vs story verb
- `Recipe` ~ `Recipes` — proposedSameAs Con_Recipes: singular term vs canvas Key Resource 'Recipes'
- `Recipes` ~ `Recipes` — read model (green)
- `Other cooks` ~ `Cooks` — proposedSameAs Act_Cooks_DS: same story: 'other Cooks' (sentence 1) vs 'Other cooks' (sentence 4)
- `Rating` ~ `Rating` — proposedSameAs Cap_Rating_L2: work object vs capability 'Rating' (cross-class)
- `Competition` ~ `Sponsor contest` — proposedSameAs Idea_SponsorContest: work object vs brainstorm idea (cross-class)
- `Meal Preparation Skill` ~ `Cooking skill level` — proposedSameAs Idea_CookingSkillLevel: work object vs brainstorm idea (cross-class)
- `Menu` ~ `Menu` — read model (green)
- `Help request` ~ `Help Request` — read model (green)
- `help Request` ~ `Help Request` — a value of Media link 'type' ('is' arrow) — names the business object a media item is attached to
- `Help request Meal plan` ~ `Help Request` — drawn twice: produced by 'Request help meal plan' and by 'Cancel help request'
- `Request` ~ `Help Request` — proposedSameAs Con_HelpRequest: the maps say 'request' throughout
- `Help response` ~ `Help response` — read model (green)
- `User` ~ `User` — read model (green)
- `Cook Assistance` ~ `Cooking Help` — bubble drawn twice on the board
- `Help response` ~ `Help` — business object (pale yellow)
- `help` ~ `Help` — a value of Media link 'type' ('is' arrow) — names the business object a media item is attached to
- `Help provided` ~ `Help` — payload sticky named like the event; Grandma Avatar and Cooking Assistance canvases send Help provided with payload 'Help'/'help'
- `Help Meal plan` ~ `Help` — What 'Provide Help' produces — the answer. Split from glossary v2's 'Help Meal plan', which is a kind of Help Request (one word, two concepts).
- `Guests` ~ `Parents in Law` — read model (green)
- `Catastrophe` ~ `Meal Preparation Catastrophe` — read model (green)
- `Catastrophe happened` ~ `Meal Preparation Catastrophe` — proposedSameAs Con_MealPreparationCatastrophe: event vs glossary term (cross-class)
- `description` ~ `Meal Preparation Catastrophe` — example 'Scones are burned and mother in law is coming in 30 minutes'
- `Help request Catastrophe` ~ `Meal Preparation Catastrophe` — proposedSameAs Con_MealPreparationCatastrophe: glossary's catastrophe kind of Help Request
- `Meal Preparation Catastrophe` ~ `Meal Preparation Catastrophe` — Story card: As a Cook, I want to ask a help provider for help with my kitchen catastrophe, e.g. a burnt meal, so that I get help to rescue my meals and dinners. (inContext from the US-CA prefix.)
- `Meal plan` ~ `Meal Planning` — business object (pale yellow)
- `Meal Planning` ~ `Meal Planning` — bubble drawn twice on the board
- `Prepare meal` ~ `prepares` — proposedSameAs Cmd_Prepares: board command vs story verb
- `Take pictures` ~ `takes` — proposedSameAs Cmd_Takes: board command vs story verb
- `Provide help` ~ `provides` — proposedSameAs Cmd_Provides: board command vs story verb
- `Plan dinner` ~ `plans` — proposedSameAs Cmd_Plans: board command vs story verb
- `Thanks` ~ `Sharing` — proposedSameAs Cap_Sharing: exact word; context bubble vs level-1 capability (cross-class)
- `Provide thanks visible to other community cooks` ~ `Sharing` — proposedSameAs Cmd_ProvideThanks: board command 'Provide thanks' in the Sharing bubble — cross-class
- `Cook Profile` ~ `Onboarding` — proposedSameAs Cap_Onboarding: registration sits in both (cross-class, weak)
- `Meal rescued` ~ `rescues` — robot icon on the sticky — meaning unconfirmed
- `Media` ~ `Media` — bubble drawn twice on the board
- `Chef` ~ `Chef` — green ⊞ box on glossary v2
- `Help Meal plan` ~ `Meal plan` — green ⊞ box on glossary v2
- `Menu proposal` ~ `Proposals based on larder, etc.` — green ⊞ box on glossary v2
- `Course` ~ `Meal` — blue ⊞ box on glossary v2
- `meal` ~ `Meal` — plan-level 'meal' with values breakfast / lunch / dinner / supper — a kind of meal; NOT the 'meal' inside course (split: one word, two concepts on one model)
- `meal` ~ `Meal` — 'meal' inside course, refers 1 recipe — NOT the plan-level 'meal' (breakfast…supper)
- `Meal` ~ `Meal` — parameter of GET /recipes; request of PUT …/meals; response of GET …/meals
- `Meal plan setteled` ~ `plan setteled` — proposedSameAs Ev_PlanSetteled: board 'plan setteled' (event 10) vs map 'Meal plan setteled' — same position in Meal Planning
- `Recipe Catalog` ~ `Recipes` — proposedSameAs Con_RecipeCatalog: board read model (nothing produced it) becomes a context on the map (cross-class)
- `consent Text` ~ `consent-text` — proposedSameAs Con_ConsentText_APC: 'consent Text' (model) vs 'consent-text' (canvas response) — punctuation differs
- `Help request created` ~ `Help requested` — proposedSameAs Ev_HelpRequested: canvas 'Help request created' vs board/map 'Help requested' (state 'Help REQUESTED') — rename at the API, or a different event?
- `Aggregate ID` ~ `help Request Id` — parameter name on DELETE /help-requests/{helpRequestId}; its GET and PATCH siblings say 'help Request Id'
- `help request` ~ `help Request Id` — example 23a8eeed-35f6-460b-892e-7bb458a8fded
- `Ingredient Substitute` ~ `Ingredient Substitute` — a value of 'type' on the Help Request model ('is' arrow)
- `Help Substitutions` ~ `Ingredient Substitute` — the answer Provide Help produces on the Ingredient board
- `Preparation Step Explanation` ~ `Preparation Step Explanation` — a value of 'type' on the Help Request model ('is' arrow)
- `Help Preparation step` ~ `Preparation Step Explanation` — the answer Provide Help produces on the Preparation-step board
- `Steps to Mitigate Catastrophe` ~ `Steps to Mitigate Catastrophe` — a value of 'type' on the Help Request model ('is' arrow)
- `catastrophe mitigation` ~ `Steps to Mitigate Catastrophe` — proposedSameAs Con_StepsToMitigateCatastrophe: glossary term 'Steps to Mitigate Catastrophe' — the value names the variant 'catastrophe mitigation'
- `Help Catastrophe` ~ `Steps to Mitigate Catastrophe` — the answer Provide Help produces on the Catastrophe board
- `Menu proposal` ~ `Menu proposal` — a value of 'type' on the Help Request model ('is' arrow)
- `Help Meal plan` ~ `Menu proposal` — What 'Provide Help' produces — the answer. Split from glossary v2's 'Help Meal plan', which is a kind of Help Request (one word, two concepts).
- `Chef` ~ `Chef` — a value of 'preferred Provider' on the Help Request model ('is' arrow)
- `Chef` ~ `Chef` — a value of recipient type ('is' arrow)
- `Grandma Avatar` ~ `Grandma Avatar` — a value of 'preferred Provider' on the Help Request model ('is' arrow)
- `Grandma Avatar` ~ `Grandma Avatar` — a value of recipient type ('is' arrow)
- `Community` ~ `Community` — a value of 'preferred Provider' on the Help Request model ('is' arrow)
- `community` ~ `Community` — a value of audience Type (arrow without 'is')
- `recipe` ~ `Recipe` — a reference (example: a UUID)
- `recipe` ~ `Recipe` — a value of Media link 'type' ('is' arrow) — names the business object a media item is attached to
- `howTo Step` ~ `Step` — a reference (example: a UUID)
- `step` ~ `Step` — example 2 — a position in the serving order
- `howto Step` ~ `Step` — entity inside Recipe — distinct node from the Help Request model's 'howTo Step', which is a reference (VO)
- `Recipe Preparation step` ~ `Step` — proposedSameAs Con_Step: Recipe Catalog read model vs glossary term 'Step'
- `Preparation step` ~ `Step` — proposedSameAs Con_Step: glossary v2 'Step'
- `Requester` ~ `subject` — Auto-merged: model 'requester' = sync canvas 'Requester' (exact after case-folding). Example UUID f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074.
- `cook Id` ~ `subject` — Auto-merged: model 'cook Id' = canvas 'cook Id' (exact). Example UUID f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074.
- `status` ~ `Status` — Cook status — kept apart from the Help Request model's 'status' (Open/Answered): same word, different aggregate
- `Status` ~ `Status` — Notification status — kept apart from Help Request 'status' and Cook 'status'
- `cook Id` ~ `Requester` — Auto-merged: model 'cook Id' = canvas 'cook Id' (exact). Example UUID f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074.
- `help requester` ~ `Requester` — example f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074
- `premium` ~ `convert to paid plan` — a value of Cook 'status' ('is' arrow)
- `memberSince` ~ `Member management` — example 2026-09-21
- `Diet` ~ `follows dietry plans` — proposedSameAs Idea_DietaryRequirements: brainstorm 'Dietary requirements'; impact map v3 'follows dietry plans'
- `dinner` ~ `Dinner` — a value of plan-level 'meal' ('is' arrow)
- `owner` ~ `cook Id` — example 90f63dd9-ab62-4e7f-a69a-4ec89fa033ec
- `Receiver` ~ `cook Id` — Auto-merged with canvas 'Receiver' (exact). Example f64e07f0-… (the cook Id example).
- `owner` ~ `cook Id` — example f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074 (the cook Id example)
- `giver` ~ `cook Id` — Auto-merged with canvas parameter 'giver' (exact). Example e1e82a2e-… — the same UUID as the thanks Id example.
- `Cook` ~ `cook Id` — the 'Cook' box contained 0..* by recipient — a second 'Cook' on the same model next to the type value 'Cook' (one word, two concepts on one model); read as cooks mentioned in the thanks
- `Shows meal preparation step by step` ~ `Step-by-step cooking mode` — proposedSameAs Idea_StepByStepCookingMode: brainstorm 'Step-by-step cooking mode' (Cooking Support), never picked up until now
- `preparation` ~ `Preparation` — proposedSameAs Con_Preparation: story D 'Recipe for Preparation' (competition) — same word, likely another sense
- `howToStep` ~ `howTo Step` — proposedSameAs Con_HowToStep: Help Request model 'howTo Step' — spacing differs
- `howToStep Id` ~ `howTo Step` — example 65610dee-fb83-4341-a730-26a4a99a621a
- `howto Step` ~ `howTo Step` — entity inside Recipe — distinct node from the Help Request model's 'howTo Step', which is a reference (VO)
- `howTo Step` ~ `howTo Step` — example 65610dee-fb83-4341-a730-26a4a99a621a
- `Recipe Preparation step` ~ `howTo Step` — proposedSameAs Con_Step: Recipe Catalog read model vs glossary term 'Step'
- `Preparation step` ~ `howTo Step` — proposedSameAs Con_Step: glossary v2 'Step'
- `Meal preparation` ~ `preparation` — proposedSameAs Con_Preparation_MPC: canvas resource 'preparation' (GET /preparations/{id}) — containment
- `Meal preparation` ~ `Meal Preparation` — proposedSameAs Con_Preparation_MPC: canvas resource 'preparation' (GET /preparations/{id}) — containment
- `howToStep Id` ~ `stepId` — example 65610dee-fb83-4341-a730-26a4a99a621a
- `current step` ~ `howToStep` — proposedSameAs Con_HowToStep_MPC: canvas responses return 'howToStep' for current/next/previous
- `image` ~ `Picture` — proposedSameAs Con_Pictures: stories/board 'Pictures' — two words, one concept? (image vs picture)
- `further Image` ~ `Picture` — example https://larder.org/media/images/b009a5d1-…
- `pictures` ~ `Picture` — example https://larder.org/media/images/b009a5d1-0205-4b0c-af82-822229cf243a (the Recipe model's image example)
- `thanks` ~ `Thanks` — a value of Media link 'type' ('is' arrow) — names the business object a media item is attached to
- `type` ~ `business object type` — type of a Media link (values recipe, thanks, help Request, help) — not the Help Request model's 'type'
- `type` ~ `type` — type of a Media link (values recipe, thanks, help Request, help) — not the Help Request model's 'type'
- `type` ~ `type` — proposedSameAs Con_Type: same word 'type' (Help Request type) — different value set; listed so the room confirms they stay apart
- `answerType` ~ `type` — drawn five times: once on answer with four values, once per variant fixed by a single 'is'
- `media` ~ `image` — value object 'media' inside the Media aggregate — the content itself; kept apart from the aggregate of the same name
- `Providing of notifications to Cooks` ~ `Providing of notifications to Cooks, based on events notifications are created` — proposedSameAs VP_ProvidingNotificationsBasedOnEvents: same value proposition, the async canvas adds 'based on events notifications are created'
- `title` ~ `title` — example 'Help for burning catastrophe provided'
- `text` ~ `text` — example 'Stay calm look at the help'
- `recipe Id` ~ `recipe` — example 7cf09822-77a1-46bb-812f-b7852bca0913
- `recipe` ~ `recipe` — example 7cf09822-77a1-46bb-812f-b7852bca0913 (the recipe Id example); drawn three times
- `owner` ~ `owner` — example f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074 (the cook Id example)
- `name` ~ `Name` — example 'Scones for Sunday'
- `Name` ~ `Name` — example 'Flour'
- `Chef name` ~ `Name` — a Chef is referenced by name, a Cook by reference
- `family Name` ~ `Name` — example Doe; marked '!'
- `ingredientId` ~ `ingredients` — example 8956b2e5-8d0c-470e-ae9c-6071bd7c5b0d
- `description` ~ `description` — example 'Carefully mix the water with the flour'
- `description` ~ `description` — example Use a cold pan
- `meal` ~ `meal` — recipe-level 'meal' with values breakfast / lunch / dinner / supper — the same value set as the Meal Plan model's plan-level 'meal'
- `meal` ~ `meal` — values breakfast / lunch / dinner / supper
- `servings` ~ `servings` — example 4
- `servings` ~ `servings` — example 6
- `howToStep` ~ `howto Step` — proposedSameAs Con_HowToStep: Help Request model 'howTo Step' — spacing differs
- `Meal` ~ `meal` — parameter of GET /recipes; request of PUT …/meals; response of GET …/meals
- `Search recipes by meal, ingredients, and diets` ~ `Easy to find recipes` — proposedSameAs VP_EasyToFindRecipes: BMC value proposition 'Easy to find recipes'
- `Search recipes by meal, ingredients, and diets` ~ `Recipes for specialized nutrition requirements` — proposedSameAs VP_EasyToFindRecipes: BMC value proposition 'Easy to find recipes'
- `Search recipe` ~ `Recipe Search` — proposedSameAs Cap_RecipeSearch: BMC Key Activity 'Recipe Search' — word order differs, cross-class
- `Only owner can change` ~ `Only owner can change` — purple sticky on PATCH /recipes/{recipeId}, PATCH …/ingredients/{ingredientId}, PATCH …/how-to-steps/{howToStepId}, PUT …/meals
- `Only owner can delete` ~ `Only owner can delete` — purple sticky on DELETE /recipes/{recipeId}, …/ingredients/{ingredientId}, …/how-to-steps/{howToStepId}
- `only giver allowed` ~ `Only owner can delete` — purple sticky on DELETE /thanks/{thanksId} only — PATCH carries no such rule
- `Search recipe` ~ `Search recipes` — proposedSameAs Cap_RecipeSearch: BMC Key Activity 'Recipe Search' — word order differs, cross-class
- `Provide thanks visible to other community cooks` ~ `Provide thanks` — proposedSameAs Cmd_ProvideThanks: board command 'Provide thanks' in the Sharing bubble — cross-class
- `consents` ~ `Consent` — response of GET /thanks — kept as written; presumably a slip for 'thanks' (see Q_SharingGetReturnsConsents)
- `only giver allowed` ~ `Only owner can delete` — purple sticky on DELETE /thanks/{thanksId} only — PATCH carries no such rule
- `giver` ~ `owner` — Auto-merged with canvas parameter 'giver' (exact). Example e1e82a2e-… — the same UUID as the thanks Id example.
- `Grandma Avatar` ~ `Grandma Avatar` — a value of recipient type ('is' arrow)
- `Grandma Avatar` ~ `Grandma Avatar` — a value of help provider type
- `Chef` ~ `Chef` — a value of recipient type ('is' arrow)
- `Chef` ~ `Chef` — a value of help provider type
- `Only the cook who owns the profile may deregister it` ~ `Only when cook deregisters` — contract reading of the purple sticky 'Only when cook deregisters'
- `Only the recipe owner may add ingredients and how-to steps` ~ `Only owner can change` — contract extends the canvas's 'Only owner can change/delete' to the nested POSTs, which carry no purple sticky
- `premium` ~ `premium` — a value of subscription Tier ('is' arrow); marked '!'
- `Community` ~ `Community` — a value of help provider type
- `help provider type` ~ `preferred Provider` — proposedSameAs Con_PreferredProvider: identical value set Chef / Grandma Avatar / Community — the type that answers vs the types the requester prefers
- `help provider` ~ `Help provider` — example 39a7aed5-2e50-48c8-8aa6-f3afa9f03f74
- `recipe` ~ `recipe Id` — example 7cf09822-77a1-46bb-812f-b7852bca0913 (the recipe Id example); drawn three times
- `ingredient` ~ `ingredientId` — example 8956b2e5-8d0c-470e-ae9c-6071bd7c5b0d (the Recipe model ingredientId example)
- `substitute ingredient` ~ `Substitute ingredients` — proposedSameAs Cmd_SubstituteIngredients: board command 'Substitute ingredients' — cross-class
- `Name` ~ `Name` — proposedSameAs Con_IngredientName: same word 'Name' on the Recipe model's ingredient — same shape (Name, Value, Unit), different aggregate
- `Value` ~ `Value` — proposedSameAs Con_IngredientValue: same word 'Value' on the Recipe model's ingredient
- `how to serve` ~ `how to serve` — example hold course 2 warm while serving soup
- `course` ~ `Course` — proposedSameAs Con_Course: same word, same 1..10, on the Meal Plan model — the proposal's course vs the plan's course
- `different courses can have the same step when served in parallel` ~ `different courses can have the same step when served in parallel` — proposedSameAs R_MP_SameStepInParallel: identical text on the Meal Plan model, where it sits beside 'step'
- `recipe` ~ `recipe` — example 7cf09822-…
- `Chef help is visible only to the original requester` ~ `If help provider is Chef only original requester can see the help` — contract proposal ('Chef privacy'); a Chef provider does not gain read access by authorship. No artifact draws this — closest is the glossary 'chef help is provided exclusively'.
- `meal` ~ `dish` — 'meal' inside course, refers 1 recipe — NOT the plan-level 'meal' (breakfast…supper)
- `delivery Status` ~ `Status` — proposedSameAs Con_Status_Notif: same values NEW / READ; moved from the notification to each delivery
- `Request help meal plan` ~ `Request help` — proposedSameAs Cmd_RequestHelp: the big board's 'Request help', narrowed here to the meal-plan kind
- `Request help meal plan` ~ `POST /help-requests` — proposedSameAs Cmd_RequestHelp: the big board's 'Request help', narrowed here to the meal-plan kind
- `Cancel help request` ~ `DELETE /help-requests/{helpRequestId}` — No actor drawn on this row. The two shield stickies beside it name two candidates: the Cook and the System.
- `Help request cancelled` ~ `DELETE /help-requests/{helpRequestId}` — Alternative to 'Help provided' (row 2). No state sticky; the Help Request model's status values (Open, Answered, Closed) have no 'Cancelled'.
- `Chef can only be asked when cook is premium user.` ~ `Only premium users allowed to ask Chef` — proposedSameAs R_ESD_OnlyPremiumAskChef: the same rule written twice side by side on one board
- `Only a premium Cook can request; an open request closes when premium ends` ~ `Only premium users allowed to ask Chef` — proposedSameAs: map adds 'an open request closes when premium ends'
- `Cook can accept the answer` ~ `At least one Help must be accepted` — No accept command or event on the board.
- `Accepting an answer closes the whole request` ~ `At least one Help must be accepted` — proposedSameAs: accepting closes the request (Help Request v2: at least one Help must be accepted)
- `Cook can cancel their request when answer takes too long` ~ `Only in status open` — proposedSameAs R_OnlyInStatusOpen: sync canvas allows DELETE only while open; the board adds a timeout condition, not a status
- `Help Meal plan can be provided by Chef, community, or Grandma` ~ `Chef support only for menu proposal` — proposedSameAs R_HR_ChefSupportOnlyForMenuProposal: both tie Chef to the meal-plan / menu-proposal kind
- `The Chef proposes the courses and a recipe for each; Chefs never handle substitutions` ~ `Chef support only for menu proposal` — proposedSameAs: 'Chefs never handle substitutions'
- `Help Meal plan` ~ `Help Meal plan` — What 'Provide Help' produces — the answer. Split from glossary v2's 'Help Meal plan', which is a kind of Help Request (one word, two concepts).
- `Help request Meal plan` ~ `Help Meal plan` — drawn twice: produced by 'Request help meal plan' and by 'Cancel help request'
- `Help with Menu` ~ `Help Meal plan` — Story card: As a Cook, I want to ask a Chef to propose a Menu for my Occasion, so that I get help planning and preparing my meals. This is a premium feature. (inContext from the US-CA prefix.)
- `Help request Meal plan` ~ `Help request Meal plan` — read model (green); drawn twice, after 'Help requested' and after 'Help request cancelled'
- `Help request Meal plan` ~ `Help request` — read model (green); drawn twice, after 'Help requested' and after 'Help request cancelled'
- `Help Meal plan` ~ `Help Meal plan` — read model (green) after 'Help provided'
- `Help Meal plan` ~ `Help response` — read model (green) after 'Help provided'
- `Cook notified` ~ `Notification` — proposedSameAs Con_Notification: event vs the Notification aggregate it presumably creates (cross-class)
- `Show help` ~ `GET /helps/{helpId}` — UI / screen sticky (grey, monitor icon); shows read model 'Help Meal plan'
- `Show help request` ~ `GET /help-requests/{helpRequestId}` — UI / screen sticky (grey, monitor icon); shows read model 'Help request Meal plan' to Cook and Chef
- `Help request Ingredients` ~ `Help request Ingredient` — proposedSameAs Con_HelpRequestIngredient: plural/singular on ONE board (row 1 vs cancel row)
- `Help request Ingredient` ~ `Help request Ingredient` — Ingredient board: rows 1 and 2. Also the cancel-row read model on the Catastrophe AND Preparation-step boards (as written) — the same sticky on three boards.
- `Help request Catastrophe` ~ `Help request Catastrophe` — proposedSameAs Con_HelpRequestCatastrophe: same label, read model vs business object
- `Help request Preparation step` ~ `Help request Preparation step` — proposedSameAs Con_HelpRequestPreparationStep: same label, read model vs business object
- `Help Catastrophe` ~ `Help Catastrophe` — proposedSameAs: same label, read model vs business object
- `Help Substitutions` ~ `Help Substitutions` — proposedSameAs: same label, read model vs business object
- `Help Preparation step` ~ `Help Preparation step` — proposedSameAs: same label, read model vs business object
- `Help request Ingredients` ~ `Help with Ingredients` — proposedSameAs Con_HelpRequestIngredient: plural/singular on ONE board (row 1 vs cancel row)
- `Help with Ingredients` ~ `Help with Ingredients` — Story card: As a Cook, I want to ask a help provider for Help with Ingredients, so that I can still cook when an ingredient is missing or doesn't suit my guests. (inContext from the US-CA prefix.)
- `Help request Preparation step` ~ `Help for Meal Preparation Step` — Preparation-step board: rows 1 and 2. Also the cancel-row business object on the Catastrophe board (as written).
- `Help for Meal Preparation` ~ `Help for Meal Preparation Step` — Story card: As a Cook, I want to ask a help provider for Help with a Meal Preparation Step, so that I can complete a preparation step I'm unsure about. (inContext from the US-CA prefix.)
- `Recipe Ingredient` ~ `Ingredient` — proposedSameAs Con_Ingredient: Recipe Catalog read model vs glossary term (Recipe contains Ingredient)
- `Request help Catastrophe` ~ `Request help meal plan` — proposedSameAs Cmd_RequestHelpMealPlan: four per-type request commands on four boards — one command with a type parameter (the contracts have one POST /help-requests), or four?
- `Request help ingredients` ~ `Request help meal plan` — proposedSameAs: see Cmd_RequestHelpCatastrophe
- `Request help Preparation step` ~ `Request help meal plan` — proposedSameAs: see Cmd_RequestHelpCatastrophe
- `Help with Menu` ~ `Request help meal plan` — Story card: As a Cook, I want to ask a Chef to propose a Menu for my Occasion, so that I get help planning and preparing my meals. This is a premium feature. (inContext from the US-CA prefix.)
- `Help Substitutions can be provided by community, or Grandma` ~ `Help Preparation step can be provided by community, or Grandma` — proposedSameAs: same provider rule (community or Grandma) per help type — one rule 'only menu proposals may go to a Chef'?
- `Help with a preparation step goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` ~ `Help Preparation step can be provided by community, or Grandma` — 
- `Catastrophe help goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` ~ `Help Preparation step can be provided by community, or Grandma` — proposedSameAs: the Catastrophe board's provider sticky reads 'Help Preparation step …' — the map says the same providers for catastrophes, so the sticky's content is right even if its wording was copied
- `Help with Ingredients` ~ `Request help ingredients` — Story card: As a Cook, I want to ask a help provider for Help with Ingredients, so that I can still cook when an ingredient is missing or doesn't suit my guests. (inContext from the US-CA prefix.)
- `Help for Meal Preparation` ~ `Request help Preparation step` — Story card: As a Cook, I want to ask a help provider for Help with a Meal Preparation Step, so that I can complete a preparation step I'm unsure about. (inContext from the US-CA prefix.)
- `Meal Preparation Catastrophe` ~ `Request help Catastrophe` — Story card: As a Cook, I want to ask a help provider for help with my kitchen catastrophe, e.g. a burnt meal, so that I get help to rescue my meals and dinners. (inContext from the US-CA prefix.)
- `Note` ~ `note` — proposedSameAs Con_Note: SAME WORD, NOT MERGED. Help model 'note' is the provider's remark inside a menu proposal ('Be carefule, prepare everything'); the maps' Note is the Cook's feedback on a rejected answer or a cancel, kept for future requests.
- `Preparation step` ~ `Recipe Preparation step` — proposedSameAs Con_Step: glossary v2 'Step'
- `A Chef can review any Menu from the Grandma Avatar` ~ `Chef can review a dinner plan of Grandma Avartar.` — proposedSameAs: 'A Chef can review any Menu from the Grandma Avatar' vs board 'Chef can review a dinner plan of Grandma Avartar.' — Menu vs dinner plan
- `A Cook picks a Chef by name and can have several open requests` ~ `Chef needs to be selected` — proposedSameAs: 'picks a Chef by name' vs 'Chef needs to be selected'
- `An Answer is the complete Menu; the Cook accepts, rejects or leaves it` ~ `Cook can accept the answer` — proposedSameAs: map adds reject and leave
- `The Cook can cancel an open request at any time, with an optional note` ~ `Cook can cancel their request when answer takes too long` — proposedSameAs: map 'at any time' is broader than board 'when answer takes too long'
- `Unanswered after 24 h: cancelled; a provider not yet asked is suggested` ~ `System cancels request when answer takes too long` — proposedSameAs: map gives 24 h and adds 'a provider not yet asked is suggested'
- `Unanswered after 12 h: cancelled; a provider not yet asked is suggested` ~ `System cancels request when answer takes too long` — proposedSameAs: map gives 12 h
- `Unanswered: cancelled after 15 min (Community) or 5 min (Grandma); a provider not yet asked is suggested` ~ `System cancels request when answer takes too long` — proposedSameAs: map gives 15 min Community / 5 min Grandma
- `First request times out after 48 h or 24 h before the Occasion, whichever is earlier; every reset gives 48 h` ~ `System cancels request when answer takes too long` — proposedSameAs: map says 'times out' and suggests another Chef; it does not say the request is cancelled
- `Help with Ingredients goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` ~ `Help Substitutions can be provided by community, or Grandma` — proposedSameAs: map adds 'never to a Chef; every Cook can ask'
- `Help with Ingredients goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` ~ `No Chef support for ingredient substitution` — proposedSameAs: map adds 'never to a Chef; every Cook can ask'
- `Help with a preparation step goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` ~ `No Chef support for Preparation step preparation step` — 
- `Catastrophe help goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` ~ `No Chef support for Preparation step Catastrophe` — proposedSameAs: the Catastrophe board's provider sticky reads 'Help Preparation step …' — the map says the same providers for catastrophes, so the sticky's content is right even if its wording was copied
- `Notes are kept and shown on future requests` ~ `Notes are kept and shown on future requests for the same step` — proposedSameAs: near-identical; US-CA-03 adds 'for the same step'

### Changed between revisions

One artifact changing its mind. Both statements stand.

- `As_GoalMetric_v2` → `As_GoalMetric_v3`
- `As_FamousChefsPartner_Class` → `As_FamousChefsPartner_Class_v2`
- `As_NutritionRequirementManagement_Class` → `As_NutritionRequirementManagement_Class_v2`
- `As_GrandmaGrandpaAI_Class` → `As_GrandmaGrandpaAI_Class_v2`
- `As_Rating_L2_Class` → `As_Rating_L2_Class_v2`
- `As_MealChooser_Class` → `As_MealChooser_Class_v3`
- `Help Request contains Picture` → `Help Request contains Picture`
- `Help contains Picture` → `Help contains Picture`
- `Thanks contains Picture` → `Thanks contains Picture`
- `Help contains Ingredient Substitute` → `Help contains Ingredient Substitute`
- `Help contains Preparation Step Explanation` → `Help contains Preparation Step Explanation`
- `Help contains Steps to Mitigate Catastrophe` → `Help contains Steps to Mitigate Catastrophe`
- `Recipe Catalog → Meal Planning: Recipe` → `Recipe Catalog → Meal Planning: GET Recipe`
- `Meal Planning → Cooking Assistance: Menu, Ingredients, Recipe (RM)` → `Meal Planning → Cooking Assistance: POST Menu (RM), Ingredietens (RM), Recipe (RM), Help request`
- `Cooking Assistance → Meal Planning: Help response` → `Cooking Assistance → Meal Planning: GET Help response`
- `Cooking Assistance → Grandma Avatar AI: Help request` → `Cooking Assistance → Grandma Avatar AI: Help requested (event), Help request`
- `Grandma Avatar AI → Cooking Assistance: Help response` → `Grandma Avatar AI → Cooking Assistance: Help provided (event), Help response`
- `Cooking Assistance → Notification: Help request, Help response` → `Cooking Assistance → Notification: Help requested (event), Help provided (event), Help request, Help response`
- `Media → Cooking Assistance: Pictures` → `Media → Cooking Assistance: GET Pictures`
- `Cooking Assistance → Meal Preparation: Help response` → `Cooking Assistance → Meal Preparation: GET Help response`
- `Meal Preparation → Cooking Assistance: Menu (RM), Recipe (RM)` → `Meal Preparation → Cooking Assistance: POST Menu (RM), Ingredietens (RM), Recipe (RM), Pictures (RM), Help request`
- `Media → Sharing: Pictures` → `Sharing → Media: GET Pictures`
- `Meal Preparation → Sharing: Help response` → `Sharing → Meal Preparation: GET Help response`
- `Cook Profile → Consent Management: Consent` → `Cook Profile → Consent Management: POST Cook (RM), Consent`
- `Consent Management → Sharing: Consent` → `Sharing → Consent Management: GET Consent`
- `Sharing → Meal Preparation: GET Help response` → `Sharing → Meal Preparation: GET Help Meal`
- `At least one Help must answer it` → `At least one Help must be accepted`
- `course contains meal` → `course contains dish`
- `As_CourseContainsMeal_MP` → `As_CourseContainsDish_MP2`
- `Media contains links` → `Media contains links`

### Contradictions

Both sides stand. The room settles these.

- As_HR_PreferredProvider_Model **vs** As_HR_AtCommunityAndGrandma_G2
- As_CourseContainsMeal_MP **vs** As_CourseContainsMeal_G2
- As_ThanksContainsPictures_TH **vs** As_ThanksContainsPicture_G2
- As_CP_ItemPath_Contract **vs** As_CP_ItemPath_Canvas
- As_Wire_HR_GA **vs** As_Wire_HRC_CA
- As_Wire_HP_CA **vs** As_Wire_HP_GA
- As_HPPayload_GA **vs** As_HPPayload_NOT
- As_HRPicture_HR2 **vs** As_HRPicture_G2
- Chef can review a dinner plan of Grandma Avartar. **vs** Chef help is porovided exclusively
- A Chef can review any Menu from the Grandma Avatar **vs** Chef help is porovided exclusively
- Cook cannot answer their own request **vs** A cook can answer their own request - except for Chef requests
- INV-36: A Cook never answers their own request **vs** A cook can answer their own request - except for Chef requests
- As_Def_EM01_Con_Menu **vs** Course contains Meal
- An Answer is the complete Menu; the Cook accepts, rejects or leaves it **vs** Help contains Menu proposal
- A request covers one ingredient in any recipe, with its substitute requirements **vs** Help Request contains ingredients
- INV-32: The Chef proposes the courses and a recipe for each; Chefs never handle substitutions **vs** Help Meal plan can be provided by Chef, community, or Grandma
- As_ImplWording_US_CA_03_R1_E4 **vs** As_MapWording_Ex_EM03_R1_E4
- As_ImplWording_US_CA_03_R2_E3 **vs** As_MapWording_Ex_EM03_R2_E3
- As_ImplWording_US_CA_03_R3_E1 **vs** As_MapWording_Ex_EM03_R3_E1
- As_ImplWording_US_CA_03_R5_E2 **vs** As_MapWording_Ex_EM03_R5_E2
- As_ImplWording_US_CA_03_R7_E1 **vs** As_MapWording_Ex_EM03_R7_E1
- As_ImplWording_US_CA_03_R7_E2 **vs** As_MapWording_Ex_EM03_R7_E2
- As_ImplWording_US_CA_02_R1_E4 **vs** As_MapWording_Ex_EM02_R1_E4
- As_ImplWording_US_CA_04_R1_E4 **vs** As_MapWording_Ex_EM02_R1_E4
- As_ImplWording_US_CA_02_R4_E2 **vs** As_MapWording_Ex_EM02_R4_E2
- As_ImplWording_US_CA_02_R5_E3 **vs** As_MapWording_Ex_EM02_R5_E3
- As_ImplWording_US_CA_04_R4_E1 **vs** As_MapWording_Ex_EM04_R4_E1
- As_ImplWording_US_CA_04_R7_E1 **vs** As_MapWording_Ex_EM04_R7_E1
- As_ImplWording_US_CA_04_R8_E1 **vs** As_MapWording_Ex_EM04_R8_E1
- As_ImplWording_US_CA_04_R9_E5 **vs** As_MapWording_Ex_EM04_R9_E5
- As_ImplWording_US_CA_01_R7_E6 **vs** As_MapWording_Ex_EM01_R7_E6
- As_ImplWording_US_CA_01_R8_E5 **vs** As_MapWording_Ex_EM01_R8_E5
- As_Impl_HelpEntityInHelpRequest **vs** As_Model_HelpAggregateRoot

### Worth a second look

- `B3-S06 — Time out help request (TimeOutDueHelpRequests)` — 42 edges, but only one artifact says it exists
- `B3-S05 — Reject help` — 37 edges, but only one artifact says it exists
- `B1-S01 — Request help meal plan (RequestHelpWithMealPlan)` — 35 edges, but only one artifact says it exists
- `B3-S04 — Accept help` — 32 edges, but only one artifact says it exists
- `B4-S01 — Request help Catastrophe (RequestHelpWithCatastrophe)` — 28 edges, but only one artifact says it exists
- `B3-S03 — Cancel help request` — 25 edges, but only one artifact says it exists
- `B3-S01 — Request help Preparation step (RequestHelpWithPreparationStep)` — 22 edges, but only one artifact says it exists
- `B1-S02 — Provide Help (Menu, Chef only)` — 21 edges, but only one artifact says it exists
- `B2-S01 — Request help ingredients (RequestHelpWithIngredient)` — 20 edges, but only one artifact says it exists
- `B4-S02 — Provide Help (catastrophe)` — 18 edges, but only one artifact says it exists
- `B3-S02 — Provide Help (preparation step)` — 18 edges, but only one artifact says it exists
- `B2-S02 — Provide Help (substitutions)` — 17 edges, but only one artifact says it exists
- `An Answer is the complete Menu; the Cook accepts, rejects or leaves it` — 16 edges, but only one artifact says it exists
- `answerType` — 16 edges, but only one artifact says it exists
- `First request times out after 48 h or 24 h before the Occasion, whichever is earlier; every reset gives 48 h` — 15 edges, but only one artifact says it exists
- `howto Step` — 14 edges, but only one artifact says it exists
- `Unanswered: cancelled after 15 min (Community) or 5 min (Grandma); a provider not yet asked is suggested` — 13 edges, but only one artifact says it exists
- `Larder` — 13 edges, but only one artifact says it exists
- `Step` — 12 edges, but only one artifact says it exists
- `Unanswered after 24 h: cancelled; a provider not yet asked is suggested` — 12 edges, but only one artifact says it exists
- `answer` — 12 edges, but only one artifact says it exists
- `Request help meal plan` — 12 edges, but only one artifact says it exists
- `image` — 12 edges, but only one artifact says it exists
- `Recipe Search` — 12 edges, but only one artifact says it exists
- `Only a premium Cook can request; an open request closes when premium ends` — 11 edges, but only one artifact says it exists
- `type` — 11 edges, but only one artifact says it exists
- `Unanswered after 12 h: cancelled; a provider not yet asked is suggested` — 11 edges, but only one artifact says it exists
- `An answer can propose several substitutes, each one ingredient or a mix with amounts; accepting one closes the whole request` — 11 edges, but only one artifact says it exists
- `Only owner can change` — 10 edges, but only one artifact says it exists
- `Help with Ingredients goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` — 10 edges, but only one artifact says it exists
- `An answer may include pictures; accepting an answer closes the whole request` — 10 edges, but only one artifact says it exists
- `Help Meal plan` — 10 edges, but only one artifact says it exists
- `Help with a preparation step goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` — 10 edges, but only one artifact says it exists
- `Meal preparation` — 10 edges, but only one artifact says it exists
- `A request describes one catastrophe with one dish; a recipe can be given` — 10 edges, but only one artifact says it exists
- `Cooking Support` — 10 edges, but only one artifact says it exists
- `Catastrophe help goes to the Community and/or Grandma Avatar, never to a Chef; every Cook can ask` — 10 edges, but only one artifact says it exists
- `The Chef proposes the courses and a recipe for each; Chefs never handle substitutions` — 10 edges, but only one artifact says it exists
- `recipe` — 10 edges, but only one artifact says it exists
- `consent Text` — 9 edges, but only one artifact says it exists
- `Meal Preparation Step` — 9 edges, but only one artifact says it exists
- `A request can only have one step: one numbered step of one recipe` — 9 edges, but only one artifact says it exists
- `substitutes` — 9 edges, but only one artifact says it exists
- `A request covers exactly one Occasion` — 9 edges, but only one artifact says it exists
- `A request covers one ingredient in any recipe, with its substitute requirements` — 9 edges, but only one artifact says it exists
- `A Cook picks a Chef by name and can have several open requests` — 9 edges, but only one artifact says it exists
- `Not accepted: sent again to the same providers with a note and new deadlines` — 9 edges, but only one artifact says it exists
- `catastrophe mitigation` — 9 edges, but only one artifact says it exists
- `substitute ingredient` — 9 edges, but only one artifact says it exists
- `Help Meal plan` — 9 edges, but only one artifact says it exists
- `Which wording of US-CA-03 R5.E2/R7 and Ex_EM01_R7_E6/R8_E5 is right — the graph's or the implementation's?` — 9 edges, but only one artifact says it exists
- `A Chef can review any Menu from the Grandma Avatar` — 9 edges, but only one artifact says it exists
- `Community Administrator` — 9 edges, but only one artifact says it exists
- `Request help ingredients` — 8 edges, but only one artifact says it exists
- `Only owner can delete` — 8 edges, but only one artifact says it exists
- `Not accepted: sent again to the same providers with a note on what didn't work, new 12 h deadline` — 8 edges, but only one artifact says it exists
- `current step` — 8 edges, but only one artifact says it exists
- `Not accepted: the request stays open and goes to the same providers again, new 24 h deadline` — 8 edges, but only one artifact says it exists
- `Rejected substitutes are kept as notes and not proposed again, now or later` — 8 edges, but only one artifact says it exists
- `Notes are kept and shown on future requests for the same step` — 8 edges, but only one artifact says it exists
- `A new request needs at least 48 h before the Occasion` — 8 edges, but only one artifact says it exists
- `Request help Catastrophe` — 8 edges, but only one artifact says it exists
- `course` — 8 edges, but only one artifact says it exists
- `meal` — 8 edges, but only one artifact says it exists
- `Request help Preparation step` — 8 edges, but only one artifact says it exists
- `Help request Meal plan` — 8 edges, but only one artifact says it exists
- `18:47 "still tastes smoky"` — 7 edges, but only one artifact says it exists
- `Lena rejects on Friday 21:00 with the Occasion on Saturday 19:00` — 7 edges, but only one artifact says it exists
- `Lena adds a photo of the burnt bottom` — 7 edges, but only one artifact says it exists
- `Chef` — 7 edges, but only one artifact says it exists
- `At least one Help must be accepted` — 7 edges, but only one artifact says it exists
- `Cooking Help` — 7 edges, but only one artifact says it exists
- `Does a request to two providers carry one state or one per provider?` — 7 edges, but only one artifact says it exists
- `Only Chefs who can answer in time can be selected, in their own time zone` — 7 edges, but only one artifact says it exists
- `Grandma proposes a mix or quark; Lena takes the mix` — 7 edges, but only one artifact says it exists
- `Next week, crème fraîche in mushroom sauce` — 7 edges, but only one artifact says it exists
- `Both asked, nothing accepted at 18:47` — 7 edges, but only one artifact says it exists
- `Marco silent until Wednesday 18:00` — 7 edges, but only one artifact says it exists
- `The request sent again shows the note and keeps mascarpone out` — 7 edges, but only one artifact says it exists
- `Grandma's mitigation accepted at 18:44` — 7 edges, but only one artifact says it exists
- `Help Substitutions can be provided by community, or Grandma` — 7 edges, but only one artifact says it exists
- `Who resolves picture links (O-4)?` — 7 edges, but only one artifact says it exists
- `Cook asks Grandma Avatar for Help with Pictures` — 7 edges, but only one artifact says it exists
- `Preparation step` — 7 edges, but only one artifact says it exists
- `meal` — 7 edges, but only one artifact says it exists
- `Help Meal plan can be provided by Chef, community, or Grandma` — 7 edges, but only one artifact says it exists
- `Both asked; Lena accepts Jonas's answer at 18:45` — 7 edges, but only one artifact says it exists
- `owner` — 7 edges, but only one artifact says it exists
- `Cook asks Grandma Avatar for Help with Meal Preparation Step` — 7 edges, but only one artifact says it exists
- `As_Impl_HelpEntityInHelpRequest` — 7 edges, but only one artifact says it exists
- `Content Creation` — 7 edges, but only one artifact says it exists
- `Jonas proposes yogurt, Mia mascarpone; Lena takes Jonas's` — 7 edges, but only one artifact says it exists
- `only giver allowed` — 7 edges, but only one artifact says it exists
- `Notes are kept and shown on future requests` — 7 edges, but only one artifact says it exists
- `Meal` — 7 edges, but only one artifact says it exists
- `Chef can review a dinner plan of Grandma Avartar.` — 7 edges, but only one artifact says it exists
- `Grandma proposes yogurt, quark and sour cream; Lena takes yogurt` — 7 edges, but only one artifact says it exists
- `Who verifies QS-03 in production, QS-06 and QS-14 alert routing, and owns dead-letter replay, Hikari timeouts and the manual security run?` — 7 edges, but only one artifact says it exists
- `DELETE /help-requests/{helpRequestId}` — 7 edges, but only one artifact says it exists
- `Community` — 7 edges, but only one artifact says it exists
- `Accepting an answer closes the whole request` — 7 edges, but only one artifact says it exists
- `Cook asks Community for Help with Ingredients` — 7 edges, but only one artifact says it exists
- `The rice burns too` — 6 edges, but only one artifact says it exists
- `Jonas finds no good substitute for saffron` — 6 edges, but only one artifact says it exists
- `Only Grandma asked at 18:40, silent until 18:45` — 6 edges, but only one artifact says it exists
- `Community Administrator findes Other cooks for Rating` — 6 edges, but only one artifact says it exists
- `Lena rejects Grandma's answer with a note` — 6 edges, but only one artifact says it exists
- `Ingredients` — 6 edges, but only one artifact says it exists
- `GET /helps` — 6 edges, but only one artifact says it exists
- `Tom on the free plan asks about his collapsed soufflé` — 6 edges, but only one artifact says it exists
- `Community Administrator selects Recipe for Preparation` — 6 edges, but only one artifact says it exists
- `Lena asks Grandma for a crème fraîche substitute` — 6 edges, but only one artifact says it exists
- `Lena rejects on Wednesday 18:00` — 6 edges, but only one artifact says it exists
- `publishes HelpRequestCreated` — 6 edges, but only one artifact says it exists
- `Asked Thursday 19:00 for Saturday 19:00` — 6 edges, but only one artifact says it exists
- `Marco answers Wednesday 17:58` — 6 edges, but only one artifact says it exists
- `Lena's premium ended yesterday` — 6 edges, but only one artifact says it exists
- `A catastrophe request can contain photos` — 6 edges, but only one artifact says it exists
- `Tom on the free plan asks Marco` — 6 edges, but only one artifact says it exists
- `Nothing accepted while both were asked` — 6 edges, but only one artifact says it exists
- `supports unexperienced members` — 6 edges, but only one artifact says it exists
- `Meal Planning → Cooking Assistance: Menu, Ingredients, Recipe (RM)` — 6 edges, but only one artifact says it exists
- `Help request created` — 6 edges, but only one artifact says it exists
- `help provider type` — 6 edges, but only one artifact says it exists
- `Sam in New York can answer in time` — 6 edges, but only one artifact says it exists
- `Tom on the free plan asks the Community` — 6 edges, but only one artifact says it exists
- `Marco sends a second Menu before Lena decides` — 6 edges, but only one artifact says it exists
- `Other cooks` — 6 edges, but only one artifact says it exists
- `Saturday 18:40, Lena asks Grandma about her burnt roast chicken` — 6 edges, but only one artifact says it exists
- `Lena's Occasion has 101 guests` — 6 edges, but only one artifact says it exists
- `If help provider is Chef only original requester can see the help` — 6 edges, but only one artifact says it exists
- `Is offering the review option (US-CA-01 R6.E2) the service's or the client's?` — 6 edges, but only one artifact says it exists
- `Lena's Occasion is named "   "` — 6 edges, but only one artifact says it exists
- `Lena's premium ends while her request is open` — 6 edges, but only one artifact says it exists
- `Lena doesn't accept Grandma's sour cream on Monday at 11:00` — 6 edges, but only one artifact says it exists
- `18:50 Lena cancels: "ordered pizza"` — 6 edges, but only one artifact says it exists
- `A request is text only` — 6 edges, but only one artifact says it exists
- `Only the Community was asked and stayed silent` — 6 edges, but only one artifact says it exists
- `Lena cancels with a note` — 6 edges, but only one artifact says it exists
- `Jonas answers on Tuesday at 17:59` — 6 edges, but only one artifact says it exists
- `Both asked, both silent for 24 hours` — 6 edges, but only one artifact says it exists
- `Chef provides Help to plan Dinner` — 6 edges, but only one artifact says it exists
- `Lena tries to pass it to Sam, away next week` — 6 edges, but only one artifact says it exists
- `Which message types does the Notification context offer, and who notifies Community members (INV-21 policy part)?` — 6 edges, but only one artifact says it exists
- `Lena adds her recipe` — 6 edges, but only one artifact says it exists
- `Roast chicken burnt on the bottom, guests at 19:00` — 6 edges, but only one artifact says it exists
- `Search recipes by meal, ingredients, and diets` — 6 edges, but only one artifact says it exists
- `Only the Community asked on Monday at 18:00, silent until Tuesday at 18:00` — 6 edges, but only one artifact says it exists
- `Lena picks Marco` — 6 edges, but only one artifact says it exists
- `Both asked, both silent until 18:55` — 6 edges, but only one artifact says it exists
- `publishes HelpProvided` — 6 edges, but only one artifact says it exists
- `delivery` — 6 edges, but only one artifact says it exists
- `Accepting Grandma's answer closes the request for the Community too` — 6 edges, but only one artifact says it exists
- `Lena cancels without a note` — 6 edges, but only one artifact says it exists
- `May an Occasion's texts be blank (O-9)?` — 6 edges, but only one artifact says it exists
- `Next month, burnt roast chicken again, with the recipe` — 6 edges, but only one artifact says it exists
- `Asking chef Marco is refused` — 6 edges, but only one artifact says it exists
- `How are Chef availability and time zone obtained, and what does nextChef return (INV-30)?` — 6 edges, but only one artifact says it exists
- `Asking chef Marco is refused` — 6 edges, but only one artifact says it exists
- `Asked Thursday 20:00 for Saturday 19:00` — 6 edges, but only one artifact says it exists
- `Lena asks the Community and Grandma together` — 6 edges, but only one artifact says it exists
- `Lena cancels: found it at her neighbour's` — 6 edges, but only one artifact says it exists
- `No Chef support for Preparation step Catastrophe` — 6 edges, but only one artifact says it exists
- `Which characters count as blank (NBSP, zero-width), and do PostgreSQL trim and Java strip() agree?` — 6 edges, but only one artifact says it exists
- `A photo cannot be attached to the request` — 6 edges, but only one artifact says it exists
- `Jonas answers at 18:54` — 6 edges, but only one artifact says it exists
- `Both asked, Lena accepts Grandma's quark` — 6 edges, but only one artifact says it exists
- `Tom on the free plan asks about step 2 of his bread` — 6 edges, but only one artifact says it exists
- `Grandma Avatar provides Help with Meal Preparation Step` — 6 edges, but only one artifact says it exists
- `What bounds hold for guests and servings (O-10)?` — 6 edges, but only one artifact says it exists
- `Marco proposes main and dessert only` — 6 edges, but only one artifact says it exists
- `Lena cannot answer her own request` — 6 edges, but only one artifact says it exists
- `Lena accepts Mia's answer` — 6 edges, but only one artifact says it exists
- `GET /cooks/{cookId}` — 6 edges, but only one artifact says it exists
- `Marco proposes 11 courses` — 6 edges, but only one artifact says it exists
- `Lena asks for help with a title of only non-breaking and zero-width spaces (step 3 r39)` — 6 edges, but only one artifact says it exists
- `Lena asks for help with the title "   "` — 6 edges, but only one artifact says it exists
- `Lena cannot add step 6 to her open request on step 4` — 6 edges, but only one artifact says it exists
- `Community provides Help with Ingredients Substitutes` — 6 edges, but only one artifact says it exists
- `Lena's request shows the recipe, the step and her question` — 6 edges, but only one artifact says it exists
- `Lena, who is also a Chef, picks herself` — 6 edges, but only one artifact says it exists
- `Lena asks the Community and Grandma together` — 6 edges, but only one artifact says it exists
- `type` — 6 edges, but only one artifact says it exists
- `Lena takes Ana on Friday 19:00` — 6 edges, but only one artifact says it exists
- `Cook asks Chef for Help` — 6 edges, but only one artifact says it exists
- `Which slices realise QS-12 (erasure on Cook deregistered) and QS-13 (audit trail)?` — 6 edges, but only one artifact says it exists
- `A rejected answer is never accepted later` — 6 edges, but only one artifact says it exists
- `Cook needs Help with Ingredients` — 6 edges, but only one artifact says it exists
- `Lena never responds` — 6 edges, but only one artifact says it exists
- `Lena accepts Grandma's answer` — 6 edges, but only one artifact says it exists
- `Should HelpRequestCreated broadcast the Occasion (dietary needs) to every subscriber (O-11)?` — 6 edges, but only one artifact says it exists
- `Only Grandma was asked and stayed silent` — 6 edges, but only one artifact says it exists
- `Lena closes Ana's request herself` — 6 edges, but only one artifact says it exists
- `Crème fraîche and bacon mean two requests` — 6 edges, but only one artifact says it exists
- `Grandma answers with three photos` — 6 edges, but only one artifact says it exists
- `Only premium users allowed to ask Chef` — 6 edges, but only one artifact says it exists
- `Lena rejects and passes it to Ana` — 6 edges, but only one artifact says it exists
- `Shopping` — 6 edges, but only one artifact says it exists
- `Lena asks Grandma about step 4 of her Hollandaise` — 6 edges, but only one artifact says it exists
- `Next month the note is shown again` — 6 edges, but only one artifact says it exists
- `Both were asked and both stayed silent` — 6 edges, but only one artifact says it exists
- `Lena rejects Marco's Menu Thursday 20:00, Occasion Saturday 19:00` — 6 edges, but only one artifact says it exists
- `Asked Monday 18:00` — 6 edges, but only one artifact says it exists
- `Menus for Saturday dinner and Sunday lunch are two requests` — 6 edges, but only one artifact says it exists
- `Lena accepts Marco's Menu` — 6 edges, but only one artifact says it exists
- `Jonas answers with the explanation "  "` — 6 edges, but only one artifact says it exists
- `Grandma Avatar provides Help to rescue Meal` — 6 edges, but only one artifact says it exists
- `Unsure about steps 4 and 6 means two requests` — 6 edges, but only one artifact says it exists
- `A crème fraîche substitute is never asked of Marco` — 6 edges, but only one artifact says it exists
- `Lena asks the Community at 18:40` — 6 edges, but only one artifact says it exists
- `Sharing → Meal Preparation: GET Help response` — 6 edges, but only one artifact says it exists
- `Cook needs Help for Meal Preparation Step` — 6 edges, but only one artifact says it exists
- `An answer about another step is refused` — 6 edges, but only one artifact says it exists
- `Lena takes Ana on Wednesday 18:00` — 6 edges, but only one artifact says it exists
- `Lena asks Marco for a Menu for "Mother-in-law visiting"` — 6 edges, but only one artifact says it exists
- `Both asked, nothing accepted` — 6 edges, but only one artifact says it exists
- `What happens to later messages when a send channel has no bound queue, and how loud is the relay (O-14)?` — 6 edges, but only one artifact says it exists
- `Lena gives no recipe` — 6 edges, but only one artifact says it exists
- `Lena accepted the mix but cooks with mascarpone only` — 6 edges, but only one artifact says it exists
- `Lena asks the Community and Grandma together` — 6 edges, but only one artifact says it exists
- `Cook needs Help for Meal Planning` — 6 edges, but only one artifact says it exists
- `Marco silent until Wednesday 18:00 — the request times out` — 6 edges, but only one artifact says it exists
- `Lena asks Marco and Ana and accepts Marco's Menu` — 6 edges, but only one artifact says it exists
- `A cook can answer their own request - except for Chef requests` — 6 edges, but only one artifact says it exists
- `When premium ends, how does Cook Assistance learn it and close an open meal-plan request (INV-28 R3.E3)?` — 6 edges, but only one artifact says it exists
- `Marco, the chef who proposed the Hollandaise, is not offered` — 6 edges, but only one artifact says it exists
- `Marco's Menu serves 101` — 6 edges, but only one artifact says it exists
- `Asked Thursday 10:00 for Saturday 19:00` — 6 edges, but only one artifact says it exists
- `Planner` — 6 edges, but only one artifact says it exists
- `An answer one minute before the deadline counts` — 6 edges, but only one artifact says it exists
- `Community members are notified of every request sent to the Community` — 6 edges, but only one artifact says it exists
- `Lena has no Grandma Menu` — 6 edges, but only one artifact says it exists
- `Only Grandma asked on Monday at 10:00, silent until Tuesday at 10:00` — 6 edges, but only one artifact says it exists
- `Marco proposes starter, main and dessert` — 6 edges, but only one artifact says it exists
- `May a meal plan be addressed to any UUID as Chef (O-13)?` — 6 edges, but only one artifact says it exists
- `Where does the Occasion live on a Menu help request?` — 6 edges, but only one artifact says it exists
- `An answer with 11 photos is refused` — 6 edges, but only one artifact says it exists
- `200 g crème fraîche in tomato soup, the shop has none` — 6 edges, but only one artifact says it exists
- `Lena's Occasion has the <field> "  "` — 6 edges, but only one artifact says it exists
- `Lena rejects mascarpone, too heavy` — 6 edges, but only one artifact says it exists
- `Lena asks Marco to review Grandma's "Lasagne and salad"` — 6 edges, but only one artifact says it exists
- `Bacon in carbonara for a vegetarian guest` — 6 edges, but only one artifact says it exists
- `Lena cancels without a note` — 6 edges, but only one artifact says it exists
- `Both asked, Grandma silent at 18:45` — 6 edges, but only one artifact says it exists
- `Only the Community asked at 18:40, silent until 18:55` — 6 edges, but only one artifact says it exists
- `Jonas and Mia both answer` — 6 edges, but only one artifact says it exists
- `Lena cancels before any answer` — 6 edges, but only one artifact says it exists
- `Sam is away until Saturday` — 6 edges, but only one artifact says it exists
- `Cook (prepares Meal) and shares online` — 5 edges, but only one artifact says it exists
- `Other cooks (rate Meal) and share online` — 5 edges, but only one artifact says it exists
- `As_CourseContainsMeal_MP` — 5 edges, but only one artifact says it exists
- `May a Cook address a meal plan to themself?` — 5 edges, but only one artifact says it exists
- `Cook (thanks Grandma) and shares Pictures with Community` — 5 edges, but only one artifact says it exists
- `PATCH /recipes/{recipeId}/how-to-steps/{howToStepId}` — 5 edges, but only one artifact says it exists
- `delivery Status` — 5 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM02_R1_E4` — 5 edges, but only one artifact says it exists
- `Sharing → Meal Preparation: GET Help Meal` — 5 edges, but only one artifact says it exists
- `How does the error contract cover NoHelpProviderChosen, 422 VALIDATION_FAILED on provideHelp, the unlisted codes, container problems P1–P3, Allow on 405 and transport-error titles?` — 5 edges, but only one artifact says it exists
- `Cook thanks Grandma Avatar` — 5 edges, but only one artifact says it exists
- `What are the Grandma Avatar exchange and message names?` — 5 edges, but only one artifact says it exists
- `Does a meal-plan help request carry a recipe?` — 5 edges, but only one artifact says it exists
- `Cook (thanks Grandma Avatar) and shares Pictures with Community` — 5 edges, but only one artifact says it exists
- `Is the budget a double on the wire (O-18)?` — 5 edges, but only one artifact says it exists
- `Only when cook deregisters` — 5 edges, but only one artifact says it exists
- `Community Administrator plans Competition` — 5 edges, but only one artifact says it exists
- `AI provided help for catastrophe, substitutes, meal plans, meal preparation steps` — 5 edges, but only one artifact says it exists
- `AsyncAPI 3.1.0 or 3.0.0, given Modelina's support?` — 5 edges, but only one artifact says it exists
- `PATCH /recipes/{recipeId}/ingredients/{ingredientId}` — 5 edges, but only one artifact says it exists
- `isAccepted` — 5 edges, but only one artifact says it exists
- `Timer` — 5 edges, but only one artifact says it exists
- `Only requester is allowed to` — 5 edges, but only one artifact says it exists
- `What is the major-version route, and when do the INV-40 oasdiff ignore lines leave?` — 5 edges, but only one artifact says it exists
- `Help request Meal plan` — 5 edges, but only one artifact says it exists
- `Cook thanks Grandma` — 5 edges, but only one artifact says it exists
- `Meal Preparation → Cooking Assistance: Menu (RM), Recipe (RM)` — 5 edges, but only one artifact says it exists
- `Help request Catastrophe` — 5 edges, but only one artifact says it exists
- `thanks` — 5 edges, but only one artifact says it exists
- `help` — 5 edges, but only one artifact says it exists
- `consumes HelpProvided` — 5 edges, but only one artifact says it exists
- `Cook (thanks Community) and shares Pictures with Community` — 5 edges, but only one artifact says it exists
- `Answered help requests can be still answered` — 5 edges, but only one artifact says it exists
- `DELETE /cooks/{cookId}` — 5 edges, but only one artifact says it exists
- `Cook prepares Meal` — 5 edges, but only one artifact says it exists
- `premium` — 5 edges, but only one artifact says it exists
- `Provide thanks visible to other community cooks` — 5 edges, but only one artifact says it exists
- `May a Chef send a second Menu before a rejection (O-12)?` — 5 edges, but only one artifact says it exists
- `Ingredients Substitutes` — 5 edges, but only one artifact says it exists
- `GET /meal-plans` — 5 edges, but only one artifact says it exists
- `Cook plans Dinner with Parents in Law` — 5 edges, but only one artifact says it exists
- `Cook (prepares Meal) and takes Pictures` — 5 edges, but only one artifact says it exists
- `Only owner can delete` — 5 edges, but only one artifact says it exists
- `Are the specs' enums closed, and how does a consumer treat an unknown value?` — 5 edges, but only one artifact says it exists
- `help Request` — 5 edges, but only one artifact says it exists
- `Cook` — 5 edges, but only one artifact says it exists
- `consumes HelpProvided` — 5 edges, but only one artifact says it exists
- `pictures` — 5 edges, but only one artifact says it exists
- `consumes HelpRequested` — 5 edges, but only one artifact says it exists
- `Cook (thanks Chef) and shares Pictures with Community` — 5 edges, but only one artifact says it exists
- `recipe` — 5 edges, but only one artifact says it exists
- `Chef can only be asked when cook is premium user.` — 5 edges, but only one artifact says it exists
- `further Image` — 5 edges, but only one artifact says it exists
- `What deprecation policy backs QS-15 (6 months)?` — 5 edges, but only one artifact says it exists
- `Chef needs to be selected` — 5 edges, but only one artifact says it exists
- `Cook wnat to compare Meal Preparation Skill with other Cooks` — 5 edges, but only one artifact says it exists
- `Cook registers for Competition` — 5 edges, but only one artifact says it exists
- `Help Substitutions` — 5 edges, but only one artifact says it exists
- `Cook (prepares Meal) and takes Pictures` — 5 edges, but only one artifact says it exists
- `How does Cook Assistance read the Recipe Catalog to validate recipe, step and ingredient references (L3, D6)?` — 5 edges, but only one artifact says it exists
- `Community Administrator crowns Winner with Highest rate` — 5 edges, but only one artifact says it exists
- `Cook (burns Meal) and takes Pictures` — 5 edges, but only one artifact says it exists
- `Recipe Catalog → Cooking Assistance: Recipe (catastrophe)` — 5 edges, but only one artifact says it exists
- `Cook thanks Community` — 5 edges, but only one artifact says it exists
- `No Chef support for Preparation step preparation step` — 5 edges, but only one artifact says it exists
- `Cooking Assistance → Notification: Help request, Help response` — 5 edges, but only one artifact says it exists
- `Cook prepares Meal` — 5 edges, but only one artifact says it exists
- `Cook (prepares Meal) and takes Pictures` — 5 edges, but only one artifact says it exists
- `Competition` — 5 edges, but only one artifact says it exists
- `publishes HelpProvided` — 5 edges, but only one artifact says it exists
- `Recipe Preparation step` — 5 edges, but only one artifact says it exists
- `Cook (rescues Meal) and takes Pictures` — 5 edges, but only one artifact says it exists
- `Recipe Catalog → Cooking Assistance: Recipe` — 5 edges, but only one artifact says it exists
- `Cook rescues Meal` — 5 edges, but only one artifact says it exists
- `No Chef support for ingredient substitution` — 5 edges, but only one artifact says it exists
- `Member management` — 5 edges, but only one artifact says it exists
- `Meal Planning → Meal Preparation: Recipe, Menu` — 5 edges, but only one artifact says it exists
- `premium` — 5 edges, but only one artifact says it exists
- `Cook thanks Chef` — 5 edges, but only one artifact says it exists
- `Cook prepares Meal` — 5 edges, but only one artifact says it exists
- `dish` — 5 edges, but only one artifact says it exists
- `Cook prepares Meal` — 5 edges, but only one artifact says it exists
- `Meal Planning` — 5 edges, but only one artifact says it exists
- `Content Rating` — 5 edges, but only one artifact says it exists
- `Only provider is allowed to` — 5 edges, but only one artifact says it exists
- `Cook burns Meal` — 5 edges, but only one artifact says it exists
- `Help Preparation step` — 5 edges, but only one artifact says it exists
- `Only in status open` — 5 edges, but only one artifact says it exists
- `Dietary requirements` — 5 edges, but only one artifact says it exists
- `May a reset push the deadline past the Occasion?` — 5 edges, but only one artifact says it exists
- `Help request Ingredients` — 5 edges, but only one artifact says it exists
- `GET /recipes` — 5 edges, but only one artifact says it exists
- `Other cooks rate Meal` — 5 edges, but only one artifact says it exists
- `PATCH /preparations/{preparationId}/how-to-steps/next` — 4 edges, but only one artifact says it exists
- `GET /notifications/` — 4 edges, but only one artifact says it exists
- `Same howTo as in request` — 4 edges, but only one artifact says it exists
- `As_Model_HelpAggregateRoot` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM02_R4_E2` — 4 edges, but only one artifact says it exists
- `sends Help request created (payload help Request)` — 4 edges, but only one artifact says it exists
- `audience Type` — 4 edges, but only one artifact says it exists
- `Same recipe as in request` — 4 edges, but only one artifact says it exists
- `Cooking Assistance → Meal Planning: Help response` — 4 edges, but only one artifact says it exists
- `Only owner can change` — 4 edges, but only one artifact says it exists
- `As_HR_PreferredProvider_Model` — 4 edges, but only one artifact says it exists
- `As_Wire_HR_GA` — 4 edges, but only one artifact says it exists
- `preparation` — 4 edges, but only one artifact says it exists
- `Cooking Assistance → Grandma Avatar AI: Help request` — 4 edges, but only one artifact says it exists
- `Nutrition requirement management` — 4 edges, but only one artifact says it exists
- `As_CP_ItemPath_Canvas` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM04_R8_E1` — 4 edges, but only one artifact says it exists
- `Is the Community also notified when Lena asked only Grandma?` — 4 edges, but only one artifact says it exists
- `Manages media to be used in recipes, help requests, and help` — 4 edges, but only one artifact says it exists
- `As_Rating_L2_Class_v2` — 4 edges, but only one artifact says it exists
- `DELETE /consents/{consentId}` — 4 edges, but only one artifact says it exists
- `As_Wire_HRC_CA` — 4 edges, but only one artifact says it exists
- `Is the Help model's 'dish' the serving step?` — 4 edges, but only one artifact says it exists
- `As_Def_EM01_Con_Menu` — 4 edges, but only one artifact says it exists
- `Which spelling of the gram units is meant — Gram/Kilogram or Gramm/Kilogramm?` — 4 edges, but only one artifact says it exists
- `ingredient` — 4 edges, but only one artifact says it exists
- `Media → Cooking Assistance: Pictures` — 4 edges, but only one artifact says it exists
- `As_HRPicture_HR2` — 4 edges, but only one artifact says it exists
- `help provider` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM03_R7_E1` — 4 edges, but only one artifact says it exists
- `main image` — 4 edges, but only one artifact says it exists
- `As_ThanksContainsPictures_TH` — 4 edges, but only one artifact says it exists
- `Cook prepares Meal` — 4 edges, but only one artifact says it exists
- `As_CourseContainsDish_MP2` — 4 edges, but only one artifact says it exists
- `Help Meal plan` — 4 edges, but only one artifact says it exists
- `Grandma Avatar AI → Cooking Assistance: Help response` — 4 edges, but only one artifact says it exists
- `Thanks contains Picture` — 4 edges, but only one artifact says it exists
- `As_MealChooser_Class_v3` — 4 edges, but only one artifact says it exists
- `receives Help provided (payload Help provided)` — 4 edges, but only one artifact says it exists
- `As_HRPicture_G2` — 4 edges, but only one artifact says it exists
- `When and how is the Cook Assistance micro-UI built?` — 4 edges, but only one artifact says it exists
- `GET /recipes/{recipeId}/ingredients/{ingredientId}` — 4 edges, but only one artifact says it exists
- `Name` — 4 edges, but only one artifact says it exists
- `course contains dish` — 4 edges, but only one artifact says it exists
- `GET /recipes/{recipeId}/how-to-steps/{howToStepId}` — 4 edges, but only one artifact says it exists
- `As_CP_ItemPath_Contract` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM02_R5_E3` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM04_R9_E5` — 4 edges, but only one artifact says it exists
- `At least one Help must answer it` — 4 edges, but only one artifact says it exists
- `illustration` — 4 edges, but only one artifact says it exists
- `Help Request contains Picture` — 4 edges, but only one artifact says it exists
- `DELETE /recipes/{recipeId}/ingredients/{ingredientId}` — 4 edges, but only one artifact says it exists
- `stepId` — 4 edges, but only one artifact says it exists
- `GET /help-requests` — 4 edges, but only one artifact says it exists
- `Cook prepares Meal` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM03_R3_E1` — 4 edges, but only one artifact says it exists
- `selects` — 4 edges, but only one artifact says it exists
- `As_NutritionRequirementManagement_Class_v2` — 4 edges, but only one artifact says it exists
- `Help request Ingredient` — 4 edges, but only one artifact says it exists
- `Help Request contains picture` — 4 edges, but only one artifact says it exists
- `As_GoalMetric_v2` — 4 edges, but only one artifact says it exists
- `PATCH /help-requests/{helpRequestId}` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM03_R2_E3` — 4 edges, but only one artifact says it exists
- `PATCH /preparations/{preparationId}/how-to-steps/previous` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM03_R5_E2` — 4 edges, but only one artifact says it exists
- `Media → Sharing: Pictures` — 4 edges, but only one artifact says it exists
- `If both providers stay silent, should Lena be offered anything, e.g. sending the request again?` — 4 edges, but only one artifact says it exists
- `As_CourseContainsMeal_G2` — 4 edges, but only one artifact says it exists
- `GET /preparations/{preparationId}/how-to-steps/{stepId}` — 4 edges, but only one artifact says it exists
- `Course contains Meal` — 4 edges, but only one artifact says it exists
- `PUT /recipes/{recipeId}/meals` — 4 edges, but only one artifact says it exists
- `Same ingredientId as in request` — 4 edges, but only one artifact says it exists
- `receives Help requested (payload Help request)` — 4 edges, but only one artifact says it exists
- `GET /help-requests/{helpRequestId}` — 4 edges, but only one artifact says it exists
- `follows dietry plans` — 4 edges, but only one artifact says it exists
- `How are the governance issues settled: ADR0005 vs Micro-UIs, duplicate AP0005, AP0007 text?` — 4 edges, but only one artifact says it exists
- `As_Rating_L2_Class` — 4 edges, but only one artifact says it exists
- `course contains meal` — 4 edges, but only one artifact says it exists
- `PATCH /helps/{helpId}` — 4 edges, but only one artifact says it exists
- `Must the Chef's Menu respect the Occasion's dietary needs and budget?` — 4 edges, but only one artifact says it exists
- `url` — 4 edges, but only one artifact says it exists
- `DELETE /meal-plans/{mealPlanId}` — 4 edges, but only one artifact says it exists
- `As_Wire_HP_GA` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM04_R4_E1` — 4 edges, but only one artifact says it exists
- `GET /helps/{helpId}` — 4 edges, but only one artifact says it exists
- `DELETE /recipes/{recipeId}/how-to-steps/{howToStepId}` — 4 edges, but only one artifact says it exists
- `receives Help requested (payload Help request)` — 4 edges, but only one artifact says it exists
- `GET /thanks` — 4 edges, but only one artifact says it exists
- `PATCH /recipes/{recipeId}` — 4 edges, but only one artifact says it exists
- `Are notes shown only for the same step of the same recipe, or for any request about the same technique, e.g. any emulsion?` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM03_R1_E4` — 4 edges, but only one artifact says it exists
- `Follow cooks` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM04_R7_E1` — 4 edges, but only one artifact says it exists
- `As_GrandmaGrandpaAI_Class` — 4 edges, but only one artifact says it exists
- `Meal Preparation → Sharing: Help response` — 4 edges, but only one artifact says it exists
- `As_Wire_HP_CA` — 4 edges, but only one artifact says it exists
- `GET /cooks` — 4 edges, but only one artifact says it exists
- `consumes HelpRequested` — 4 edges, but only one artifact says it exists
- `As_FamousChefsPartner_Class_v2` — 4 edges, but only one artifact says it exists
- `Chef name` — 4 edges, but only one artifact says it exists
- `Help Catastrophe` — 4 edges, but only one artifact says it exists
- `Community` — 4 edges, but only one artifact says it exists
- `consent-text` — 4 edges, but only one artifact says it exists
- `subscription Tier` — 4 edges, but only one artifact says it exists
- `Recipe Catalog → Cooking Assistance: Recipe Ingredient` — 4 edges, but only one artifact says it exists
- `Cooking Assistance → Meal Preparation: Help response` — 4 edges, but only one artifact says it exists
- `As_FamousChefsPartner_Class` — 4 edges, but only one artifact says it exists
- `Cooks` — 4 edges, but only one artifact says it exists
- `PATCH /cooks/{cookId}` — 4 edges, but only one artifact says it exists
- `sends Help provided (payload help)` — 4 edges, but only one artifact says it exists
- `DELETE /helps/{helpId}` — 4 edges, but only one artifact says it exists
- `Must be the same as request type` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM01_R7_E6` — 4 edges, but only one artifact says it exists
- `As_GoalMetric_v3` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM03_R7_E2` — 4 edges, but only one artifact says it exists
- `PATCH /meal-plans/{mealPlanId}` — 4 edges, but only one artifact says it exists
- `receives Help provided (payload help)` — 4 edges, but only one artifact says it exists
- `only if consent is given for mentioning` — 4 edges, but only one artifact says it exists
- `GET /images` — 4 edges, but only one artifact says it exists
- `As_HPPayload_GA` — 4 edges, but only one artifact says it exists
- `different courses can have the same step when served in parallel` — 4 edges, but only one artifact says it exists
- `As_NutritionRequirementManagement_Class` — 4 edges, but only one artifact says it exists
- `Recipe Catalog → Cooking Assistance: Recipe Preparation step` — 4 edges, but only one artifact says it exists
- `Chef` — 4 edges, but only one artifact says it exists
- `Cook prepares Meal` — 4 edges, but only one artifact says it exists
- `Was the Cook Profile contract generated from a different canvas version?` — 4 edges, but only one artifact says it exists
- `see premium content` — 4 edges, but only one artifact says it exists
- `help requester` — 4 edges, but only one artifact says it exists
- `As_MapWording_Ex_EM01_R8_E5` — 4 edges, but only one artifact says it exists
- `convert to paid plan` — 4 edges, but only one artifact says it exists
- `'Larder' — the product, or the pantry?` — 4 edges, but only one artifact says it exists
- `sends Help provided (payload Help)` — 4 edges, but only one artifact says it exists
- `howTo Step` — 4 edges, but only one artifact says it exists
- `Is the recipe optional only for catastrophes — and for meal plans?` — 4 edges, but only one artifact says it exists
- `Recipe Catalog → Meal Planning: Recipe` — 4 edges, but only one artifact says it exists
- `rescues` — 4 edges, but only one artifact says it exists
- `Cook Profile → Consent Management: Consent` — 4 edges, but only one artifact says it exists
- `Consent Management → Sharing: Consent` — 4 edges, but only one artifact says it exists
- `As_ThanksContainsPicture_G2` — 4 edges, but only one artifact says it exists
- `Can identical example UUIDs be taken as evidence of identity?` — 12 artifacts mention it, nothing builds on it
- `Where do Chef, Dinner and Meal Planning help live in the glossary?` — 6 artifacts mention it, nothing builds on it
- `Photo book service` — 5 artifacts mention it, nothing builds on it
- `Remove the production credential from the async canvases?` — 5 artifacts mention it, nothing builds on it
- `Is the resource 'images' or 'media'?` — 5 artifacts mention it, nothing builds on it
- `Are 'Pictures' of the burnt meal and 'Pictures' of the finished meal one concept?` — 4 artifacts mention it, nothing builds on it
- `Who shares the Pictures with the Community — the Cook or the helper?` — 4 artifacts mention it, nothing builds on it
- `Where did 'belongs 1 Meal' and 'contains Picture 0..10' go?` — 4 artifacts mention it, nothing builds on it
- `Which name does the event on the Cooking Assistance → Grandma Avatar border carry: 'Help request created' or 'Help requested'?` — 4 artifacts mention it, nothing builds on it
- `Is a 'premium' cook the 'paying member' the goal counts?` — 4 artifacts mention it, nothing builds on it
- `Where are the preparation states on the Meal preparation aggregate?` — 3 artifacts mention it, nothing builds on it
- `Are the template fields still to be filled in?` — 3 artifacts mention it, nothing builds on it
- `Where are the states and the disagreements?` — 3 artifacts mention it, nothing builds on it
- `Are the name / givenName examples swapped?` — 3 artifacts mention it, nothing builds on it
- `Which aggregates carry the states on board v2?` — 3 artifacts mention it, nothing builds on it
- `Can we calculate the ingredients based on servings for the occasion?` — 3 artifacts mention it, nothing builds on it
- `Are Ingredient Substitute, Preparation Step Explanation, Steps to Mitigate Catastrophe and Menu proposal kinds of request, or contents of a help?` — 3 artifacts mention it, nothing builds on it
- `Is the answer called 'Help' or 'Help response'?` — 3 artifacts mention it, nothing builds on it
- `Is 'Help provided' triggered by 'Provide help' or 'Request help'?` — 3 artifacts mention it, nothing builds on it
- `What do the small ▸ marks above Member management and Planner mean?` — 3 artifacts mention it, nothing builds on it
- `Where do Consent and Notification come from?` — 3 artifacts mention it, nothing builds on it
- `Is 'Prepare meal' one interaction, or a placeholder for several commands?` — 3 artifacts mention it, nothing builds on it


---

A graph shows what the artifacts *said*. It has no opinion on whether they were right, and a densely connected node is popular, not important.
