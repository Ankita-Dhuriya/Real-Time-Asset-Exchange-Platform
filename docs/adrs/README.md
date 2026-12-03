# Readme

# Architecture Decision Records

## Purpose

This directory contains the Architecture Decision Records (ADRs) for the Real-Time Asset Exchange platform.

ADRs document significant architectural decisions, the context behind those decisions, alternatives considered, and the consequences of each decision.

The objective is to ensure that architectural decisions remain:

- Explicit
- Traceable
- Reviewable
- Reversible where practical
- Connected to implementation
- Understandable by future contributors

---

## ADR Index

| ADR | Decision |
|---|---|
| ADR-001 | Service boundaries |
| ADR-002 | PostgreSQL as transactional system of record |
| ADR-003 | Kafka as event backbone |
| ADR-004 | Redis for caching and supporting fast-access workloads |
| ADR-005 | OpenSearch for marketplace search |
| ADR-006 | REST as primary synchronous API instead of gRPC |
| ADR-007 | Idempotency for externally retried operations |
| ADR-008 | At-least-once event delivery |
| ADR-009 | Kubernetes as deployment platform |
| ADR-010 | Centralized observability |
| ADR-011 | AI-based demand forecasting |
| ADR-012 | Simulation strategy |

---

## ADR Status Vocabulary

| Status | Meaning |
|---|---|
| Proposed | Decision is being evaluated |
| Accepted | Decision is approved and forms part of the architecture |
| Superseded | Replaced by another ADR |
| Deprecated | No longer recommended |
| Rejected | Considered but explicitly not selected |

Most ADRs in this project are **Accepted**.

---

## Decision Principles

The following principles guide architectural decisions:

1. PostgreSQL remains authoritative for transactional correctness.
2. Search systems must not become transactional authorities.
3. Reservation correctness must be deterministic.
4. Distributed operations must be idempotent.
5. Event processing assumes at-least-once delivery.
6. Derived systems must be rebuildable.
7. External provider dependencies must be isolated.
8. AI must remain advisory rather than transactional authority.
9. Failure scenarios must have explicit recovery paths.
10. Architecture should remain understandable before optimization is introduced.

---

## Current vs Intended Implementation

Some ADRs describe the target production architecture while the repository currently contains simplified implementations or scaffolding.

Examples include:

- In-memory repositories in several services
- Simulated provider adapters
- Simulated model registry
- Lightweight JWT implementation
- Event publishing abstractions without a fully wired transactional outbox
- Production infrastructure placeholders

These differences are intentionally documented rather than hidden.

The ADRs therefore describe both the architectural decision and its implementation maturity.