ADR0012

# JWT resource server and per-module broker user

### Adopted 2026-10-31

### Annegret Junker, Architect

## Decision
**We will validate OAuth 2.0 bearer JWTs in the module (issuer `https://larder.org`, audience `cooking-assistance`, keys from JWKS, 60 s clock skew), connect to RabbitMQ with the module's own user limited to writing the `cooking-assistance` exchange and reading its own queues, and hand the identity to the application as an `Actor` value (id, roles, premium).**

## Context
Callers are cooks, chefs and community members through the AppShell (ADR0005), plus the Grandma Avatar through the broker. The OpenAPI and AsyncAPI security schemes (step 4) match this decision.

## Options considered

### Service validates JWTs

defense in depth; no trusted header

### Gateway validates, module trusts a header

one place to validate, but a forged header bypasses it

## Consequences

- No framework security type reaches the domain
- Broker credentials come from the environment

## Principles
AP0008 (honors)

## Quality scenarios
QS-12, QS-13

## Addition (step 5 revision from step 14, increment 0, 2026-11-01, decided by the user)

- **Every token expires.** A token without `exp` is refused (security review SEC-03).
- **The module declares what it owns; it never declares what other contexts own** (security review SEC-04). Its broker user gets, as a regular expression per RabbitMQ permission:
  - configure `^cooking-assistance(\..*)?$` — the `cooking-assistance` exchange and the module's queues (`cooking-assistance.grandma-help-provided`, `cooking-assistance.dlq`);
  - write `^cooking-assistance(\..*)?$` — publish to its exchange, bind its own queues;
  - read `^(cooking-assistance\..*|grandma-avatar)$` — consume its own queues, bind a queue to the Grandma Avatar's exchange.
- The `grandma-avatar` exchange is declared by its owner. The module binds its queue to it by name; the bind fails while the owner has not declared it. The module never gets configure or write rights on it.
- HEAD on a read path needs `help:read`, the same as GET (security review SEC-02).
- A test runs the module with a broker user holding exactly these permissions.

## Addition (step 5 revision from step 14, increment 1, 2026-11-08, decided by the user)

- **Accepted risk: no maximum token lifetime in this module** (security review SEC-17, low). A correctly signed token with a far-off `exp` is accepted. Only the identity provider can sign tokens, so a long-lived token can come only from its configuration, and the lifetime is set there. **Owner of the risk: Annegret Junker.**

## Addition (step 5 revision from the readiness gate of increment 4, 2026-11-27, decided by the user)

- **The claim `premium` (boolean) is the source of premium status for INV-28** (open decision L1): a meal-plan request (`MENU_PROPOSAL`) needs `premium: true`; a missing or false claim is refused with NOT_PREMIUM (422). The claim is read once per request into `Actor.premium`, as since increment 0.
- **Premium ending while a request is open (INV-28 R3.E3) is not decided here**: the context map has no Cook Profile → Cooking Assistance contract yet; closing open requests on "premium ended" waits on the planned list until that context publishes one.
