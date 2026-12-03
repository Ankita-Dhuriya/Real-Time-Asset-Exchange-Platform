# Adr 006 Rest Vs Grpc


---

# 7. `docs/adrs/ADR-006-rest-vs-grpc.md`

```markdown
# ADR-006: REST as Primary Synchronous API

## Status

Accepted

## Date

2026-09-28

## Context

The platform needs:

- Public APIs
- Internal service communication
- API documentation
- Easy local development
- Client interoperability
- Debugging and operational visibility

Both REST and gRPC are suitable technologies for service communication.

## Decision

Use REST/HTTP as the primary synchronous API style.

Use Kafka for asynchronous event communication.

The public API is versioned under:

`/api/v1`

Internal service implementations currently expose service-level `/api/...` routes, with the Gateway responsible for public routing.

## Rationale

REST provides:

- Broad client support
- Simple browser/tool integration
- Straightforward Postman testing
- Easy OpenAPI documentation
- Familiar operational tooling
- Lower onboarding cost

## Where gRPC Could Be Introduced

gRPC may be considered later for high-volume internal calls where profiling demonstrates a meaningful performance benefit.

Examples could include:

- High-frequency internal matching
- Specialized provider communication
- Latency-sensitive internal services

It should not be introduced solely because it is technically available.

## Consequences

### Positive

- Simple client integration
- Strong API documentation through OpenAPI
- Easy testing
- Lower operational complexity
- Clear public API contract

### Negative

- More verbose payloads than binary protocols
- HTTP overhead
- Some internal communication may be less efficient than gRPC

## Alternatives Considered

### gRPC Everywhere

Rejected because it would add complexity to public API consumption without a demonstrated need.

### GraphQL

Rejected as the primary API because the system has explicit domain commands and resource-oriented operations.

### REST + gRPC

Possible future evolution, but current architecture favors REST until performance measurements justify additional protocol complexity.