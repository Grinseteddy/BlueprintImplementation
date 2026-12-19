ADR0015

# Transactional outbox, ordered relay, idempotent consumer

### Adopted 2026-10-31

### Annegret Junker, Architect

## Decision
**We will publish with Spring AMQP through a transactional outbox: events are written in the aggregate's transaction; a relay per instance claims rows with `FOR UPDATE SKIP LOCKED`, publishes in order per help request with publisher confirms and exponential backoff (1 s → 60 s). Consumers record `messageId` in `processed_message` in the same transaction, acknowledge manually, and dead-letter to `cooking-assistance.dlq` after 5 deliveries.**

## Context
QS-04: no event is lost while the broker is down. QS-08: ≤ 5 s to the broker. The skeleton publishes `HelpRequestCreated` and `HelpProvided` and consumes `GrandmaHelpProvided`.

## Options considered

### Own outbox + relay

explicit, testable guarantees

### Spring Modulith event publication registry

less code; less control over order and backlog metrics

### Publish after commit

events can be lost (violates QS-04)

## Consequences

- Outbox backlog and age are exposed as metrics (QS-14)
- Replay from the DLQ is decided in L5

## Principles
AP0002 (honors), ADR0003

## Quality scenarios
QS-04, QS-08, QS-10, QS-14

## Addition (step 5 revision from step 14, increment 0, 2026-11-01, decided by the user)

- **Dead letters go through the module's own exchange** `cooking-assistance.dlx` (direct), bound to `cooking-assistance.dlq`. The default exchange would need write rights on `amq.default`, which would let the module's broker user publish to any queue by name (security review SEC-04, ADR0012 addition).

## Addition (later question L5, step 10 of increment 1, 2026-11-04, decided by the user)

- **The relay never dead-letters for broker errors.** A failed publish or a lost confirm leaves the row pending: `attempts` + 1, `last_error`, `next_attempt_at` = now + backoff (1 s, doubling, capped at 60 s), from the injected clock. A row is not claimed before its `next_attempt_at` (QS-04: nothing is lost while the broker is down).
- **Rows that can never succeed are dead-lettered at once:** a message that breaks the spec, or an event type the spec does not know. `dead_lettered_at` and `last_error` are set; nothing is sent.
- **A dead-lettered row unblocks its help request:** the later rows go out; the dead letter is logged at ERROR with row id, event type and reason (dead letters come only from defects).
- **Replay by runbook for now:** after the cause is fixed, an operator resets `dead_lettered_at`, `attempts` and `next_attempt_at` of the row (README); the stable message ID keeps a replay safe for consumers. A replay tool is on the planned list.

## Addition (step 5 revision from step 13, increment 1, 2026-11-07, decided by the user)

- **QS-04 holds over the backoff cap (inspection A-2).** The backoff of L5 stays (1 s, doubling,
  capped at 60 s), but the broker's return ends the wait: whenever the module's AMQP connection is
  established (the first time or again), every pending row that has failed before (`attempts` > 0,
  not dead-lettered) becomes due at once (`next_attempt_at` = now, from the injected clock).
  `attempts` and `last_error` are kept. The next relay pass (every 1 s) publishes them in order per
  help request.
- Only broker errors leave a row pending after a failure; rows that can never succeed are
  dead-lettered at once (L5). So "failed before and still pending" means "failed for a broker
  reason".
- Verification of QS-04 needs a real loss of the connection (broker stopped and started), not only
  a paused broker: the fault-injection test is extended in step 12.

## Addition (step 5 revision from step 13, increment 1, 2026-11-08, decided by the user)

- **The Grandma listener retries its broker connection every second** (re-inspection N-1). Its reconnect is what ends the backoff of the 2026-11-07 addition in production, and the default of 5 s would miss QS-04's 5 s for about 1 return in 10. With 1 s of recovery and the relay's 1 s pass, publication follows within about 2 s of the broker accepting connections.
- **Consequence:** during an outage the listener logs a failed reconnect with its stack trace every second (about 40 log lines a second in the fault-injection run). Accepted by the user; quieter logging is on the planned list.
- **A late Grandma Avatar answer is ignored, not dead-lettered** (Q-A2). An answer after a cancel, an acceptance, a time-out or its provider's deadline can never succeed and is no defect: the consumer acknowledges it without effect and logs it at INFO with its message id and the reason. Dead letters stay reserved for messages that are broken.

## Addition (step 9, increment 2, 2026-11-09, decided by the user)
- **A repeated rejected substitute from the Grandma Avatar is ignored, not dead-lettered** (INV-15). The answer is acknowledged with one INFO line holding the message id and the rejection's type; the request stays as it is. A repeat is a normal event, and neither a retry nor someone reading the dead-letter queue could change it. A broken answer, such as a blank ingredient name, is still dead-lettered.

## Addition (later-run backlog #8, 2026-12-18, decided by the user)

- **An unroutable publish is no broker error.** When the broker confirms a mandatory message but returns it because no queue is bound to its channel, nobody subscribes to that channel yet: the row counts as sent (`published_at` set, `last_error` = "no queue is bound for <channel>", not dead-lettered, `attempts` unchanged), and the help request's later rows go out. Until now it was retried like a broker error and held back every later message of its help request — a channel whose consumer does not exist yet (Notification, backlog #7) would have stopped them for good. A consumer that binds later receives only later messages; an unrouted row is replayed by runbook (README).
- **One log line per row.** A broker error is logged once per row, at WARN on its first failure, with row id, event type and reason and without a stack trace (the reason is in `last_error`); later failures of the row log at DEBUG. An unrouted row logs one WARN. Dead letters stay ERROR (L5). This ends the ERROR/stack-trace flood of an unbound channel (security review of increment 4, O-14).

## Addition (later-run backlog #13, 2026-12-18, decided by the user)

- **An unknown enum value from the Grandma Avatar is ignored, not dead-lettered.** The AsyncAPI spec tells consumers to be tolerant readers: a newer sender may use an enum value or an answer kind this service does not know yet. A message that breaks the schema only that way — an unknown value of an enum (a unit, say), or an `answerType` that matches no branch of the answer's `oneOf` — is acknowledged without effect with one INFO line ("ignored: unknown enum value"), like a late answer (Q-A2). Every other schema break is still dead-lettered at once (L5). The REST side keeps refusing unknown values of its own enums with 400 VALIDATION_FAILED: there the service is the owner of the contract.
