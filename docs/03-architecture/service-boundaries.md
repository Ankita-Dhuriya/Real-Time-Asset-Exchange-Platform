# Service Boundaries

## 1. Boundary Philosophy

A service should own a cohesive business capability, its authoritative state,
and its associated business invariants.

- **No cross-service database reads or writes**: A service never queries another
  service's tables directly. Cross-service state sharing happens through
  asynchronous domain events, read projections, or explicit service APIs.
- **Single writer per invariant**: Every business invariant (such as preventing
  double-booking of capacity or enforcing pricing rules) is enforced inside the
  single service that owns that invariant.

---

## 2. Data Ownership by Service

| Service | Authoritative Data Owned | Non-Authoritative / Derived Data Used |
|---|---|---|
| **Identity Service** (`:8081`) | User, provider, and operator accounts; roles and permissions | Session/token cache in Redis |
| **Asset Service** (`:8082`) | Asset definitions, total/base capacity, availability windows, provider-asset mappings | Publishes asset & capacity events to Kafka |
| **Marketplace Service** (`:8083`) | Discovery/catalog presentation state and listing view projections | OpenSearch search index; Redis read cache (populated from Kafka events) |
| **Reservation Service** (`:8084`) | Reservations, reservation lifecycle state, locked/reserved capacity allocations, transactional outbox records | Redis idempotency keys; consumes capacity/pricing events via Kafka |
| **Allocation Service** (`:8085`) | External provider allocation attempts, provider fulfillment state, reconciliation state | External Provider APIs; Kafka events |
| **Pricing Service** (`:8086`) | Pricing rules, rate cards, dynamic price quotes/calculations | Consumes demand/asset events via Kafka |
| **Notification Service** (`:8087`) | Delivery logs, user notification preferences, retry/dead-letter state | Consumes domain events via Kafka; delivers to User & Provider |
| **Forecasting / AI Service** (`:8088`) | Demand forecasts, utilization predictions, model run metadata | Consumes historical/operational events via Kafka (no direct DB access) |

---

## 3. Core Service Boundaries

### Asset Boundary
Owns:
- Asset catalog definitions and metadata
- Base capacity and availability schedules
- Provider-to-asset relationships and onboarding state

Does **not** own:
- Live reservation holds or customer booking lifecycle (owned by **Reservation Service**)
- Search ranking/indexing (owned by **Marketplace Service**)

### Reservation Boundary
Owns:
- Reservation records and state transitions (`PENDING`, `CONFIRMED`, `CANCELLED`, `EXPIRED`)
- Capacity reservation locks and transactional outbox entries
- Idempotency enforcement for booking mutations

### Allocation & External Provider Boundary
Owns:
- Mapping confirmed reservations/allocations to external provider fulfillment workflows
- Tracking asynchronous external provider responses and reconciliation state

Corrected dependency rule:
- **Forecasting Service** must not read `PostgreSQL` directly; it builds analytical/forecasting state from **Kafka** events so analytical queries cannot contend with transactional workloads or bypass service boundaries.