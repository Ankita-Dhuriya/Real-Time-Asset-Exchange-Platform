# Event Failure Handling

# Event Failure Handling

## Purpose

Define how the platform detects, contains, diagnoses, and recovers from event-processing failures.

The platform includes event-driven interactions for asset changes, capacity updates, reservation lifecycle transitions, allocation outcomes, and forecasting results. Each event flow must define its failure policy according to its business importance.

## Failure Categories

| Failure | Example | Recommended response |
|---|---|---|
| Transient infrastructure failure | Broker temporarily unavailable | Retry with bounded backoff |
| Consumer dependency failure | Database connection unavailable | Pause or retry processing within limits |
| Invalid payload | Missing required event field | Reject and route for investigation |
| Unsupported schema version | Consumer cannot parse a new event version | Apply compatibility policy; avoid infinite retries |
| Duplicate delivery | Same event is received twice | Deduplicate or make the business operation idempotent |
| Business conflict | Event implies a transition that is no longer valid | Validate current state and reconcile |
| Poison message | One message repeatedly fails | Isolate after the retry policy is exhausted |
| Consumer overload | Processing rate falls below incoming rate | Apply backpressure and scale only when safe |
| Ordering violation | Older update arrives after a newer update | Validate event version or authoritative state |

## Consumer Processing Procedure

A consumer should follow a predictable sequence:

1. Receive the message.
2. Validate the envelope, schema version, and required fields.
3. Check whether the event has already been processed, if deduplication is supported.
4. Validate relevant business-state assumptions.
5. Apply the business update or derived-view update.
6. Persist processing state and the business effect atomically where feasible.
7. Acknowledge or commit the message according to the configured delivery model.
8. Record metrics and structured diagnostic information.

If any step fails, the consumer must follow a defined retry, rejection, or recovery policy.

## Retry Policy

Retries are appropriate for failures that are likely to be temporary.

A retry policy should define:

- Which failures are retryable.
- Maximum attempts or maximum elapsed retry time.
- Initial delay.
- Backoff algorithm.
- Maximum delay.
- Whether jitter is applied.
- Conditions that pause the consumer.
- What happens after retries are exhausted.

Do not retry malformed messages indefinitely. Do not use unbounded retries that allow one failed dependency to consume all worker capacity.

The concrete values should be configured and validated for the deployment environment rather than assumed by this document.

## Dead-Letter Handling

A dead-letter queue or equivalent quarantine mechanism may be used for messages that cannot be processed after the defined policy.

A dead-letter record should preserve enough information to investigate the problem:

- Original event identity, if present.
- Original topic and partition, where applicable.
- Original offset or message position, where applicable.
- Failure category.
- Attempt count.
- First and most recent failure times.
- Consumer or handler identity.
- A safe payload reference or payload copy according to data-classification policy.

Avoid copying secrets or sensitive personal data into operational logs or dead-letter records without authorization and retention controls.

Dead-letter handling is not equivalent to successful processing. Operators need a process to investigate, correct, replay, or explicitly discard a quarantined message.

## Backpressure and Consumer Overload

When incoming traffic exceeds processing capacity:

1. Observe consumer lag and processing duration.
2. Check whether the bottleneck is CPU, memory, database access, a remote dependency, or partition parallelism.
3. Bound in-flight messages and downstream concurrency.
4. Apply backpressure rather than allowing unlimited queues to accumulate.
5. Increase consumer instances only when partitioning and downstream capacity permit it.
6. Verify that increased concurrency does not violate ordering or create database contention.

Scaling consumers cannot exceed the parallelism available from the topic's partitions and consumer-group configuration.

## Business-State Reconciliation

A message can be delivered successfully while the resulting business state is still incorrect because of stale events, partial workflows, or defects.

For critical reservation and allocation flows, reconciliation should compare authoritative records against derived or downstream records.

Examples include:

- A confirmed reservation with no expected allocation record.
- An allocation referencing a reservation in an incompatible state.
- A capacity projection that differs from the authoritative capacity record.
- A derived marketplace document that has not reflected a recent asset update.

Reconciliation should be bounded, observable, and safe to repeat. It must not blindly overwrite newer authoritative state with stale event data.

## Operational Response

When a consumer begins failing:

1. Identify the affected topic, consumer group, and event type.
2. Determine whether authoritative business writes are affected or only derived views.
3. Check recent deployments, schema changes, dependency health, lag, and retry counts.
4. Decide whether to pause, throttle, roll back, or continue processing.
5. Preserve failed messages and relevant diagnostics.
6. Restore the dependency or correct the handler.
7. Resume or replay using a controlled procedure.
8. Verify that the consumer catches up and the resulting business state is correct.
9. Record the root cause and preventive actions.

## Required Metrics

Capture, where supported:

- Message processing successes and failures.
- Retry count by failure category.
- Dead-letter count.
- Consumer lag.
- Processing duration.
- Dependency error rate.
- Duplicate-event detections.
- Schema validation failures.
- Time since the oldest unprocessed message.

Avoid using event IDs or other unique values as metric labels.

## Testing

Tests should cover transient failures, malformed messages, repeated delivery, exhausted retries, dead-letter routing, dependency recovery, consumer restart, and reconciliation.

The test suite should verify both the failure signal and the resulting business-state invariants.

## Related Documents

- `docs/05-events/delivery-semantics.md`
- `docs/05-events/partitioning-strategy.md`
- `docs/05-events/replay-strategy.md`
- `docs/06-data/consistency-model.md`
- `docs/09-reliability/consistency-recovery.md`
- `docs/11-observability/incident-response.md`
- `docs/18-validation/event-service-traceability.md`