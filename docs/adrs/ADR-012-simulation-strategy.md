# Adr 012 Simulation Strategy


---

# 13. `docs/adrs/ADR-012-simulation-strategy.md`

```markdown
# ADR-012: Simulation Strategy

## Status

Accepted

## Date

2026-09-28

## Context

The platform represents a real-time asset exchange involving external providers and operational conditions that are difficult to reproduce locally.

Examples include:

- Provider APIs
- Network latency
- Provider failures
- Duplicate events
- Database failures
- Kafka failures
- Demand spikes
- Emergency traffic
- Capacity changes

Connecting to real external infrastructure during development would be expensive, unreliable, and unsuitable for repeatable testing.

## Decision

Use deterministic simulation to reproduce realistic operational scenarios.

The simulator is maintained under:

`apps/simulator/`

## Simulated Dimensions

The simulator can model:

- Users
- Assets
- Requests
- Events
- Normal traffic
- Peak traffic
- Burst traffic
- Duplicate events
- Network latency
- Dependency failures
- Database failures

Scenarios are maintained under:

`scenarios/`

Examples include:

- `normal.json`
- `peak.json`
- `burst.json`
- `duplicate-events.json`
- `dependency-failure.json`
- `database-outage.json`
- `broker-outage.json`
- `emergency.json`

## Simulation Goals

Simulation is used to validate:

1. Functional behavior
2. Failure recovery
3. Concurrency handling
4. Capacity correctness
5. Event processing
6. Observability
7. Performance characteristics
8. Operational runbooks

## Determinism

Where practical, simulations should support deterministic seeds.

This allows:

```text
Scenario
   +
Seed
   |
   v
Repeatable Event Stream
   |
   v
Comparable Results