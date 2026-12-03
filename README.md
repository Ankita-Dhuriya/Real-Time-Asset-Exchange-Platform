[README.md](https://github.com/user-attachments/files/35810525/README.md)
# Readme

# Real-Time Asset Exchange

A production-oriented distributed platform for real-time asset discovery, reservation, allocation, pricing, and operational intelligence.

The project models a high-throughput asset marketplace where users and businesses can discover assets, evaluate availability, reserve capacity, and receive dynamically calculated pricing while the platform coordinates inventory, allocation, events, notifications, and forecasting.

The repository is intentionally designed as a portfolio-grade system demonstrating the engineering, product, and project-management concerns involved in building a large-scale distributed platform.

---

## Table of Contents

- [1. Project Overview](#1-project-overview)
- [2. Problem Statement](#2-problem-statement)
- [3. Product Scope](#3-product-scope)
- [4. Core Capabilities](#4-core-capabilities)
- [5. Architecture](#5-architecture)
- [6. Repository Structure](#6-repository-structure)
- [7. Technology Stack](#7-technology-stack)
- [8. Domain Model](#8-domain-model)
- [9. Reservation and Concurrency Model](#9-reservation-and-concurrency-model)
- [10. Event-Driven Architecture](#10-event-driven-architecture)
- [11. AI Capabilities](#11-ai-capabilities)
- [12. Local Development](#12-local-development)
- [13. Environment Configuration](#13-environment-configuration)
- [14. Running the Platform](#14-running-the-platform)
- [15. Testing](#15-testing)
- [16. API Documentation](#16-api-documentation)
- [17. Observability](#17-observability)
- [18. Reliability Principles](#18-reliability-principles)
- [19. Security](#19-security)
- [20. Infrastructure](#20-infrastructure)
- [21. Implementation Status](#21-implementation-status)
- [22. Engineering Decisions](#22-engineering-decisions)
- [23. Project Management](#23-project-management)
- [24. Git Workflow](#24-git-workflow)
- [25. Development Principles](#25-development-principles)
- [26. License](#26-license)

---

# 1. Project Overview

Real-Time Asset Exchange is a distributed platform for managing and exchanging access to constrained physical or logical assets.

The platform is designed around a central business problem:

> Multiple users may attempt to discover, reserve, allocate, and consume the same finite asset capacity concurrently.

Examples of assets that can be represented by the platform include:

- vehicles
- drones
- compute resources
- storage capacity
- equipment
- delivery capacity
- industrial resources
- rental inventory
- infrastructure capacity

The system focuses on the engineering challenges that emerge when availability changes continuously and reservation correctness is more important than simply returning fast responses.

The primary architectural goals are:

1. Correctness under concurrency.
2. Explicit transactional boundaries.
3. Idempotent APIs and event processing.
4. Event-driven service communication.
5. Horizontal scalability.
6. Observable distributed workflows.
7. Fault isolation.
8. Clear separation between synchronous commands and asynchronous events.
9. Production-oriented security boundaries.
10. Realistic local simulation of external dependencies.

---

# 2. Problem Statement

Traditional inventory applications often assume that availability is relatively static.

Real-time asset exchange systems cannot make that assumption.

Assets may:

- become available unexpectedly;
- become unavailable because of failures;
- be reserved by multiple users simultaneously;
- expire from temporary holds;
- be allocated to different requests;
- change price according to demand;
- generate operational events;
- become temporarily disconnected;
- require notification delivery;
- produce telemetry or utilization signals.

The most important invariant is therefore:

> The platform must never confirm more capacity than is actually available.

This creates several distributed-systems challenges:

- concurrent reservation attempts;
- duplicate client requests;
- retries after network failures;
- stale availability information;
- event duplication;
- event ordering;
- consumer restarts;
- cache invalidation;
- partial failures;
- temporary dependency outages;
- reservation expiration;
- allocation conflicts;
- dynamic pricing;
- high-volume event ingestion.

This project uses those challenges as first-class architectural concerns rather than treating them as implementation details.

---

# 3. Product Scope

## 3.1 Primary Users

The platform supports several conceptual user groups.

### Consumers

Users who:

- search for assets;
- inspect availability;
- request reservations;
- cancel reservations;
- receive notifications.

### Asset Operators

Organizations responsible for:

- registering assets;
- maintaining asset state;
- controlling availability;
- reviewing utilization;
- managing operational exceptions.

### Platform Operators

Internal teams responsible for:

- monitoring system health;
- handling failures;
- reviewing reservation conflicts;
- managing pricing policies;
- investigating anomalies;
- operating the platform.

### Product and Business Teams

Teams interested in:

- demand trends;
- utilization;
- conversion;
- reservation success rate;
- pricing behavior;
- capacity planning;
- operational forecasting.

---

# 4. Core Capabilities

The platform is decomposed into bounded services.

| Capability | Service |
|---|---|
| API entry point | Gateway |
| Authentication and identity | Identity |
| Asset lifecycle | Asset |
| Asset discovery | Marketplace |
| Reservation lifecycle | Reservation |
| Resource assignment | Allocation |
| Dynamic pricing | Pricing |
| User notifications | Notification |
| Demand forecasting | Forecasting |
| Load and behavior simulation | Simulator |

---

## 4.1 Gateway

The gateway provides the external API boundary.

Responsibilities include:

- request routing;
- authentication enforcement;
- correlation ID propagation;
- request validation;
- rate limiting boundaries;
- standardized error handling;
- API observability.

The gateway should remain intentionally thin.

Business logic belongs in domain services rather than the gateway.

---

## 4.2 Identity

The identity service manages:

- users;
- credentials;
- authentication;
- authorization information;
- roles;
- token validation boundaries.

The service provides identity context consumed by downstream services.

---

## 4.3 Asset

The asset service owns the lifecycle of assets.

Responsibilities include:

- asset registration;
- asset metadata;
- asset state;
- asset availability;
- asset status transitions;
- operational attributes.

The asset service is the authoritative owner of asset lifecycle state.

---

## 4.4 Marketplace

The marketplace provides asset discovery.

Responsibilities include:

- searching assets;
- filtering;
- availability-oriented queries;
- sorting;
- search indexing;
- read-optimized access patterns.

Marketplace data may be eventually consistent with transactional state.

The reservation service remains authoritative for reservation correctness.

---

## 4.5 Reservation

Reservation is the transactional heart of the platform.

Responsibilities include:

- creating reservations;
- validating availability;
- acquiring capacity;
- reservation state transitions;
- expiration;
- cancellation;
- idempotency;
- concurrency protection;
- reservation events.

The reservation service must protect the core invariant:

> A confirmed reservation cannot consume capacity that has already been committed elsewhere.

---

## 4.6 Allocation

Allocation determines how reserved capacity is assigned to concrete assets or resources.

Responsibilities include:

- allocation decisions;
- assignment;
- reassignment;
- allocation conflicts;
- allocation lifecycle;
- operational events.

Allocation can consume reservation events asynchronously while maintaining its own consistency boundaries.

---

## 4.7 Pricing

The pricing service calculates prices based on configurable business inputs.

Potential inputs include:

- current demand;
- historical demand;
- asset utilization;
- time;
- capacity;
- market conditions;
- pricing policies.

Pricing is deliberately separated from reservation correctness.

A price calculation must never be allowed to compromise inventory integrity.

---

## 4.8 Notification

The notification service handles asynchronous user communication.

Examples include:

- reservation confirmation;
- reservation expiration;
- cancellation;
- allocation updates;
- operational notifications.

External push providers are represented through a local simulation boundary where appropriate.

---

## 4.9 Forecasting

The forecasting service provides AI-assisted operational intelligence.

Initial capabilities include:

- demand forecasting;
- anomaly detection;
- utilization analysis.

The service is intentionally isolated from transactional reservation paths.

AI predictions may influence recommendations or planning but must not bypass transactional business rules.

---

# 5. Architecture

The platform follows a service-oriented, event-driven architecture.

```text
                         ┌─────────────────────┐
                         │      Web App        │
                         │ React + TypeScript  │
                         └──────────┬──────────┘
                                    │
                                    ▼
                         ┌─────────────────────┐
                         │       Gateway       │
                         └──────────┬──────────┘
                                    │
              ┌─────────────────────┼─────────────────────┐
              │                     │                     │
              ▼                     ▼                     ▼
       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
       │   Identity  │       │ Marketplace │       │   Asset     │
       └─────────────┘       └──────┬──────┘       └──────┬──────┘
                                    │                     │
                                    │                     │
                                    └──────────┬──────────┘
                                               ▼
                                      ┌─────────────────┐
                                      │   Reservation   │
                                      └────────┬────────┘
                                               │
                                               ▼
                                      ┌─────────────────┐
                                      │     Kafka       │
                                      └───────┬─────────┘
                                              │
                     ┌────────────────────────┼────────────────────────┐
                     │                        │                        │
                     ▼                        ▼                        ▼
              ┌─────────────┐         ┌─────────────┐         ┌─────────────┐
              │  Allocation │         │   Pricing   │         │ Notification│
              └─────────────┘         └─────────────┘         └─────────────┘
                                                                      │
                                                                      ▼
                                                               External Provider
                                                                  (Simulated)

                     ┌─────────────────────────────────────────────┐
                     │             Forecasting / AI                │
                     │       Demand Forecast + Anomaly Detection   │
                     └─────────────────────────────────────────────┘
