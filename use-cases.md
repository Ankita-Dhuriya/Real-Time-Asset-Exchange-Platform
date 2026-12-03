
---

# `docs/00-overview/use-cases.md`

```markdown
# Use Cases

## UC-01 — Search Assets

**Actor:** Customer

The customer searches for assets matching required criteria.

### Main Flow

1. Customer authenticates.
2. Customer submits search criteria.
3. Marketplace searches indexed assets.
4. Results are filtered.
5. Availability information is returned.
6. Customer selects an asset.

### Expected Result

The customer receives a list of potentially suitable assets.

---

## UC-02 — Check Availability

**Actor:** Customer

The customer verifies whether an asset can support a requested time
window.

### Main Flow

1. Customer provides asset and time window.
2. Availability service checks availability.
3. Capacity information is evaluated.
4. Result is returned.

### Important Rule

Search availability does not constitute a reservation.

---

## UC-03 — Request Price Quote

**Actor:** Customer

The customer requests a price for a proposed reservation.

### Main Flow

1. Customer specifies asset, provider, quantity, and time window.
2. Pricing service evaluates pricing rules.
3. Demand multiplier is applied.
4. Time-based rules are evaluated.
5. Provider pricing rules are evaluated.
6. Quote is returned with expiration time.

---

## UC-04 — Create Reservation

**Actor:** Customer

The customer reserves capacity.

### Main Flow

1. Customer submits reservation request.
2. Idempotency key is validated.
3. Reservation service validates request.
4. Capacity is locked.
5. Reservation is created.
6. Reservation event is emitted.
7. Customer receives reservation status.

### Critical Requirement

Concurrent requests must not cause capacity to become negative or exceed
available capacity.

---

## UC-05 — Cancel Reservation

**Actor:** Customer

The customer cancels an eligible reservation.

### Main Flow

1. Customer requests cancellation.
2. Reservation state is validated.
3. Reservation is transitioned to CANCELLED.
4. Reserved capacity is released.
5. Cancellation event is published.
6. Notifications are generated.

---

## UC-06 — Expire Reservation

**Actor:** System

Reservations that remain pending beyond their expiration window are
automatically expired.

---

## UC-07 — Allocate Resource

**Actor:** Allocation Service

The system converts a reservation into a provider-specific resource
allocation.

### Main Flow

1. Allocation request is received.
2. Resource matcher identifies a resource.
3. Provider adapter is invoked.
4. Allocation reference is recorded.
5. Allocation event is emitted.

---

## UC-08 — Complete Allocation

**Actor:** Provider / Allocation Service

The provider reports that the allocated resource has completed its work.

---

## UC-09 — Notify Customer

**Actor:** Notification Service

The notification service consumes business events and sends appropriate
customer notifications.

---

## UC-10 — Forecast Demand

**Actor:** Forecasting Service

Historical and streaming data are transformed into features and used to
generate demand forecasts.

---

## UC-11 — Detect Anomaly

**Actor:** Forecasting Service

The system identifies operational behavior that significantly differs from
expected patterns.

---

## UC-12 — Handle Dependency Failure

**Actor:** Platform

The system detects dependency failures and applies:

- retries
- timeouts
- circuit breakers
- backpressure
- dead-letter processing
- fallback behavior

where appropriate.