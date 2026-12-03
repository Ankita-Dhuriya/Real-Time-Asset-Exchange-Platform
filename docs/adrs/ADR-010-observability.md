# Adr 010 Observability


---

# 11. `docs/adrs/ADR-010-observability.md`

```markdown
# ADR-010: Centralized Observability

## Status

Accepted

## Date

2026-09-28

## Context

The platform is distributed across multiple services and asynchronous infrastructure.

A single request can cross:

```text
Gateway
  |
Reservation
  |
PostgreSQL
  |
Kafka
  |
Allocation
  |
Provider