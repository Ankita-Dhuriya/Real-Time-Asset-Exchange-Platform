# Cancellation

# Reservation Cancellation

## Purpose

Define the business rules for cancelling reservations and ensuring that cancellation does not corrupt capacity, allocation, or reservation state.

Cancellation is a state transition, not merely a status-field update. It must coordinate with expiration and allocation operations, handle duplicate requests safely, and define the effect on any capacity commitment.

## Cancellation Principles

1. Only authorized callers may cancel a reservation.
2. A reservation can be cancelled only from a state that permits cancellation.
3. Repeated cancellation requests must not release the same capacity more than once.
4. Cancellation must be coordinated with allocation and expiration.
5. The authoritative reservation state must determine whether cancellation succeeded.
6. Downstream notifications or events must not be assumed to complete synchronously unless the implementation guarantees it.
7. Failed or ambiguous outcomes must be observable and recoverable.

## Preconditions

Before cancelling a reservation, validate:

- The reservation exists and is visible to the caller.
- The caller has permission to cancel it.
- The current reservation state permits cancellation.
- Any relevant cancellation deadline or business restriction is satisfied.
- The operation does not conflict with an allocation that has already reached an incompatible state.
- The request's idempotency requirements are met.

The actual cancellation policy must be defined by the domain and API contract. The conditions above are a checklist rather than an assertion that every rule currently exists in the code.

## State Transition

A conceptual reservation lifecycle may include states such as requested, confirmed, cancelled, expired, and allocated.

The allowed cancellation transitions must be explicitly defined. For example, cancelling a confirmed reservation may be valid, while cancelling an already completed allocation may require a different business operation.

The service should reject transitions that violate the lifecycle model. It should not silently convert an invalid transition into success.

## Capacity Release

If the reservation holds capacity, cancellation must release that capacity according to the authoritative capacity model.

The system must prevent:

- Releasing capacity twice for repeated cancellation requests.
- Releasing capacity for a reservation that never held it.
- Releasing capacity after another operation has legitimately consumed or transferred it.
- Updating reservation status while leaving the capacity commitment inconsistent.
- Releasing capacity belonging to a different asset or time interval.

Where the reservation state and capacity record reside in one database, a transaction may be able to protect both changes. If they are owned by different services or databases, use an explicit coordination and recovery design.

## Concurrency with Allocation

Cancellation may race with allocation or confirmation.

A safe design defines which transition wins based on authoritative state and concurrency controls.

For example, if cancellation commits first, a subsequent allocation attempt should observe the cancelled state and reject or safely abandon the operation. If allocation commits first and cancellation is no longer permitted, the cancellation request should return the documented conflict or domain error.

The exact behavior depends on the business rules. The important requirement is that both operations cannot independently succeed in ways that violate the reservation invariant.

Possible mechanisms include:

- Transactional state transitions.
- Optimistic version checks.
- Conditional database updates.
- Explicit reservation state-machine validation.
- A documented cross-service coordination workflow.

## Idempotency

Cancellation should be safe to retry after a timeout or connection failure.

If the first request committed but the response was lost, a repeated request must not release capacity again or create duplicate downstream effects.

The implementation should define whether a repeated cancellation returns the existing cancelled state, returns a documented conflict, or replays the original idempotent result.

The behavior must be consistent with the API contract and any idempotency-key mechanism.

## Event Publication

A successful cancellation may produce an event for marketplace projections, allocation processing, notifications, or analytics.

The event contract should define:

- Event identity and schema.
- The business transition represented.
- Relevant reservation and asset identifiers.
- Ordering and version assumptions.
- Consumer retry and duplicate-handling behavior.

If event publication follows a database write, account for the possibility that the write succeeds but publication fails. Use the repository's actual event reliability mechanism or document the remaining recovery gap.

## Notifications

Cancellation notifications should follow the business transition rather than determine whether the transition succeeded.

If notifications are asynchronous, the reservation may be cancelled even while notification delivery is pending. The user-facing API and operational monitoring should distinguish the business outcome from downstream delivery status where needed.

Notification retries must not accidentally trigger another cancellation.

## Error Handling

The API should distinguish applicable conditions, including:

- Reservation not found or not accessible.
- Caller not authorized.
- Invalid lifecycle transition.
- Reservation already cancelled.
- Reservation expired.
- Allocation already completed or otherwise incompatible.
- Temporary persistence or dependency failure.

Use the stable error codes defined by the API contract. Do not expose internal exception details.

## Auditability

Where the system requires audit records, capture the cancellation action and relevant context, such as the reservation identifier, actor, outcome, and timestamp.

Do not record credentials or unnecessary sensitive information. Audit retention and access must follow the project's security requirements.

## Testing Requirements

Test at least:

- Cancellation from each supported lifecycle state.
- Repeated cancellation requests.
- Cancellation after expiration.
- Cancellation racing with allocation.
- Concurrent cancellation requests.
- Timeout after a successful database commit.
- Capacity release failure.
- Event publication failure.
- Notification failure.
- Unauthorized cancellation.
- Recovery and reconciliation after partial failure.

Tests should verify the final reservation state and capacity invariant, not only the returned status code.

## Operational Recovery

If reservation state and capacity become inconsistent:

1. Identify the authoritative records involved.
2. Determine whether the cancellation transition committed.
3. Check related allocation and capacity records.
4. Inspect event-processing and retry status.
5. Apply the documented reconciliation procedure.
6. Verify that capacity was neither leaked nor released twice.
7. Record the incident and its root cause.

Do not manually edit business records without an approved recovery procedure and an audit trail.

## Related Documents

- `docs/06-data/consistency-model.md`
- `docs/06-data/data-model.md`
- `docs/07-domain/capacity-management.md`
- `docs/07-domain/concurrency-control.md`
- `docs/05-events/delivery-semantics.md`
- `docs/05-events/event-failure-handling.md`
- `docs/09-reliability/consistency-recovery.md`
- `docs/18-validation/architecture-consistency-check.md`