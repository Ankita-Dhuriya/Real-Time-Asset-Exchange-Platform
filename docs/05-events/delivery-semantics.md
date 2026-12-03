# Delivery Semantics

# Event Delivery Semantics

## Purpose

Define the reliability assumptions that should govern event producers and consumers in the Real-Time Asset Exchange platform.

Event-driven communication introduces independent failure points: a producer may publish an event after changing state, a consumer may process an event and crash before acknowledging it, or a message may be delivered more than once. Business correctness must not depend on every message being delivered exactly once.

## Delivery Assumptions

Unless the actual broker configuration and application code establish otherwise, design consumers to tolerate repeated delivery.

A consumer may receive the same logical event multiple times because of:

- Producer retries.
- Broker redelivery.
- Consumer restarts.
- Offset or acknowledgement timing.
- Reprocessing after an incident.
- Intentional replay.

Transport-level delivery settings do not automatically guarantee exactly-once business effects across databases and external services.

## Event Identity

Events should have a stable identity when the contract defines one. Consumers can use that identity to detect repeated processing.

The event contract should define the meaning of fields such as:

- Event ID.
- Event type.
- Schema version.
- Occurrence timestamp.
- Aggregate or resource ID.
- Correlation ID.
- Causation ID.
- Producer or source.

Only include fields that are supported by the actual event schema. Do not assume every event contains all of these fields.

## Idempotent Consumer Processing

A consumer should be safe when the same event is processed repeatedly.

A common database-backed approach is:

1. Validate the event schema and required fields.
2. Check whether the event has already been applied.
3. Apply the business change and record the event identity in the same database transaction, where feasible.
4. Commit the transaction.
5. Acknowledge or commit the broker offset according to the consumer implementation.

If the business update and deduplication record cannot be committed atomically, document the remaining failure window and the reconciliation strategy.

An in-memory deduplication set is not sufficient for durable protection across restarts.

## Offset and Acknowledgement Ordering

For consumers using explicit offset management, acknowledge a message only after its required durable processing has succeeded.

If an offset is committed before the business effect is durable, a crash may cause the message to be lost from the application's perspective.

If the business effect commits but the offset does not, the message may be processed again. This is why idempotent handling is important.

The exact mechanics depend on the broker client, consumer configuration, and persistence implementation.

## Producer Reliability

Producers should handle publish failures explicitly.

Where an event represents a database state change, consider the dual-write problem: the database transaction may commit while event publication fails, or an event may be published before the database transaction rolls back.

A transactional outbox is one possible approach:

1. Write the business change and an outbox record in the same database transaction.
2. A separate publisher reads pending outbox records.
3. The publisher sends the event to the broker.
4. Publication progress is recorded.
5. Repeated publication is tolerated by consumers.

This pattern should only be described as implemented if the repository contains the corresponding schema and application logic.

## Ordering

Ordering guarantees must be scoped carefully.

If events for one asset or reservation must be processed in sequence, choose an appropriate partition key and ensure that the producer and consumer logic preserve the required ordering assumptions.

Do not assume global ordering across partitions or topics.

Consumers should define how they handle stale or out-of-order events. Depending on the domain, this may require version checks, state-transition validation, or reconciliation against authoritative state.

## Retry and Poison-Message Handling

Retry transient failures with bounded attempts and backoff. Do not retry malformed or permanently invalid events forever.

A failure policy should distinguish:

- Transient dependency errors.
- Temporary resource exhaustion.
- Invalid event schemas.
- Unsupported schema versions.
- Business conflicts.
- Programming errors.
- Events that repeatedly fail processing.

A dead-letter mechanism may be appropriate for events that cannot be processed after the defined retry policy. Dead-letter handling should preserve enough safe diagnostic information for investigation and controlled replay.

Never silently discard a business-critical event without an explicit policy.

## Replay

Replay can be useful for recovery, rebuilding derived views, or correcting consumer defects. It can also repeat side effects.

Before replaying events:

1. Identify the event range and affected consumer.
2. Determine whether the consumer changes authoritative state or only derived state.
3. Confirm idempotency and ordering behavior.
4. Disable or isolate external side effects if necessary.
5. Define the expected replay rate and resource impact.
6. Monitor errors, lag, and duplicate handling.
7. Verify the resulting state before returning to normal processing.

Replay permissions and operational steps should be documented and access-controlled.

## Observability

Capture metrics and logs that help operators identify delivery problems, including:

- Publish failures.
- Consumer processing failures.
- Consumer lag.
- Retry counts.
- Dead-letter counts.
- Processing duration.
- Duplicate-event detections.
- Schema validation failures.

Avoid high-cardinality metric labels such as unique event IDs. Keep sensitive payload fields out of logs.

## Testing Requirements

Test:

- Repeated delivery of the same event.
- Consumer crash after business commit but before acknowledgement.
- Invalid or unsupported event schema.
- Temporary dependency failure.
- Exhausted retries.
- Out-of-order events where ordering matters.
- Replay behavior.
- Recovery after a consumer restart.
- Producer/database partial failure where the architecture permits such a failure.

## Limitations

Delivery guarantees depend on the real broker configuration and application code. A documented at-least-once assumption is not evidence that every producer, consumer, or event type has been implemented or tested accordingly.

## Related Documents

- `docs/05-events/event-failure-handling.md`
- `docs/05-events/partitioning-strategy.md`
- `docs/05-events/replay-strategy.md`
- `docs/05-events/topic-design.md`
- `docs/06-data/consistency-model.md`
- `docs/09-reliability/consistency-recovery.md`
- `docs/18-validation/event-service-traceability.md`