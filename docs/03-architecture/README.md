# Readme

# System Architecture

## Purpose

Describe the architectural principles and major responsibility boundaries of the Real-Time Asset Exchange platform.

The platform supports asset discovery, provider inventory management, reservations, allocations, pricing, and administrative operations. The architecture should make ownership, consistency requirements, failure behavior, and external contracts explicit.

This document is a conceptual guide. The repository's actual service code, API definitions, event schemas, database migrations, and tests remain the authoritative evidence of implemented behavior.

## Architectural Principles

### 1. Explicit service ownership

Each business capability should have a clear owner. A service should enforce the invariants associated with its domain rather than relying on every caller to implement them correctly.

Potential ownership boundaries include:

- Identity and access management.
- Asset and provider inventory.
- Marketplace discovery.
- Reservation lifecycle.
- Allocation decisions.
- Pricing and quotes.
- Notifications and administrative operations.

The actual boundaries must match the services present in the repository. A conceptual capability must not be treated as an implemented service merely because it appears in this list.

### 2. API contracts

External and internal APIs should define:

- Resource paths and HTTP methods.
- Request and response schemas.
- Authentication and authorization requirements.
- Validation rules.
- Stable error codes.
- Pagination and filtering behavior.
- Idempotency requirements for retryable writes.
- Compatibility and versioning expectations.

OpenAPI definitions and examples should be kept consistent with service behavior.

### 3. Event-driven integration

Events may communicate business changes between independently operating components. Event contracts should define their schema, producer, consumers, ordering assumptions, and failure handling.

Event delivery must not be assumed to be exactly once at the business-effect level. Consumers should be designed for repeated delivery, and cross-service workflows should account for partial failure.

### 4. Authoritative state

Every important business fact should have a defined source of truth.

Examples include:

- Asset ownership and provider-controlled inventory.
- Reservation status and reservation expiration.
- Capacity held for a reservation.
- Allocation status.
- Pricing quote inputs and validity, where applicable.

Search indexes and caches should be treated as derived data unless the implementation explicitly defines otherwise.

### 5. Resilience

Network calls and asynchronous processing can fail independently. Components should use appropriate timeouts, bounded retries, backoff, validation, and observable failure handling.

Retries must be safe for the operation being repeated. A timeout after a write is ambiguous: the operation may have committed even if the caller did not receive the response.

### 6. Security

Security controls should cover authentication, authorization, tenant or provider boundaries where applicable, input validation, secret handling, and auditability for sensitive operations.

A valid identity does not automatically authorize every operation or every resource.

## Request Flow

A typical synchronous request may follow this conceptual path:

1. A client sends a request to the API gateway or exposed API entry point.
2. The entry point validates request-level metadata and applies applicable security controls.
3. The request is routed to the service responsible for the requested capability.
4. The service validates domain-specific inputs and permissions.
5. The service reads or changes authoritative state through its persistence boundary.
6. The service returns a response with a stable success or error representation.
7. Correlation metadata is retained so the request can be traced across components.

The exact path depends on the endpoint and the repository's actual implementation.

## Reservation Flow

A reservation workflow requires stronger correctness guarantees than ordinary marketplace browsing.

A conceptual flow is:

1. The client requests a reservation.
2. The reservation capability validates the request and applicable eligibility rules.
3. The system checks availability using an authoritative or concurrency-safe mechanism.
4. The system creates the reservation and records the capacity commitment atomically, or uses a documented coordination strategy.
5. The system returns the reservation state.
6. Relevant events or downstream actions are processed according to the implemented integration design.
7. Expiration, cancellation, or allocation transitions release or consume capacity according to explicit rules.

The implementation must define what happens when two clients compete for the same capacity, when a request is retried, and when a process fails after committing state but before returning a response.

## Data and Integration Boundaries

Use the repository's database migrations to determine the actual persisted entities and constraints. Use event schemas to determine the actual event payloads and compatibility rules. Do not infer a database table, event, endpoint, or service from a diagram alone.

Where multiple services participate in a business workflow, document:

- Which service owns each state transition.
- Which operation is synchronous.
- Which operation is asynchronous.
- How duplicate requests and events are handled.
- How partial failures are detected.
- How inconsistent state is reconciled.
- Which actions are reversible and which require compensation.

## Architecture Decision Records

Significant decisions should be recorded as Architecture Decision Records (ADRs). Each ADR should explain:

- Context and problem.
- Decision.
- Alternatives considered.
- Consequences and trade-offs.
- Operational implications.
- Conditions that would justify revisiting the decision.

ADRs should describe decisions actually made or explicitly proposed; they should not imply that an unimplemented technology is deployed.

## Verification Checklist

Before considering an architectural change complete:

- The affected API and event contracts are updated.
- Data ownership and persistence changes are documented.
- Security and authorization implications are reviewed.
- Retry and failure behavior are specified.
- Unit and relevant integration or contract tests are added.
- Observability supports diagnosis of expected failure modes.
- Documentation distinguishes implemented, simulated, and placeholder behavior.

## Related Documents

- `docs/04-api/api-conventions.md`
- `docs/04-api/error-model.md`
- `docs/05-events/topic-design.md`
- `docs/06-data/data-ownership.md`
- `docs/07-domain/concurrency-control.md`
- `docs/08-workflows/README.md`
- `docs/18-validation/architecture-consistency-check.md`
- `docs/18-validation/implemented-vs-simulated.md`