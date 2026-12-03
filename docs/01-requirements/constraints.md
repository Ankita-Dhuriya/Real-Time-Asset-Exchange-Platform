# Constraints

## Technical Constraints

### C-001 — JVM Stack

Core JVM services use:

- Java 21
- Kotlin 2.1.10
- Spring Boot 3.4.4

### C-002 — Python AI Stack

Simulator and forecasting components use Python.

### C-003 — PostgreSQL

PostgreSQL 16+ is the primary relational database.

### C-004 — Kafka

Kafka is the primary event-streaming infrastructure.

### C-005 — Redis

Redis is used for caching and distributed coordination.

### C-006 — OpenSearch

OpenSearch is used for marketplace-oriented search.

### C-007 — Kubernetes

Production-style orchestration is Kubernetes-oriented.

## Architectural Constraints

### C-008 — Service Boundaries

Business domains should remain separated.

### C-009 — Reservation Authority

Reservation correctness must be enforced by the reservation/transactional
layer rather than by marketplace search.

### C-010 — Eventual Consistency

Search and downstream projections may be eventually consistent.

### C-011 — Idempotency

External retries cannot be assumed to occur only once.

### C-012 — Provider Abstraction

Provider-specific implementation details should not leak into core
allocation logic.

## Security Constraints

### C-013 — Secret Management

Secrets must not be hardcoded into production source code.

### C-014 — Sensitive Logging

Credentials, tokens, and payment-sensitive information must not appear in
logs.

## Product Constraints

### C-015 — Generic Asset Model

The first version must support multiple asset categories without building
deep domain-specific workflows for every category.

### C-016 — Payment Scope

Payment processing is represented as an integration boundary rather than a
complete payment platform.

## AI Constraints

### C-017 — AI Is Advisory

AI output must not bypass transactional safety mechanisms.

### C-018 — Model Failure

The platform must continue core transactional operations if the forecasting
service is unavailable.

## Operational Constraints

### C-019 — Local Development

The system should support local infrastructure through Docker-based
development.

### C-020 — Test Isolation

Load, stress, chaos, and failure tests should be executed against
controlled environments.