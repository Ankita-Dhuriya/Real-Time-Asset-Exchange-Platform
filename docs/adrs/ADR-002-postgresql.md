# Adr 002 Postgresql

# ADR-002: PostgreSQL as Transactional System of Record

## Status

Accepted

## Date

2026-09-28

## Context

The platform requires strong transactional guarantees for:

- Reservations
- Capacity
- Allocations
- Users
- Providers
- Assets
- Availability
- Pricing rules
- Idempotency records
- Audit events

The most important correctness requirement is preventing invalid reservations and double allocation of capacity.

Search indexes, caches, and event streams cannot independently guarantee these invariants.

## Decision

Use PostgreSQL as the authoritative transactional database.

PostgreSQL is responsible for durable business state and transactional invariants.

The platform uses:

- PostgreSQL 16+
- UUID identifiers
- UTC `TIMESTAMPTZ`
- `NUMERIC(19,4)` for monetary values
- Foreign keys
- Check constraints
- Unique constraints
- Explicit transaction boundaries
- Row-level locking where required

## Reservation Concurrency

Reservation operations should use database transactions and row-level locking.

Conceptually:

```sql
BEGIN;

SELECT *
FROM capacity
WHERE asset_id = ?
FOR UPDATE;

-- Validate available capacity

UPDATE capacity
SET available_capacity = available_capacity - ?
WHERE asset_id = ?;

INSERT INTO reservations (...);

COMMIT;