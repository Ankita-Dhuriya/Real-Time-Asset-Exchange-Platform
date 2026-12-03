# Assumptions

## A-001 — Provider Integration

Providers expose APIs or integration mechanisms that can support allocation
requests and status queries.

## A-002 — Asset Identity

Each asset has a globally unique identifier.

## A-003 — Capacity

Capacity can be represented as a non-negative quantity.

## A-004 — Time

All system timestamps are stored and processed in UTC.

## A-005 — Authentication

Users obtain authenticated access tokens through the identity boundary.

## A-006 — Event Delivery

Kafka provides at-least-once event delivery.

Consumers are therefore expected to be idempotent.

## A-007 — Search Consistency

Marketplace search data may be eventually consistent.

Transactional reservation data is authoritative.

## A-008 — Database

PostgreSQL is the authoritative transactional datastore for core business
entities.

## A-009 — Redis

Redis is treated as a cache/coordination layer rather than the primary
source of truth for reservations.

## A-010 — Provider State

Provider systems may temporarily disagree with platform state.

Reconciliation is therefore required.

## A-011 — AI

Forecasting models may produce imperfect predictions.

Transactional workflows must not depend on prediction correctness for
basic safety.

## A-012 — Network

Network communication between distributed components can fail or be
delayed.

## A-013 — Duplicate Requests

Clients may retry requests due to network failures.

Critical APIs therefore require idempotency mechanisms.

## A-014 — Duplicate Events

Consumers may receive duplicate events.

## A-015 — Configuration

Environment-specific secrets are supplied externally and are not committed
to source control.

## A-016 — Production Infrastructure

Production deployment uses managed or highly available infrastructure
where appropriate.