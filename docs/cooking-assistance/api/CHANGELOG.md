# Cook Assistance API — changelog

## OpenAPI 1.0.27 and AsyncAPI 1.0.22 — 2026-12-17 (step 4 r39, later-run backlog #9)

| Change | Why |
|---|---|
| `ingredientName` (request and read model; AsyncAPI HelpRequestCreated) and `SubstituteIngredient.name` (both specs): the INV-40 non-blank pattern of 1.0.26 | INV-11, INV-12 (step 3 r40): a blank name was the domain's 422 (MISSING_FIELD, VALIDATION_FAILED) after the contract had passed it; now 400 VALIDATION_FAILED, as every other text (user, 2026-12-17) |
| `createHelpRequest` names 422 MISSING_FIELD (blank substitute requirements); `provideHelp` names 422 VALIDATION_FAILED (an amount finer than 3 decimals); `rejectHelp` names 422 MISSING_FIELD (a blank note) | error contract gaps 2 and 3 (reviews of increments 1 and 2, A-3): codes the service answered that the operations did not list |
| `Problem.code`: VALIDATION_FAILED is 400 for a body that breaks the schema and 422 for a domain rule the schema cannot express; ERROR is listed (a status the error map has no entry for) | gaps 1 and 3 (drift 10 of increment 0): one code under two statuses, now said; the container's fallback code was unlisted |
| Errors the service or its container answer without a handler of their own: one table — 406 NOT_ACCEPTABLE "The requested media type is not offered", 413 PAYLOAD_TOO_LARGE, 503 SERVICE_UNAVAILABLE, other 5xx INTERNAL_ERROR, any other status ERROR "The request could not be handled"; sentence titles, no reason phrases; a container 405 carries `Allow` from the spec (ADR0019 addition) | gaps 4–6 (P1–P3, Tomcat `Allow`, transport titles): the container answered reason phrases, CONTENT_TOO_LARGE and INTERNAL_ERROR for a 503 |
| `version` header accepts 1.0.27 (OpenAPI) | |

Narrower for a client sending a blank name: `request-property-pattern-added` is an oasdiff error for `provideHelp` and Grandma's `consumeGrandmaHelpProvided`; the QS-15 exception (ADR0014 addition) names both lines in `tools/contract/oasdiff-err-ignore.txt`. The `createHelpRequest` change is a warning (allOf).

## OpenAPI 1.0.26 and AsyncAPI 1.0.21 — 2026-12-16 (step 4 r38, later-run backlog #6)

