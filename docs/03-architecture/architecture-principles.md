# Architecture Principles


---

# `docs/03-architecture/architecture-principles.md`

```markdown
# Architecture Principles

## AP-001 — Domain Ownership

Each business capability should have a clear owning service.

## AP-002 — Single Transactional Authority

Critical business state must have an authoritative source.

PostgreSQL is authoritative for transactional reservation state.

## AP-003 — Search Is Not Reservation

Search results may become stale.

A successful transactional reservation is the authoritative availability
decision.

## AP-004 — Explicit State Machines

Important lifecycle transitions should be explicitly modeled.

## AP-005 — Idempotency by Design

Requests and events may be duplicated.

Critical operations must tolerate retries safely.

## AP-006 — Events for Decoupling

Use domain events to communicate state changes to downstream consumers.

## AP-007 — Transactions Before Events

Business state changes should be committed safely before dependent event
publication.

Production evolution should use the transactional outbox pattern.

## AP-008 — Fail Independently

A non-critical service failure should not automatically cascade across the
platform.

## AP-009 — Observable by Default

Services should expose:

- structured logs
- metrics
- traces
- health checks

## AP-010 — Secure by Default

Authentication, authorization, secret management, and sensitive-data
protection are platform concerns.

## AP-011 — Stateless Application Services

Application services should avoid local mutable state where practical.

## AP-012 — Cache Is Not Truth

Redis and OpenSearch should not become authoritative substitutes for
transactional state.

## AP-013 — Provider Abstraction

Provider-specific behavior belongs behind provider adapters.

## AP-014 — AI Is Not a Transactional Authority

AI can recommend, predict, or detect.

It must not bypass hard business constraints.

## AP-015 — Design for Failure

Timeouts, retries, duplicate messages, stale data, and dependency outages
are expected system conditions.

## AP-016 — Prefer Explicit Contracts

APIs and events should have versioned contracts.

## AP-017 — Measure Before Optimizing

Capacity decisions should be based on measured behavior whenever possible.