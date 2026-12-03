# Replay Strategy

# Event Replay Strategy

## Purpose

Define a controlled method for reprocessing events after a consumer defect, outage, data-projection problem, or other recoverable processing failure.

Replay can restore derived data or help recover from a processing incident. It can also repeat side effects, overload dependencies, and reapply stale business changes. Replay must therefore be treated as an operational procedure rather than an unrestricted command.

## Replay Use Cases

Potential use cases include:

- Rebuilding marketplace search documents after an indexing defect.
- Reprocessing capacity updates to repair a derived availability projection.
- Recovering from a consumer outage.
- Recomputing forecasting outputs from retained input events.
- Reprocessing messages after a handler defect has been corrected.

Replaying reservation or allocation lifecycle events requires special care because those events may trigger business effects. A replay process must not accidentally recreate a reservation, release capacity twice, or send duplicate notifications.

## Replay Modes

### 1. Consumer offset reset

A consumer group is configured to read from an earlier position.

This can be operationally simple but may repeat every message in the selected range. The operator must understand the effect on the consumer's existing state and any external side effects.

### 2. Dedicated replay consumer

A separate consumer reads historical messages and writes to a controlled destination or invokes an explicitly replay-safe handler.

This can isolate replay from normal production consumption, but requires clear state and side-effect boundaries.

### 3. Derived-view rebuild

A derived view, such as a search index, is rebuilt from authoritative records or retained events.

Where practical, a full rebuild from authoritative state may be safer than replaying an incomplete or corrupted event range.

The chosen mode must match the failure being corrected and the implementation's capabilities.

## Pre-Replay Checklist

Before replaying:

1. Identify the affected topic, consumer group, event range, and destination state.
2. Determine whether the consumer modifies authoritative business state or only derived data.
3. Confirm that the underlying defect has been corrected.
4. Validate event schema compatibility.
5. Determine whether repeated processing is safe.
6. Identify notification, provider, payment, or other external side effects.
7. Estimate replay volume and downstream resource demand.
8. Define a stop condition and rollback or recovery procedure.
9. Obtain the required operational authorization.
10. Record the planned replay scope and expected outcome.

Do not start a large replay until the impact on live traffic is understood.

## Replay Safety

Replay handlers should use appropriate safeguards:

- Stable event identifiers for duplicate detection.
- Idempotent state transitions.
- Aggregate version checks.
- Conditional updates.
- Explicit replay mode where needed.
- Isolation from non-repeatable external side effects.
- Rate limits and bounded concurrency.
- Durable progress tracking.
- Audit records for the replay operation.

A replay flag alone does not make a handler safe. The handler's business effects must be designed and tested for repeated execution.

## Ordering and Stale Events

Historical events may be older than the current state. A consumer should not blindly overwrite a newer record with an older event.

Where ordering matters, use a documented version, sequence, timestamp policy, or authoritative-state comparison.

Timestamps alone may be insufficient if clocks differ, events are delayed, or multiple producers generate updates concurrently.

## Replay Execution

A controlled replay should follow this sequence:

1. Capture the current consumer position or relevant state snapshot.
2. Validate the selected start and end positions.
3. Confirm that the destination can tolerate the expected write volume.
4. Start with a small test range when feasible.
5. Verify output correctness and duplicate handling.
6. Increase replay volume within the approved limit.
7. Monitor lag, latency, errors, resource usage, and external effects.
8. Pause if the defined safety threshold is exceeded.
9. Verify completion and compare the destination with its source of truth.
10. Record the result and return the system to its normal operating mode.

The specific commands depend on the broker and consumer implementation. This document does not prescribe commands for an unverified deployment.

## Reconciliation

After replay, compare the affected state with an authoritative source.

Examples include:

- Expected asset records versus indexed asset documents.
- Authoritative capacity versus derived availability.
- Reservation lifecycle state versus related allocation records.
- Expected forecasting output coverage versus generated records.

Differences should be classified and resolved through documented correction procedures. Do not hide discrepancies by marking the replay successful solely because all messages were consumed.

## Observability

Record:

- Replay identifier and operator.
- Target topic and consumer.
- Start and end positions or selected time range.
- Number of messages read and processed.
- Number of duplicates detected.
- Number of failures and quarantined messages.
- Replay duration.
- Resource impact.
- Reconciliation result.
- Any external side effects.

Protect logs and audit records from unauthorized modification.

## Testing Requirements

Test replay with:

- Repeated event delivery.
- An event older than the current aggregate version.
- A partially processed range.
- A consumer failure during replay.
- Invalid messages in the selected range.
- A destination rebuild.
- External side effects that must not repeat.
- Concurrent live processing, if the design permits it.

## Limitations

Replay is safe only to the extent supported by the actual event retention, consumer implementation, idempotency design, and recovery tooling. The existence of this document does not establish that automated replay tooling is available.

## Related Documents

- `docs/05-events/delivery-semantics.md`
- `docs/05-events/event-failure-handling.md`
- `docs/05-events/partitioning-strategy.md`
- `docs/06-data/consistency-model.md`
- `docs/09-reliability/consistency-recovery.md`
- `docs/11-observability/incident-response.md`