| Change | Why |
|---|---|
| Every non-blank text (both specs; the request's `title` and `description`, the answers' texts, the Occasion's name, dietary needs and tastes): `pattern: '[\s\S]*[^\t\n\x0B\f\r \x85\u00A0\u1680\u2000-\u200D\u2028\u2029\u202F\u205F\u2060\u3000\uFEFF][\s\S]*'` instead of `[\s\S]*\S[\s\S]*` — at least one character that is neither a Unicode space (NBSP, U+202F, U+2007, U+3000 and the like, tab and line breaks included) nor invisible (zero-width space, non-joiner, joiner, word joiner, BOM). Written without `\s`, which JDK, ECMA-262 and Python regexes read differently | INV-40 (step 3 r39, security review O-1 and O-8): a text of only NBSP or zero-width characters counted as given, and the JDK's `\S` let em and ideographic spaces through the contract that the service then refused with 422 instead of 400 (user, 2026-12-15) |
| `version` header accepts 1.0.26 (OpenAPI) | |

Narrower for a client sending such texts. oasdiff reports a changed pattern as a warning only, so `tools/contract/oasdiff-err-ignore.txt` is empty again (the servings lines of 1.0.25 match nothing on main).

## OpenAPI 1.0.25 and AsyncAPI 1.0.20 — 2026-12-15 (step 4 r37, later-run backlog #5)

| Change | Why |
|---|---|
| `Occasion.name` and `Occasion.tastes` (when given) and each `Occasion.dietaryNeeds` item (both specs): the non-blank pattern `[\s\S]*\S[\s\S]*`, as the request and answer texts | INV-40 extended (step 3 r38, security review O-9): a blank occasion name, dietary need or tastes told the Chef nothing (user, 2026-12-15). The name stays optional |
| `Occasion.guests` and `MenuProposal.servings` (both specs): `maximum: 100` | INV-27 / INV-32 (step 3 r38, security review O-10): bounded by int32 only (user, 2026-12-15) |
| `createHelpRequest`: a cook who is also a chef never asks themself for a menu — 403 OWN_REQUEST (INV-36); `provideHelp`: 409 INVALID_STATE while the chef's menu waits for the cook's decision (INV-34); the OWN_REQUEST title names both | step 3 r38: a request to oneself could only time out (review Q-5, A-16d); a second Menu before a rejection left two pending (O-12) (user, 2026-12-15) |
| `version` header accepts 1.0.25 (OpenAPI) | |

Narrower for a client sending a blank occasion text, more than 100 guests or servings, or a second menu: breaking for oasdiff where it reports an error; the QS-15 exception (ADR0014 addition) names each line in `tools/contract/oasdiff-err-ignore.txt`, which replaces the INV-40 lines of step 4 r28 (on main since increment 4, they match nothing).

## OpenAPI 1.0.24 — 2026-12-14 (step 4 r36, later-run backlog #2)

| Change | Why |
|---|---|
| `rejectHelp` and `Rejection.nextChef`: passing a menu request on to another chef is planned (INV-30) and answered with 501 NOT_IMPLEMENTED until a Chef directory exists | O-15 (security review of increment 4): the spec promised passing the request on while the service answers 501; INV-30 waits for a Chef directory (user, 2026-12-14). Description only, not breaking |
| `version` header accepts 1.0.24 (OpenAPI) | |

## OpenAPI 1.0.23 and AsyncAPI 1.0.19 — 2026-12-11 (step 4 r35, from step 14 of increment 4)

| Change | Why |
|---|---|
| `Occasion.budget` (both specs): `maximum: 100000`; the description names the 2-decimal scale, refused by the service with 422 VALIDATION_FAILED | SEC-25 (INV-27 r36): an unbounded budget was stored (1e400) and its HelpRequestCreated dead-lettered as "Infinity", so the Chef was never told. No `multipleOf`: the runtime validator (networknt 1.5.9) turns a huge number into Infinity there and answers 500 (user, 2026-12-11). Narrower for a client sending a budget above 100,000 (oasdiff: a warning on `createHelpRequest`; the published HelpRequestCreated only narrows what consumers receive) — the QS-15 gate passes without an ignore line |
| `provideHelp`, `cancelHelpRequest`, `acceptHelp`, `rejectHelp`, `ForbiddenResponse`, `NotFoundResponse`: a caller who may not read the request gets 404 NOT_FOUND; 403 and 409 only for callers who may read it, except the 403 answered before any request is loaded: NOT_AUTHORIZED (provide help, a missing role) and INSUFFICIENT_SCOPE (a missing scope) (security re-test O-19 and its reverse check). `createHelpRequest` names the 422 VALIDATION_FAILED (INV-27) for a budget with more than 2 decimals | SEC-26 (ADR0013 addition 2026-12-11) and SEC-25; reverse check after the rework (user, 2026-12-11). Description only |
| `version` header accepts 1.0.23 (OpenAPI) | |

## OpenAPI 1.0.22 and AsyncAPI 1.0.18 — 2026-12-10 (step 4 r34, from step 13 of increment 4)

| Change | Why |
|---|---|
| `reviewOf` (OpenAPI request and response, AsyncAPI `HelpRequestCreatedPayload`): the description says it is an https link of at most 2048 characters, refused with 422 `INVALID_PICTURE_LINK` like a picture link | INV-33 (step 3 r34, independent review M-2): the service already refused a non-https link; no document said so. Description only, no schema change — not breaking (user, 2026-12-10) |
| AsyncAPI `HelpRejectedPayload` and its `askedProviders`: when the rejection leaves no time before the Occasion, nobody is asked again and the sides are shown as they were; `HelpRequestCancelled` (NO_TIME_LEFT) follows | INV-35, independent review m-7: the event carried a Chef asked again with a deadline already past (user, 2026-12-10). Description only |
| OpenAPI `rejectHelp` and AsyncAPI `HelpRejected` (channel, message summary, `helpRequest`) name the INV-35 exception; OpenAPI `HelpRequest.previousNotes`: only notes of earlier requests the reader may read (SEC-18) | reverse check after the rework of the independent review of increment 4 (M-1, m-7, R-1; user, 2026-12-10). Description only |
| `version` header accepts 1.0.22 (OpenAPI) | |

## OpenAPI 1.0.21 and AsyncAPI 1.0.17 — 2026-12-09 (step 4 r33, from step 12 of increment 4)

| Change | Why |
|---|---|
| OpenAPI: `HelpRequestCreateRequest` gets the example `mealPlan` (premium Lena asks chef Marco for a Menu for her mother-in-law's visit, Occasion Saturday 2026-11-14 19:00, 4 guests, vegetarian); `HelpCreateRequest` gets `menu` (chef Marco: pumpkin soup, mushroom risotto, tiramisu) | the example-based contract check creates and answers what the spec documents; no example carried a meal-plan request or a Menu. The request asks chef Marco, so his answer fits it. Additive |
| AsyncAPI: `helpRequestCreated` gets `mealPlan` (chef, Occasion, Marco asked by name with his 48 h deadline), `helpProvided` gets `marcoProposesMenu`, `helpRequestCancelled` gets `noTimeLeft` (reason `NO_TIME_LEFT`, INV-35) | the schema check validates every example; none carried a chef, an Occasion, a Menu or a cancellation reason. Additive |
| `version` header accepts 1.0.21 (OpenAPI) | |

## OpenAPI 1.0.20 and AsyncAPI 1.0.16 — 2026-11-27 (step 4 r28, readiness gate of increment 4)

| Change | Why |
|---|---|
| `pattern: '[\s\S]*\S[\s\S]*'` (at least one non-blank character; written so that a full match — Bean Validation's `@Pattern` in the generated models — and a JSON Schema search mean the same) on the request's `title` and `description` and on the answers' `answerTitle`, `PreparationStepExplanation.description`, `CatastropheMitigation.explanation`, `MenuProposal.note` — in both specs (AsyncAPI: `HelpRequestCreatedPayload`, `HelpProvidedPayload`, `GrandmaHelpProvidedPayload` and the answer schemas) | INV-40 (step 3 r31, from the security review of increment 3, O-1): whitespace-only texts were accepted. Narrower — breaking for a client sending blank texts; released under ADR0014's exception with named, path-scoped lines in `tools/contract/oasdiff-err-ignore.txt` (user, 2026-11-27) |
| `NOT_PREMIUM` names the token claim `premium: true`; `CHEF_UNAVAILABLE` marked planned | INV-28 (L1, ADR0012 addition); INV-30 out of increment 4 (step 3 r32) |
| `HelpRequestCancelledPayload.reason` (optional): `COOK`, `NO_TIME_LEFT`; the payload's description no longer says the requester cancelled | INV-35 (step 3 r27): a rejection that leaves no time before 24 h before the Occasion cancels the request; consumers (Notification) tell the Cook why |
| `version` header accepts 1.0.20 (OpenAPI) | |

## OpenAPI 1.0.19 and AsyncAPI 1.0.15 — 2026-11-26 (step 4 r27, from step 14 of increment 3)

| Change | Why |
|---|---|
| `Pictures.items` (OpenAPI; the request's pictures and every answer's images) and the AsyncAPI link lists `HelpRequestCreatedPayload.pictures`, `PreparationStepExplanation.images`, `CatastropheMitigation.images` get `maxLength: 2048` | SEC-24 (INV-38 r26): an unbounded link let ten 100,000-character links make a 1 MB request, a 1 MB published event and multi-megabyte list pages. Narrower — breaking for a client sending longer links; released under ADR0014's security-fix exception with named, path-scoped lines in `tools/contract/oasdiff-err-ignore.txt` |
| `version` header accepts 1.0.19 (OpenAPI) | |

## OpenAPI 1.0.18 and AsyncAPI 1.0.14 — 2026-11-17 (step 4 r26, from step 12 of increment 3)

| Change | Why |
|---|---|
| OpenAPI: `HelpRequestCreateRequest` gets the example `catastrophe` (burnt roast chicken, two https photos, Community and Grandma); `HelpCreateRequest` gets `catastropheMitigation` (Jonas from the Community: cut off the burnt part, make a fresh sauce) | the example-based contract check creates and answers what the spec documents; no example carried a catastrophe or a mitigation. The request asks the Community, so the Community's answer fits it. Additive |
| AsyncAPI: `helpRequestCreated` gets `burntChicken` (pictures, both providers with their deadlines), `helpProvided` gets `grandmaMitigates`, `grandmaHelpProvided` gets `grandmaMitigatesCatastrophe` | the receive operation's contract test accepts every example, and the schema check validates every example; none carried pictures or a mitigation. Additive |
| `version` header accepts 1.0.18 (OpenAPI) | |

## OpenAPI 1.0.17 — 2026-11-16 (step 4 r25, from step 11 of increment 3)

| Change | Why |
|---|---|
| `HelpRequest.previousNotes` description names INV-24: earlier catastrophe requests about the same recipe, none without a recipe | step 3 r21 decided the rule; the description still called it planned. Description only |
| `version` header accepts 1.0.17 | |

## AsyncAPI 1.0.13 — 2026-11-16 (step 4 r24, from step 10 of increment 3)

| Change | Why |
|---|---|
| `HelpRequestCreatedPayload.pictures` items get `pattern: '^https://'`; the description says "https links only" | INV-38, SEC-07: the OpenAPI `Pictures` and the AsyncAPI `CatastropheMitigation.images` already allow https links only; the published event did not promise it. The producer's output only narrows (the domain refuses other links) — not breaking for consumers |
| The decided exceptions in `tools/contract/oasdiff-err-ignore.txt` (SEC-20, AsyncAPI 1.0.12) are removed | ADR0014 addition: removed with the next spec change; main carries the bound since PR #9 |

## OpenAPI 1.0.16 and AsyncAPI 1.0.12 — 2026-11-12 (step 4 r23, from step 14 of increment 2)

| Change | Why |
|---|---|
| `SubstituteIngredient.value` gets `maximum: 10000`; its description adds "at most 10,000, with at most 3 decimal places" | SEC-20, SEC-21, SEC-22: an unbounded amount (`1e1500`) broke every later read of its request; amounts above `Double.MAX` broke the published event. Narrower — breaking for a client that sent larger amounts; no external client yet (ADR0014 addition) |
| `version` header accepts 1.0.16 (OpenAPI) | |

## AsyncAPI 1.0.11 — 2026-11-11 (step 4 r22, from step 12 of increment 2)

| Change | Why |
|---|---|
| `grandmaHelpProvided` gets a second example, `grandmaProposesSubstitutes` (yogurt, quark or sour cream for the crème fraîche) | the receive operation's contract test accepts every example; until now no example carried substitutes. Additive |

## OpenAPI 1.0.15 — 2026-11-11 (step 4 r22, from step 12 of increment 2)

| Change | Why |
|---|---|
| `HelpRequestCreateRequest` gets the example `ingredientSubstitute` (Lena asks the Community and Grandma); `HelpCreateRequest` gets `substitutes` (Jonas proposes 200 g quark, or a mix of mascarpone and yogurt) — the two fit: Jonas answers that request | the example-based contract check replays request examples; none was an ingredient request or a substitutes answer. Additive |
| `version` header accepts 1.0.15 | |

## AsyncAPI 1.0.10 — 2026-11-09 (step 4 r21, from step 11 of increment 2)

| Change | Why |
|---|---|
| `HelpRequestCreated` carries `ingredientName` for an ingredient request | step 3 r15: the name the client sends. Optional, as the other type-dependent fields |

## OpenAPI 1.0.14 — 2026-11-09 (step 4 r21, from step 11 of increment 2)

| Change | Why |
|---|---|
| A request of type `INGREDIENT_SUBSTITUTE` requires `ingredientName` (read and create); other types may not send it | decided by the user (step 3 r15): notes carry over to an ingredient of the same name, and the service has no name otherwise. Stricter, but this type was never released |
| `previousNotes`: also the notes of the requester's earlier requests about an ingredient of the same name, in any recipe | INV-15, R5.E3 |
| `version` header accepts 1.0.14 | |

## AsyncAPI 1.0.9 — 2026-11-09 (step 4 r20, from step 9 of increment 2)

| Change | Why |
|---|---|
| `consumeGrandmaHelpProvided`: an answer repeating a substitute the cook rejected earlier on this request is acknowledged and ignored, never dead-lettered | decided by the user: a repeat is a normal event, not a broken message. Description only; no schema change |

## OpenAPI 1.0.13 — 2026-11-08 (step 4 r19, from the test list of increment 2, S2)

| Change | Why |
|---|---|
| A request of type `INGREDIENT_SUBSTITUTE` requires `substituteRequirements` | INV-11: one ingredient "with its substitute requirements". Stricter, but the operation answers 501 for this type so far, so no caller breaks |
| `version` header accepts 1.0.13 | |

## AsyncAPI 1.0.8 — 2026-11-08 (step 4 r18, from the readiness gate of increment 2, Q-D1)

| Change | Why |
|---|---|
| `HelpRequestTimedOut.occurredAt` is the moment the time-out was detected | decided by the user (D-2, Q-D1): the event records when the system found the time-out. The description said "when the last deadline passed"; the service has always sent the detection time. Clarification, no shape change |

## OpenAPI 1.0.12 — 2026-11-08 (step 4 r17, from the security review of increment 1, SEC-14)

| Change | Why |
|---|---|
| `HelpRequest.previousNotes` is limited to the 10 most recent notes, oldest first (`maxItems: 10`) | a list page repeated the whole note history of each step, growing without limit (OWASP API4). Narrows what a response can hold; the items are unchanged |
| `version` header accepts 1.0.12 | |

## OpenAPI 1.0.11 — 2026-11-08 (step 4 r16, from the reverse check of the rework, step 13 of increment 1)

| Change | Why |
|---|---|
| `cancelHelpRequest` and `Cancellation.note` state that a blank note counts as no note | INV-08 (step 3 r8, inspection D-3). Clarification, no shape change |
| `acceptHelp` states that a help already rejected cannot be accepted (409 INVALID_STATE) | INV-39 was built and tested but missing from the description. Clarification |
| `version` header accepts 1.0.11 | |

## AsyncAPI 1.0.7 — 2026-11-08 (step 4 r15, from the reverse check of the rework, step 13 of increment 1)

| Change | Why |
|---|---|
| `consumeGrandmaHelpProvided` states that a late answer is acknowledged and ignored, never dead-lettered | Q-A2, ADR0015 addition of 2026-11-08: "the same rules as REST" did not say what happens to a refused message. Clarification, no shape change |

## AsyncAPI 1.0.6 — 2026-11-07 (step 4 r14, from the Fagan inspection of increment 1, A-1)

| Change | Why |
|---|---|
| `MessageHeader` gains the optional `traceparent` (W3C Trace Context, `00-<trace id>-<span id>-<flags>`) | ADR0020: the trace id travels with AMQP messages; the inspection (A-1) found only `correlationId` on published messages. Optional, so additive: absent when the command ran without a trace |

## OpenAPI 1.0.10 — 2026-11-06 (step 4 r13, from the reverse check of increment 1, step 13)

| Change | Why |
|---|---|
| `HelpRequest.previousNotes` describes the same step of the same recipe; notes about the same dish are marked planned | the description said "recipe step or dish"; INV-07 (red card Q1) and the ADR0016 addition decide the same step of the same recipe. Clarification, no shape change |
| `Problem.code` marks `FIELD_NOT_ALLOWED` as planned | nothing in increment 1 produces it; it belongs to kinds of help with fields of their own. Clarification |
| `version` header accepts 1.0.10 | |

## OpenAPI 1.0.9 — 2026-11-05 (step 4 r12, from step 12 of increment 1)

| Change | Why |
|---|---|
| `CancellationRequest` gains the example `withNote`, `RejectionRequest` the example `warmWater`; `version` header accepts 1.0.9 | the example-based contract check and Schemathesis need request examples for cancelHelpRequest and rejectHelp. Additive: no shape changes |
| `Problem.instance` is a `uri-reference` (was `uri`) | Schemathesis: the service answers a relative `instance` as RFC 9457 allows; the spec required an absolute URI. Correction of the documented format, no change in what the service sends |
| `createHelpRequest`, `provideHelp` and `rejectHelp` declare 501 `NotImplementedResponse` | Schemathesis: the variants later increments build (other request types and answer kinds, `nextChef`) answer 501, which was undeclared. Additive |
| Every operation declares 503 `ServiceNotAvailableResponse`; its 500 now points to `UnexpectedErrorResponse` (it pointed to `ServiceNotAvailableResponse`); `SERVICE_UNAVAILABLE` named in `Problem.code` | QS-05 (step 12, DatabaseOutageIT): without the database the service answers 503; the spec had no 503 and labelled 500 "Service unavailable". Additive for 503; 500 keeps the Problem schema |

## OpenAPI 1.0.8 — 2026-11-04 (step 4 r11, from step 11 of increment 1, later question L6)

| Change | Why |
|---|---|
| `listHelpRequests`, `listHelpsOfHelpRequest` and `listHelps` state their order: oldest first, in creation order, no item repeated on a later page; `cursor` states that a cursor the API did not issue answers 400; `version` header accepts 1.0.8 | keyset paging needs a stated order (L6, decided by the user 2026-11-04). Clarification: no request or response shape changes |

## AsyncAPI 1.0.5 — 2026-11-02 (step 4 r10, from the skeleton review of increment 0)

| Change | Why |
|---|---|
| `GrandmaMessageHeader` declares `type: object` at its top level | Spectral `asyncapi-3-headers-schema-type-object` (1 error) once Spectral ran in `./mvnw verify` (ADR0018). No change in the headers accepted: both `allOf` parts already required an object |

## OpenAPI 1.0.7 — 2026-11-01 (step 4 r9, from step 14 of increment 0)

| Change | Why |
|---|---|
| `PAYLOAD_TOO_LARGE` named in the `Problem.code` description (413 for a request body over 1 MB, ADR0019); `version` header accepts 1.0.7 | security review SEC-01: a 3 MB body was accepted. Additive |

## AsyncAPI 1.0.4 — 2026-11-01 (step 4 r8, from step 14 of increment 0)

| Change | Why |
|---|---|
| `images` of PreparationStepExplanation and CatastropheMitigation must match `^https://` | security review SEC-07: non-https picture links from the Grandma Avatar were stored and republished. Narrowing, aligned with OpenAPI 1.0.6 |

## OpenAPI 1.0.6 — 2026-11-01 (step 4 r8, from step 14 of increment 0)

| Change | Why |
|---|---|
| `Pictures` items must match `^https://`; `INVALID_PICTURE_LINK` named in the `Problem.code` description (422, INV-38); `version` header accepts 1.0.6 | security review SEC-07: `javascript:`, `file:` and metadata URLs were stored and republished as picture links. Narrowing: such links were never meant to be valid |

Note (2026-11-02, reverse check of step 14): over REST the `Pictures` pattern answers first, so a client sees 400 `VALIDATION_FAILED`; `INVALID_PICTURE_LINK` (422) is the domain's code and shows where the schema does not run first (Grandma's messages end as dead letters).

## AsyncAPI 1.0.3 — 2026-11-01 (step 4 r7, from step 14 of increment 0)

| Change | Why |
|---|---|
| `GrandmaHelpProvided` headers use the new `GrandmaMessageHeader`: `MessageHeader` with `source` fixed to `grandma-avatar` | security review SEC-08: a message from another source was processed. Narrowing for producers other than the Grandma Avatar, who never had the right to send it |

## OpenAPI 1.0.5 — 2026-11-01 (step 4 r6, from step 13 of increment 0)

| Change | Why |
|---|---|
| `NOT_ACCEPTABLE` named in the `Problem.code` description (406 when the client accepts no media type the operation produces); `version` header accepts 1.0.5 | Fagan D-02: every Problem carries a code, also for errors the framework raises. Additive, non-breaking |

## OpenAPI 1.0.4 — 2026-11-01 (step 4 r5, from step 12 of increment 0)

| Change | Why |
|---|---|
| Request-body examples for createHelpRequest (`preparationStep`) and provideHelp (`preparationStepExplanation`); examples on the `helpRequestId` and `helpId` path parameters; `version` header accepts 1.0.4 | the example-based contract check (and later Schemathesis) had no test data |

## OpenAPI 1.0.3 — 2026-10-31 (step 4 r4, from step 9 of increment 0)

| Change | Why |
|---|---|
| Global security requires `help:read` only (was `help:read` and `help:write` in one requirement); write operations keep their `help:write` override; `version` header accepts 1.0.3 | one requirement listing both scopes means both are needed for every read; the intent is read → help:read, write → help:write. Relaxing, non-breaking |

## 1.0.2 — 2026-10-31 (step 4 r3, from step 9 of increment 0)

Wire format unchanged.

| Spec | Change | Why |
|---|---|---|
| OpenAPI | `required: true` on the create-help-request, create-help and rejection request bodies; `version` header accepts 1.0.2 | an empty body was spec-valid; the generator emitted `@RequestBody(required = false)` |
| AsyncAPI | `asyncapi: 3.0.0` (was 3.1.0); the document uses no 3.1 feature and validates as 3.0.0 | Modelina 5.10.1 supports AsyncAPI up to 3.0.0 and generated nothing from 3.1.0 |
| AsyncAPI | `title` on the 10 inline const/enum schemas (`*AnswerType`, `*Status`) | Modelina named them `AnonymousSchema_N` |

## 1.0.1 — 2026-10-31 (step 4 r1, from step 9 of increment 0)

Wire format unchanged; no breaking change.

### OpenAPI

| Change | Why |
|---|---|
| Inline link responses named `HelpRequestLink` and `HelpLink` (component schemas) | generators invented `CreateHelpRequest201Response` / `ProvideHelp201Response` |
| Schema violations, including the type-dependent `HelpRequestInvariants`, a chef outside a menu request and more than 10 pictures or images, answer 400 VALIDATION_FAILED; the 422 lists keep only the rules that depend on state | the descriptions promised 422 for rules the schema already rejects with 400 |
| Problem codes added: CONCURRENT_UPDATE (409), NOT_AUTHORIZED, INSUFFICIENT_SCOPE (403), UNAUTHENTICATED (401), NOT_FOUND (404), METHOD_NOT_ALLOWED (405), UNSUPPORTED_MEDIA_TYPE (415), INTERNAL_ERROR (500), NOT_IMPLEMENTED (501) | errors the adapter produces are named |
| `version` header accepts `1.0.0` and `1.0.1`, default `1.0.1` | additive |

### AsyncAPI (1.0.1, step 4 r2)

| Change | Why |
|---|---|
| The 12 channel and operation `bindings` reference the binding components directly (`bindings: $ref`), not under an extra `amqp:` key | the AsyncAPI parser (CLI 6.2.1) rejected the document with 17 errors; Spectral had not caught it |

## 1.0.0 — revision 2026-10-31 (step 4, before any consumer)

v1.0.0 had no consumers, so it was revised in place. Sources: `SamplesDddMeetAi/Chapter12/{OpenAPIs,AsyncAPIs}/ClaudeFable51/`. Proposals: `spec-review.md`.

### OpenAPI

| Change | Proposal | Breaking vs the original draft |
|---|---|---|
| Added `POST /help-requests/{id}/cancellation` (optional note) | P1 | — |
| Added `POST …/helps/{helpId}/acceptance` | P1 | — |
| Added `POST …/helps/{helpId}/rejection` (note, optional nextChef) | P1 | — |
| Removed `DELETE /help-requests/{id}` | P1 | yes |
| Removed `PATCH /help-requests/{id}`, `PATCH /helps/{id}`, `DELETE /helps/{id}` | P3 | yes |
| Helps nested under their request: `POST`/`GET /help-requests/{id}/helps[/{helpId}]`; `POST /helps` removed; `GET /helps` kept as a provider query | P4 | yes |
| Status `OPEN, ANSWERED, CLOSED, CANCELLED` (open enum) | P5 | — |
| Added `askedProviders` (deadline and state per provider), `suggestedProviders`, `notes`, `previousNotes`, `acceptedHelpLink`, `helpsLink`; `Help.isAccepted`, `rejectionNote`, `helpRequestLink` | P5 | — |
| `ingredients[]` → `ingredient` + `substituteRequirements` | P6 | yes |
| Request `pictures` (≤ 10, catastrophe only) | P6 | — |
| Answer images ≤ 10, also on catastrophe answers | P6 | — |
| A substitute can be a mix: `substituteIngredients[1..10]` | INV-12 | yes |
| "A cook never answers their own request" (403 OWN_REQUEST) | P7 | — |
| Menu fields `chef`, `occasion`, `reviewOf` with type invariants; CHEF only for MENU_PROPOSAL and then alone | P9 | — |
| Errors as `application/problem+json` with domain `code`; 409 INVALID_STATE, 422 rule violations | P11 | yes |
| `limit` / `cursor` paging; list responses are pages `{items, nextCursor}` | P12 | yes (list shape) |
| Tolerant-reader note; link response carries `helpRequestId` plus an OpenAPI `link` | P13 | — |

### AsyncAPI

| Change | Proposal | Breaking vs the original draft |
|---|---|---|
| Added `HelpAccepted`, `HelpRejected`, `HelpRequestCancelled`, `HelpRequestTimedOut` on `cooking-assistance.help.{accepted,rejected}` and `cooking-assistance.help-request.{cancelled,timed-out}` | P2 | — |
| Consumes the Grandma Avatar's answers from queue `cooking-assistance.grandma-help-provided`, bound to exchange `grandma-avatar`, key `grandma-avatar.help.provided`. Replaces the loop on its own `HelpProvided` | P10 | yes |
| `Answer` uses the OpenAPI shape (`oneOf` + discriminator `answerType`) | P8 | yes |
| Payloads aligned with the OpenAPI spec: `askedProviders`, `ingredient`, `pictures`, menu fields, `occurredAt`, open enums | P5, P6, P9 | yes |
| Descriptions on every property, examples on every message, tolerant-reader note | P13 | — |
| Lengths aligned (description 5000, name 200) | P14 | — |
| AMQP dotted routing keys: documented lint exclusion in `rulesets/asyncapi.spectral.yaml` | P13 | — |
