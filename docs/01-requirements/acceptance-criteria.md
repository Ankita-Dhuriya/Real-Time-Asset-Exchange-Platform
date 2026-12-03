# Acceptance Criteria

## AC-001 — Authentication

**Given** an unauthenticated request to a protected API

**When** the request is received

**Then** the system rejects the request with an appropriate authentication
error.

---

## AC-002 — Asset Creation

**Given** an authenticated provider

**When** the provider submits a valid asset

**Then** the system creates the asset with a unique identifier.

---

## AC-003 — Availability

**Given** an asset with a configured availability window

**When** a customer checks a matching time range

**Then** the system reports the asset as potentially available.

---

## AC-004 — Capacity Protection

**Given** an asset with limited capacity

**When** concurrent reservation requests consume the remaining capacity

**Then** the system must not confirm reservations beyond available
capacity.

---

## AC-005 — Idempotent Reservation

**Given** a valid reservation request with idempotency key K

**When** the same request is submitted multiple times

**Then** only one reservation is created.

---

## AC-006 — Idempotency Conflict

**Given** an idempotency key already associated with a different request

**When** a new request uses that key

**Then** the system rejects the request rather than reusing the previous
result.

---

## AC-007 — Reservation Cancellation

**Given** a cancellable reservation

**When** the customer cancels it

**Then** the reservation transitions to CANCELLED and eligible capacity is
released.

---

## AC-008 — Invalid State Transition

**Given** a reservation in a terminal state

**When** an invalid state transition is requested

**Then** the system rejects the operation.

---

## AC-009 — Price Quote

**Given** valid pricing inputs

**When** the customer requests a quote

**Then** the system returns a deterministic price and expiration time.

---

## AC-010 — Expired Quote

**Given** an expired quote

**When** the quote is used for an operation requiring a valid quote

**Then** the system rejects the expired quote.

---

## AC-011 — Allocation

**Given** a confirmed reservation

**When** allocation is requested

**Then** the system selects an eligible resource and records provider
allocation state.

---

## AC-012 — Provider Failure

**Given** a provider allocation failure

**When** the provider reports failure

**Then** the allocation is marked FAILED and the failure is observable.

---

## AC-013 — Duplicate Event

**Given** a previously processed event

**When** the same event is delivered again

**Then** the consumer does not create duplicate business side effects.

---

## AC-014 — Event Retry

**Given** a recoverable event-processing failure

**When** processing fails

**Then** the event is retried according to configured retry policy.

---

## AC-015 — Dead Letter

**Given** an event that repeatedly fails processing

**When** retry attempts are exhausted

**Then** the event is routed to the configured dead-letter mechanism.

---

## AC-016 — Database Failure

**Given** the database becomes unavailable

**When** transactional requests continue

**Then** the platform does not silently confirm transactions that were not
committed.

---

## AC-017 — Kafka Failure

**Given** Kafka becomes unavailable

**When** a transactional business operation succeeds

**Then** the corresponding business event must remain recoverable through
the event publication mechanism.

---

## AC-018 — Observability

**Given** a request crosses multiple services

**When** the request is processed

**Then** logs and traces should contain a common correlation/trace context.

---

## AC-019 — Forecasting Failure

**Given** the forecasting service is unavailable

**When** customers perform normal reservation operations

**Then** core transactional functionality continues without depending on
forecasting availability.

---

## AC-020 — Anomaly Detection

**Given** operational data containing an anomalous pattern

**When** the anomaly detection pipeline processes it

**Then** an anomaly result is generated with model/context metadata.

---

## AC-021 — Security

**Given** a user without sufficient authorization

**When** the user attempts a privileged operation

**Then** the system rejects the operation.

---

## AC-022 — Capacity Invariant

At all times:

```text
available_capacity >= 0
reserved_capacity >= 0

available_capacity + reserved_capacity <= total_capacity