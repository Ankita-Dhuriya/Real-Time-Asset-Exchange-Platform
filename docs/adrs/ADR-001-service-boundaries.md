# Adr 001 Service Boundaries

# ADR-001: Service Boundaries

## Status

Accepted

## Date

2026-09-28

## Context

The Real-Time Asset Exchange platform contains multiple business capabilities with different consistency requirements, scaling characteristics, and ownership boundaries.

The major capabilities are:

- Identity
- Asset management
- Marketplace discovery
- Reservation
- Allocation
- Pricing
- Notification
- Forecasting / AI
- API Gateway

A monolithic service would initially be simpler but would tightly couple:

- Reservation logic
- Search logic
- Pricing rules
- Provider allocation
- AI processing
- Notification workloads

This would make independent scaling, failure isolation, and ownership more difficult.

At the same time, excessive microservice decomposition would create unnecessary network calls and operational complexity.

## Decision

Use domain-oriented service boundaries.

The platform is divided into:

| Service | Primary responsibility |
|---|---|
| Gateway | API entry point, routing, authentication filters, rate limiting |
| Identity | Users, authentication, roles |
| Asset | Assets, capacity, availability |
| Marketplace | Search and discovery |
| Reservation | Reservation lifecycle and capacity correctness |
| Allocation | Concrete resource assignment |
| Pricing | Price calculation and quotes |
| Notification | Customer/provider notifications |
| Forecasting | Demand forecasting and anomaly detection |

Each service owns its business logic and should avoid directly modifying another service's domain state.

## Architectural Rule

A service may consume another service's events or invoke its APIs where necessary, but it should not directly modify another service's database tables.

## Consequences

### Positive

- Clear domain ownership
- Independent scaling
- Failure isolation
- Easier reasoning about business responsibilities
- Enables event-driven integration
- Allows different implementation technologies where justified

### Negative

- More deployment units
- Network communication
- Distributed failure modes
- More observability requirements
- Eventual consistency between derived systems
- More complex testing

## Alternatives Considered

### Modular Monolith

Would simplify deployment and transactions but reduce independent scalability and make provider/event/AI boundaries less explicit.

### Fully Distributed Microservices

Would create more operational overhead than necessary.

### Decision

Use a pragmatic service-oriented architecture with a limited number of meaningful business boundaries.

## Implementation

Current repository:

- `services/gateway`
- `services/identity`
- `services/asset`
- `services/marketplace`
- `services/reservation`
- `services/allocation`
- `services/pricing`
- `services/notification`
- `services/forecasting`

The architecture should evolve only when a real domain or scaling boundary justifies additional decomposition.