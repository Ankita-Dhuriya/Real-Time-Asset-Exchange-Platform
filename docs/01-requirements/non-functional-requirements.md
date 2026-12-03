# Non-Functional Requirements

## NFR-001 — Availability

Critical services should target high availability in production
deployments.

**Target:** 99.9% monthly availability for core APIs.

**Priority:** P1

---

## NFR-002 — Reservation Correctness

The system shall not confirm reservations that violate capacity
constraints.

**Target:** zero capacity invariant violations.

**Priority:** P0

---

## NFR-003 — Idempotency

Critical externally-triggered operations shall support idempotent
processing.

**Priority:** P0

---

## NFR-004 — API Latency

For normal traffic:

- reservation p95 < 1 second
- availability p95 < 500 ms
- pricing p95 < 500 ms

**Priority:** P1

---

## NFR-005 — Scalability

Stateless application services should support horizontal scaling.

**Priority:** P1

---

## NFR-006 — Fault Isolation

Failure of one non-critical dependency should not automatically cause
system-wide failure.

**Priority:** P0

---

## NFR-007 — Event Reliability

Business-critical events shall not be silently lost.

**Priority:** P0

---

## NFR-008 — Observability

Every critical request should be traceable using correlation and/or trace
identifiers.

**Priority:** P0

---

## NFR-009 — Security

Protected APIs shall enforce authentication and authorization.

**Priority:** P0

---

## NFR-010 — Data Protection

Sensitive information shall not be written to application logs.

**Priority:** P0

---

## NFR-011 — Recovery

Critical services shall support recovery from dependency failures.

**Priority:** P1

---

## NFR-012 — Maintainability

Services should have clear ownership boundaries and avoid unnecessary
cross-service coupling.

**Priority:** P1

---

## NFR-013 — Testability

Critical workflows shall have automated unit, integration, contract,
concurrency, and E2E tests.

**Priority:** P1

---

## NFR-014 — Deployment

Services shall be deployable independently where practical.

**Priority:** P1

---

## NFR-015 — Configuration

Environment-specific configuration shall not require source-code changes.

**Priority:** P1

---

## NFR-016 — Auditability

Important business state changes should be auditable.

**Priority:** P1

---

## NFR-017 — Time Consistency

Business timestamps shall use UTC.

**Priority:** P0

---

## NFR-018 — Financial Precision

Monetary values shall use decimal-safe representations rather than binary
floating-point persistence.

**Priority:** P0

---

## NFR-019 — Graceful Degradation

Non-critical functionality should degrade without compromising core
reservation correctness.

**Priority:** P1

---

## NFR-020 — AI Explainability

Forecasting outputs should expose sufficient metadata to understand the
prediction context and model version.

**Priority:** P1