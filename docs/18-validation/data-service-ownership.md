# Data Service Ownership

# Data and Service Ownership

## 1. Purpose

Define how authoritative data ownership is documented and validated across the Real-Time Asset Exchange.

Clear ownership prevents conflicting writes, duplicated business rules, inconsistent lifecycle transitions, and ambiguity about which service is responsible for correcting data.

This document defines the ownership model and validation procedure. The actual service-to-entity assignments must be confirmed against the repository implementation.

## 2. Core Principles

1. Each authoritative business entity should have a clearly identified owner.
2. The owning service is responsible for validating changes to its state.
3. Other services should use approved interfaces to request changes.
4. Read-optimized copies may exist, but their authority and freshness must be documented.
5. Cross-service workflows must define coordination and consistency expectations.
6. Data ownership does not automatically imply exclusive physical access to every copy of the data.
7. Ownership and access-control rules should be independently validated.

## 3. Authoritative Data Versus Derived Data

### Authoritative data

Authoritative data represents the accepted state maintained by the responsible domain.

Examples may include:

- Asset lifecycle state.
- Reservation state.
- Capacity commitments.
- Allocation decisions.
- Pricing rules or accepted pricing records.

The exact owner and persistence mechanism for each entity must be verified.

### Derived data

Derived data is created from authoritative sources for a specific purpose.

Examples include:

- Search indexes.
- Cached representations.
- Aggregated analytics.
- Forecast inputs and outputs.
- Reporting projections.

Derived data may be stale or rebuildable. Its freshness guarantees, update mechanism, and recovery process must be documented.

## 4. Ownership Matrix

Use the following matrix as the starting point for validation. It is a proposed domain mapping, not a verified inventory of existing tables or service implementations.

| Domain entity or data | Candidate owner | Validation requirement |
|---|---|---|
| Asset lifecycle and metadata | Asset service | Verify lifecycle transitions and authoritative persistence |
| Search documents and index metadata | Marketplace/search component | Verify index source, freshness, and rebuild process |
| Reservation lifecycle | Reservation component | Verify state-machine ownership and transaction boundaries |
| Capacity commitments | Reservation or designated capacity owner | Verify one authoritative enforcement mechanism |
| Allocation records | Allocation component | Verify ownership of allocation decisions and state |
| Pricing rules and calculations | Pricing component | Verify pricing authority, units, and calculation semantics |
| Notification delivery status | Notification component | Verify delivery-state ownership and retry behavior |
| Identity and access data | Identity component | Verify principal, role, and authorization ownership |
| Payment records | Unconfirmed until implementation is inspected | Verify placeholder status, persistence, and payment-state ownership |
| Model artifacts and evaluation metadata | AI/model lifecycle component, if implemented | Verify artifact provenance and access controls |

If a domain is implemented within a combined service, document the actual owner rather than forcing the code into the proposed mapping.

## 5. Service Ownership Responsibilities

An owning service should be responsible for:

- Defining its entity's valid states.
- Validating domain-specific updates.
- Enforcing invariants.
- Managing local persistence transactions.
- Exposing documented interfaces.
- Publishing required domain events, where applicable.
- Maintaining relevant tests.
- Documenting recovery and reconciliation behavior.
- Protecting sensitive data.
- Providing diagnostic information.

Other services may request changes or maintain projections, but should not independently redefine the owning service's business rules.

## 6. Cross-Service Data Access

Cross-service data access should use an explicit integration contract.

Possible patterns include:

- Synchronous API calls.
- Domain events.
- Read-only projections.
- Search indexes.
- Caches with documented freshness rules.

The appropriate pattern depends on the consistency, latency, and availability requirements of the workflow.

Direct database access by multiple services may be acceptable in narrowly defined cases, but it weakens ownership boundaries unless access permissions, write authority, schema coupling, and migration coordination are explicitly controlled.

## 7. Consistency Requirements

Document consistency requirements per entity and workflow.

Questions to answer include:

- Which state changes must be atomic?
- Which updates may become visible asynchronously?
- What is the maximum acceptable staleness?
- How are concurrent writes coordinated?
- How are duplicate requests handled?
- How are failed event publications recovered?
- How are derived views rebuilt?
- How are conflicting updates detected?

Do not assume that a single database, a message broker, or a cache automatically provides end-to-end consistency.

## 8. Reservation and Capacity Ownership

Reservation workflows require particularly clear ownership.

The implementation must establish:

- Which component authoritatively decides whether capacity is available.
- Which transaction or concurrency mechanism protects capacity.
- How reservation creation affects available capacity.
- How cancellation and expiration release capacity.
- How duplicate requests are handled.
- How partial failures are reconciled.
- Whether allocation changes reservation or capacity state.

Search results and cached availability should not independently authorize a reservation unless the authoritative capacity mechanism validates the operation.

## 9. Search and Cache Ownership

Search indexes and caches should be treated as derived representations unless the architecture explicitly assigns them a different role.

Document:

- The authoritative source.
- The update mechanism.
- The expected freshness.
- Cache invalidation or refresh behavior.
- Handling of missed events.
- Reconciliation and rebuild procedures.
- Behavior when derived data is unavailable.

A successful search response does not prove that the returned availability is still valid for a state-changing operation.

## 10. Data Ownership Validation Procedure

### Step 1: Inventory persisted entities

Inspect database migrations, repositories, data-access code, and schemas.

### Step 2: Identify writers

Determine which service or code path can create, update, or delete each entity.

### Step 3: Confirm authoritative ownership

Compare actual write paths with the documented domain boundaries.

### Step 4: Identify derived copies

Inspect caches, search indexes, event projections, and analytics datasets.

### Step 5: Validate access controls

Check which services can access each store and whether those permissions match their responsibilities.

### Step 6: Trace cross-service workflows

Follow changes across APIs, transactions, and events.

### Step 7: Validate recovery

Determine how derived state is rebuilt and how inconsistent state is detected or corrected.

### Step 8: Record discrepancies

Assign owners and follow-up actions for unclear or conflicting ownership.

## 11. Ownership Finding Categories

| Category | Meaning |
|---|---|
| Confirmed | Ownership is supported by implementation and documentation |
| Ambiguous | Multiple components appear to own the same authoritative state |
| Conflicting writers | Multiple write paths can modify state without a clear ownership rule |
| Undocumented projection | Derived data exists without clear source or freshness rules |
| Unverified | Available evidence is insufficient |
| Accepted exception | A documented and approved deviation exists |

## 12. Required Evidence

Useful evidence includes:

- Database migrations and constraints.
- Repository and persistence implementations.
- Service interfaces.
- API and event contracts.
- Transaction boundaries.
- Access-control configuration.
- Integration and concurrency tests.
- Reconciliation or rebuild procedures.
- Runtime observations, where available.

A table name or service directory alone is insufficient to establish ownership.

## 13. Completion Criteria

The ownership review is complete for the stated scope when:

- Important persisted entities are inventoried.
- Each authoritative entity has a documented owner.
- Write paths and access permissions have been reviewed.
- Derived copies have documented source and freshness rules.
- Cross-service consistency requirements are recorded.
- Critical ownership conflicts are resolved or explicitly accepted.
- Validation evidence and unresolved gaps are documented.

## 14. Maintenance

Revisit ownership when services are split or consolidated, data stores change, new projections are introduced, or domain workflows change.

Keep this document consistent with the data model, consistency model, architecture documentation, API traceability, and event traceability documents.