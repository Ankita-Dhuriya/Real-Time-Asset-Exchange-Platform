# Adr 004 Redis


---

# 5. `docs/adrs/ADR-004-redis.md`

```markdown
# ADR-004: Redis for Cache and Fast-Access Workloads

## Status

Accepted

## Date

2026-09-28

## Context

Several workloads benefit from low-latency access:

- Marketplace search results
- Repeated availability queries
- Idempotency records
- Short-lived pricing information
- Frequently accessed derived data

Using PostgreSQL for every read can increase database load unnecessarily.

However, Redis must not become the authoritative source for reservation correctness.

## Decision

Use Redis as a supporting data store for:

- Caching
- Short-lived data
- Idempotency acceleration
- Rate limiting where appropriate
- Frequently accessed derived information

## Cache Rule

Redis data must always be considered disposable unless a specific architectural decision explicitly states otherwise.

If Redis is unavailable, the system should degrade toward authoritative systems where practical.

For example:

```text
Redis available
      |
      v
Fast cached lookup

Redis unavailable
      |
      v
PostgreSQL / authoritative fallback