# Data Ownership

# Data Ownership

## Purpose

Define ownership boundaries for business data and establish how services read, modify, publish, and reconcile that data.

Clear ownership reduces accidental coupling, conflicting writes, and ambiguity during incident recovery. Every important business fact should have an authoritative source and an identified owner.

## Ownership Principles

1. Every authoritative business entity has a clearly defined owner.
2. Only the owning service may perform unrestricted authoritative updates to that entity.
3. Other services access owned data through documented APIs or events, subject to the architecture.
4. Derived copies are identified as projections or caches rather than independent sources of truth.
5. Cross-service workflows explicitly handle partial failure.
6. Data access follows authentication, authorization, and tenant or provider boundaries.
7. Ownership changes require a documented migration plan.

## Ownership Matrix

Use the following matrix as a starting point and verify each row against the actual service code and database migrations.

| Data domain | Ownership decision required | Other services' typical access |
|---|---|---|
| Identity and access | Identity service owns applicable identity and access records | Token validation or documented identity APIs |
| Asset inventory | Asset service owns authoritative asset attributes | Asset APIs or asset-change events |
| Marketplace index | Marketplace owns its search projection if implemented as a separate index | Search API |
| Reservation lifecycle | Reservation service owns reservation state if present | Reservation API or lifecycle events |
| Allocation | Allocation service owns allocation decisions and status if present | Allocation API or allocation events |
| Pricing | Pricing capability owns its pricing rules or quote state if separately implemented | Pricing API or documented quote data |
| Notifications | Notification service owns delivery attempts and notification status where persisted | Notification API or events |
| Operational analytics | Analytics capability owns derived analytical records if implemented | Read-oriented analytics APIs |

This matrix is a design aid, not proof that each capability has a separate database or service in the repository.

## Authoritative Versus Derived Data

Authoritative data determines business outcomes. Derived data exists to improve access, search, analysis, or integration.

Examples of potential derived data include:

- Marketplace search documents.
- Cached asset details.
- Aggregated usage statistics.
- Reporting summaries.
- Availability projections.
- Forecasting outputs.

For each derived view, document:

- Its authoritative source.
- How it is updated.
- Expected propagation delay.
- Whether stale data may be served.
- How missing or incorrect records are detected.
- How the view can be rebuilt.
- Whether the view contains sensitive information.

Derived data must not independently override authoritative reservation or capacity state.

## Database Access

Where services share a physical database, logical ownership still matters.

Avoid allowing one service to modify another service's tables directly without an explicit architecture decision. Direct cross-service writes can bypass validation, lifecycle rules, audit behavior, and event publication.

If a shared database is intentional, document:

- Table ownership.
- Allowed read and write paths.
- Transaction boundaries.
- Migration ownership.
- Compatibility expectations.
- Controls preventing unauthorized modifications.

A separate database per service is not a universal requirement; the important requirement is explicit ownership and controlled coupling.

## Cross-Service Workflows

When a workflow spans multiple owners, each service should perform the state transition it owns.

For example, a reservation workflow may need to consult asset availability, create a reservation, coordinate allocation, and publish notifications. The design should specify which operation is authoritative at each step and how it behaves if a downstream operation fails.

Avoid treating a sequence of successful API calls as one atomic transaction unless a real coordination mechanism provides that guarantee.

## Data Contracts

Data shared across boundaries should have an explicit contract.

Contracts should define:

- Field meaning and data type.
- Required and optional fields.
- Identifier semantics.
- Versioning and compatibility.
- Validation rules.
- Privacy classification.
- Error and retry behavior.
- Deprecation policy.

API and event schemas should be reviewed when ownership changes because a seemingly internal database change may affect consumers.

## Ownership Transfer

Transferring ownership of an entity or capability requires a controlled migration.

A typical plan includes:

1. Identify current and target owners.
2. Inventory all readers and writers.
3. Define the new authoritative representation.
4. Plan schema and data migration.
5. Establish compatibility for existing clients.
6. Migrate writes and reads in a controlled order.
7. Reconcile source and target records.
8. Remove obsolete access paths.
9. Update API, event, architecture, and operational documentation.
10. Verify that no unauthorized or stale writer remains.

The migration strategy should include rollback considerations and a clear point at which ownership becomes authoritative in the new location.

## Security and Auditability

Data ownership must align with authorization.

The service responsible for a resource should validate whether the caller may read or modify it. A caller's knowledge of an identifier is not sufficient authorization.

Sensitive operations should generate audit records where required. Audit information should identify the action and relevant context without recording credentials or unnecessary sensitive payloads.

## Review Checklist

- Every authoritative entity has an owner.
- Read and write boundaries are documented.
- Derived views identify their source of truth.
- Cross-service writes are controlled.
- Contracts are versioned and reviewed.
- Partial failure and reconciliation are addressed.
- Ownership changes have a migration plan.
- Authorization and audit requirements are defined.

## Related Documents

- `docs/03-architecture/README.md`
- `docs/06-data/consistency-model.md`
- `docs/06-data/data-model.md`
- `docs/06-data/caching-strategy.md`
- `docs/07-domain/concurrency-control.md`
- `docs/08-workflows/README.md`
- `docs/10-security/trust-boundaries.md`
- `docs/18-validation/architecture-consistency-check.md`