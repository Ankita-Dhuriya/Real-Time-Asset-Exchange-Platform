# Concurrency Control

# Concurrency Control

## 1. Purpose

This document describes how concurrent requests should be handled when multiple
users attempt to reserve, acquire, release, or otherwise modify the same asset.

The primary objective is to prevent conflicting operations from producing
invalid asset states, duplicate reservations, or capacity violations.

## 2. Concurrency Risks

Typical risks include:

- Two users attempting to reserve the same exclusive asset simultaneously.
- Repeated client requests creating duplicate reservations.
- A reservation expiring while a confirmation request is being processed.
- A cancellation racing with an allocation or confirmation operation.
- Duplicate or out-of-order events updating a projection.
- Concurrent requests exceeding the available capacity of a shared asset.
- A retry executing after the original request has already succeeded.

## 3. Core Invariants

The domain must preserve the following invariants:

1. An exclusive asset must not have more than one active allocation for the
   same conflicting time interval.
2. Shared asset capacity must never be exceeded.
3. A reservation must have one authoritative current state.
4. A terminal reservation state must not be silently reverted by a stale
   request or event.
5. Repeating a supported idempotent command must not create a second logical
   operation.
6. Every accepted state transition must be attributable to a command or
   system action.
7. Failed transactions must not leave partial domain changes committed.

These invariants should be enforced by authoritative service logic and,
where possible, database constraints or transactional updates.

## 4. Concurrency-Control Mechanisms

### 4.1 Database Transactions

Use transactions when a domain operation modifies multiple records that must
remain consistent.

Examples include:

- Creating a reservation and decrementing available capacity.
- Confirming a reservation and creating an allocation.
- Cancelling a reservation and releasing its capacity.
- Expiring a reservation and returning capacity to the available pool.

The transaction boundary should be owned by the service responsible for the
authoritative state.

### 4.2 Optimistic Locking

Optimistic locking is suitable when conflicting updates are relatively
infrequent.

A record can contain a version number. An update succeeds only if the version
observed by the caller is still current.

Conceptual SQL:

    UPDATE reservations
    SET status = :new_status,
        version = version + 1,
        updated_at = CURRENT_TIMESTAMP
    WHERE id = :reservation_id
      AND version = :expected_version;

If zero rows are updated, the caller must treat the operation as a conflict
or reload the current state before deciding whether a retry is appropriate.

### 4.3 Pessimistic Locking

Pessimistic row locking can be appropriate when competing requests are likely
to target the same capacity record.

A transaction may lock the authoritative capacity row before checking and
updating available capacity.

Locking should be narrow and short-lived. Never hold database locks while
calling external services or waiting for user input.

### 4.4 Atomic Conditional Updates

For simple capacity counters, a conditional update can combine validation and
mutation.

Conceptual SQL:

    UPDATE asset_capacity
    SET available_units = available_units - :requested_units
    WHERE asset_id = :asset_id
      AND available_units >= :requested_units;

The operation succeeds only when the requested capacity is available.
The application must verify the affected-row count and handle failure.

This example is illustrative. The actual schema and transaction design must
match the repository's implemented data model.

## 5. Reservation State Transitions

Reservation commands must validate the current state before changing it.

Example transition policy:

| Current state | Command | Expected outcome |
| --- | --- | --- |
| PENDING | Confirm | Confirm if still valid and capacity is secured |
| PENDING | Cancel | Cancel and release held capacity |
| PENDING | Expire | Expire and release held capacity |
| CONFIRMED | Cancel | Apply the supported cancellation policy |
| CANCELLED | Confirm | Reject or return the existing terminal result |
| EXPIRED | Confirm | Reject or return the existing terminal result |
| CANCELLED | Cancel | Return an idempotent result where supported |
| EXPIRED | Expire | Return an idempotent result where supported |

The definitive transition table must be aligned with the reservation state
machine implemented in the service.

## 6. Idempotency and Concurrency

Idempotency and concurrency control solve related but different problems.

- Idempotency prevents repeated delivery of the same logical command from
  creating repeated effects.
- Concurrency control prevents different commands from violating shared
  invariants.

A robust command handler should:

1. Authenticate and authorize the caller.
2. Validate the idempotency key when required.
3. Detect an existing result for the same key and request scope.
4. Load or lock the authoritative domain state.
5. Validate the requested transition.
6. Commit the domain change and associated idempotency result atomically
   where supported.
7. Publish resulting events using the chosen reliable publication mechanism.

## 7. Event Concurrency

Consumers must assume that messages may be delivered more than once and that
messages can be delayed or retried.

Recommended protections include:

- Deduplication using stable event identifiers.
- Aggregate version or sequence checks.
- Conditional projection updates.
- Per-aggregate ordering where required.
- Reconciliation for gaps or conflicting updates.
- Dead-letter handling for events that cannot be processed safely.

A consumer must not apply an older state snapshot over a newer version.

## 8. Conflict Responses

A conflict should be distinguishable from an internal server failure.

Depending on the API contract, a conflict may be represented as HTTP 409 with
a stable machine-readable error code.

The response should communicate that the operation could not be applied to
the current state. It should not disclose another user's private reservation
or identity information.

## 9. Observability

Record metrics and structured logs for:

- Reservation conflicts.
- Capacity-update failures.
- Optimistic-lock retries.
- Duplicate command detection.
- State-transition rejections.
- Lock wait time and transaction duration.
- Event version gaps and stale-event rejection.

Logs should include correlation identifiers and relevant domain identifiers,
without exposing credentials, payment secrets, or unnecessary personal data.

## 10. Testing

Required test scenarios include:

- Many concurrent requests for one exclusive asset.
- Concurrent reservations competing for the final available capacity unit.
- Confirmation racing with expiration.
- Cancellation racing with confirmation.
- Duplicate command submission.
- Duplicate and out-of-order event delivery.
- Transaction rollback after a partial operation fails.
- Retry after a client timeout where the original request committed.

Assertions should verify final persisted state and domain invariants, not just
HTTP response codes.

## 11. Implementation Notes

This document defines design expectations. Confirm the actual mechanisms
against the reservation service, allocation service, database migrations,
idempotency implementation, and integration tests before describing them as
implemented behavior.