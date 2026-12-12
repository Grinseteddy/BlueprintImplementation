ADR0013

# Authorization: scopes, resource checks, actor invariants

### Adopted 2026-10-31

### Annegret Junker, Architect

## Decision
**We will check scopes (`help:read`, `help:write`) at the inbound adapter, resource rules in the application service (only the requester cancels, accepts or rejects; the caller's provider type must be asked; a chef's help is visible to the requester only), and actor rules as domain invariants (INV-36: a cook never answers their own request). Roles `cook`, `chef` and `community` and the premium flag come from token claims (premium source revisited in L1). Access is denied by default.**

## Context
AP0008 requires fine-grained access. The board names Cook, Chef, Community and Grandma Avatar as actors.

## Options considered

### Scopes + application checks + invariants

each rule lives where its data is

### External policy engine (OPA)

extra runtime for a small rule set

## Consequences

- 403 for a known resource the caller may not act on; 404 for an unknown id *(narrowed by SEC-26: a caller who may not read a help request gets 404, see Addition 2026-12-11)*
- Step 14 tests each rule with an abuse case

## Principles
AP0008 (honors)

## Quality scenarios
QS-12, QS-13

## Addition (step 8, increment 2, 2026-11-09, decided by the user)
- **"The caller's provider type must be asked" is enforced in the aggregate** (`ProviderNotAsked`, INV-01), not in the application service: it depends on the request's state, and the aggregate holds it. The application service checks that the caller may answer as that provider type, before the request is loaded.

## Addition (step 5 revision from the readiness gate of increment 4, 2026-11-27, decided by the user — SEC-18)

- **A help request is read only by its requester and by the providers it asks**: the Cook who asked; a Community member (role `community`) when the request asks the Community; a Chef only for a request addressed to them. Any other reader gets 404 NOT_FOUND, so a request's existence does not leak.
- **The lists are filtered the same way**: `listHelpRequests`, `listHelps` and `listHelpsOfHelpRequest` return only what the reader may read; a request's helps follow the request. *(2026-12-10, independent review of increment 4, M-1, decided by the user:)* the notes of a Cook's earlier requests shown on a request (`previousNotes`, INV-07, INV-15, INV-24) come only from earlier requests the reader may read; the requester sees all of them.
- **Why:** reads without an actor (SEC-18, deferred since increment 1, widened by increments 2 and 3) let every `help:read` holder, chefs included, read every Cook's requests with their texts, notes and catastrophe pictures — personal data by nature.
- Built test-first in increment 4 (query side and inbound adapters); the Grandma Avatar reads nothing over REST.

## Addition (step 5 revision from the security review of increment 4, 2026-12-11, decided by the user — SEC-26)

- **A write on a request the caller may not read answers 404 NOT_FOUND**, like a read and like an unknown id: provide help, cancel, accept and reject check that the caller may read the request (the SEC-18 rule above) when they load it — after the role check, which needs no request (provide help, Addition 2026-11-09), and before the resource rules. So a write no longer confirms that a request exists, nor that it is final.
- **This replaces, for callers who may not read the request, the earlier consequence "403 for a known resource the caller may not act on".** A caller who may read the request but may not act on it keeps the 403 (NOT_REQUESTER, PROVIDER_NOT_ASKED, OWN_REQUEST) and the 409 (INVALID_STATE) answers.
- **A write refused this way is still a security event** (SEC-06; security re-test SEC-27, decided by the user 2026-12-11): the service logs one WARN `Refused: 404 NOT_READABLE`, with no id and no text in the message (the help request id, UUID form only, comes from the log pattern as on every 403 line, ADR0020); the answer stays the 404 of an unknown id, which logs nothing.
- **Why:** SEC-26 (OWASP API1, low): writes answered 403 PROVIDER_NOT_ASKED / NOT_REQUESTER or 409 INVALID_STATE where reads answered 404, so an id that leaked confirmed a request's existence and finality. The read rule lives in the application layer for writes (the loaded request) and in SQL for reads (`READABLE_BY_READER`); both state the same rule.
