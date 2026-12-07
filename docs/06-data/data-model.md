# Data Model

# Data Model

## Purpose

Describe the approach to modeling the core business entities of the Real-Time Asset Exchange platform and maintaining consistent relationships between them.

The actual schema is defined by the repository's database migrations and persistence code. This document describes the concepts that the schema should make explicit; it does not replace migration files or claim that every conceptual field exists in the current implementation.

## Modeling Principles

- Give each business entity a stable identifier.
- Represent lifecycle state explicitly.
- Define ownership and authorization boundaries.
- Use database constraints to protect invariants that the database can enforce.
- Avoid storing the same authoritative fact independently in multiple places without a synchronization strategy.
- Use appropriate indexes for actual query patterns.
- Define retention and deletion rules for business and audit records.
- Keep derived search and analytics structures distinguishable from authoritative records.

## Core Conceptual Entities

### Asset

Represents an item or unit of capacity offered for exchange or reservation.

Potential attributes include:

- Asset identifier.
- Provider or owner identifier.
- Asset type or category.
- Descriptive attributes.
- Availability or lifecycle state.
- Creation and update timestamps.
- Version or revision, where concurrency control requires it.

The exact fields depend on the project's implemented domain and API contracts.

### Provider

Represents the party that supplies assets or controls relevant inventory.

Potential relationships include a provider owning or managing multiple assets. Authorization rules should prevent one provider from modifying another provider's inventory without explicit permission.

### Reservation

Represents a time-bounded or otherwise constrained claim on an asset or capacity.

Potential attributes include:

- Reservation identifier.
- Requesting principal or tenant identifier, where applicable.
- Asset or capacity-scope identifier.
- Requested interval or quantity.
- Lifecycle status.
- Creation time.
- Expiration time, if reservations expire.
- Idempotency reference, where supported.
- Version or concurrency token, where required.

Reservation status transitions and capacity effects must be defined by the domain workflow.

### Allocation

Represents the assignment of available capacity to a reservation or another approved request.

The model should make it possible to determine which reservation and asset or capacity scope the allocation concerns, the allocation's state, and any relevant timestamps.

The relationship must be consistent with the allocation service's actual contract and persistence design.

### Pricing or Quote

Represents pricing information or a price offered for a defined request.

If quotes are persisted, define the inputs used to calculate them, the currency and units, their validity period, and whether later pricing changes affect an existing quote.

Do not treat an estimate as a binding quote unless the business rules and API contract establish that behavior.

### Event or Outbox Record

If the implementation stores event-processing or outbox records, define their relationship to the business transaction, event identity, publication state, and retention requirements.

An outbox is an architectural option, not an assumed implementation detail.

## Entity Relationships

The schema should explicitly document the relationships that are present in the implemented model.

Examples of relationships to evaluate include:

- Provider to asset.
- Asset to reservation.
- Reservation to allocation.
- Reservation to relevant pricing or quote records.
- Business entity to audit history, where required.
- Outbox record to the transaction or aggregate that generated it, if an outbox exists.

Use foreign keys or equivalent integrity controls where appropriate. If a relationship crosses service boundaries, document how the reference is validated and reconciled.

## Identifiers

Identifiers should be stable for the entity's lifetime and should not expose secrets or sensitive business information.

The system should define:

- Identifier format.
- Uniqueness scope.
- Generation mechanism.
- Public versus internal identifier usage.
- Validation rules.
- Behavior when a referenced entity is missing.

Do not rely on client-generated identifiers as proof that a request is authorized or valid.

## Lifecycle State

Lifecycle state should be modeled explicitly rather than inferred from a collection of loosely related flags.

For example, a reservation may move through requested, confirmed, cancelled, expired, or allocated states if those states are supported by the domain. The actual allowed states and transitions must be defined in the implementation and domain documentation.

A state transition should validate its preconditions and enforce the associated capacity changes.

## Constraints and Indexes

Use database constraints where they can protect critical invariants, including:

- Primary-key uniqueness.
- Foreign-key integrity.
- Required fields.
- Valid constrained values.
- Uniqueness of a business key where required.
- Conditional uniqueness or exclusion rules where supported and appropriate.

Indexes should be based on observed query patterns, including asset lookups, provider filtering, reservation status, expiration processing, and allocation retrieval where those queries exist.

Do not add indexes without considering write overhead, storage, and query plans.

## Time and Money

Use consistent time semantics and document whether timestamps represent creation time, business occurrence time, expiration time, or processing time.

For time-bounded reservations, define interval semantics explicitly, including whether an endpoint is inclusive or exclusive. Consistent interval rules help prevent overlapping reservations from consuming the same capacity.

Represent monetary amounts with an appropriate decimal or integer-minor-unit strategy. Define currency and rounding behavior rather than relying on binary floating-point calculations for financial values.

## Schema Evolution

Schema changes should be made through versioned migrations when that is the repository's established approach.

A migration should consider:

- Existing data.
- Backward compatibility with deployed code.
- Index creation cost.
- Locking and deployment impact.
- Rollback feasibility.
- Data backfill.
- Tests and validation.
- Updates to API and event contracts.

Avoid combining a destructive schema change with a code deployment unless the rollout strategy explicitly supports it.

## Data Retention and Deletion

Define which records must be retained for business operations, auditing, reconciliation, or legal obligations.

Deletion should account for related records, event history, search projections, caches, and backups. Where records must remain for audit or reconciliation, use the documented retention approach rather than deleting them without a trace.

## Validation Checklist

- The conceptual model matches database migrations.
- Relationships have clear ownership.
- Lifecycle states and transitions are documented.
- Critical constraints are enforced.
- Query patterns have appropriate indexes.
- Time and money semantics are explicit.
- Schema migrations are tested.
- Retention and deletion rules are documented.
- Derived data can be rebuilt or reconciled where required.

## Related Documents

- `docs/06-data/data-ownership.md`
- `docs/06-data/consistency-model.md`
- `docs/07-domain/asset-management.md`
- `docs/07-domain/capacity-management.md`
- `docs/07-domain/concurrency-control.md`
- `docs/18-validation/architecture-consistency-check.md`