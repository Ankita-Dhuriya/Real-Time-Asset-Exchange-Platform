# Asset Management

# Asset Management

## Purpose

Define the domain rules and lifecycle considerations for managing assets offered through the Real-Time Asset Exchange platform.

Asset management covers the authoritative description of an asset, its ownership or provider association, its lifecycle state, and the rules governing changes to its attributes and availability.

The actual asset fields, endpoints, and state transitions must match the repository's API definitions, service code, and database migrations.

## Domain Responsibilities

The asset-management capability should define:

- Asset creation and identification.
- Provider or owner association.
- Required and optional asset attributes.
- Attribute validation.
- Asset lifecycle state.
- Update permissions.
- Removal or retirement rules.
- Interactions with reservations and allocations.
- Publication of relevant changes to dependent systems.

The owning service should enforce these rules server-side.

## Asset Identity

Every asset should have a stable identifier that remains consistent across updates.

The system should distinguish between:

- The internal asset identifier.
- Any provider-specific external identifier.
- Human-readable names or labels.
- Search attributes used for discovery.

A display name should not be treated as a unique identifier unless the business rules explicitly require it.

Validate uniqueness at the correct scope, such as globally or within a provider, according to the actual domain requirements.

## Asset Attributes

Asset attributes should be typed, validated, and documented.

Potential attribute categories include:

- Descriptive information.
- Asset type or category.
- Provider association.
- Operational status.
- Location or service region, if relevant to the domain.
- Capacity-related attributes.
- Creation and update timestamps.
- Version or revision information.

These are examples of attribute categories. The implemented schema determines the actual fields.

Avoid accepting arbitrary client-provided fields without a defined schema and validation policy. Uncontrolled attributes can create inconsistent data, unsafe filtering, and difficult schema evolution.

## Lifecycle State

Asset lifecycle state should be explicit.

Possible conceptual states include:

- Draft or pending publication.
- Active.
- Temporarily unavailable.
- Suspended.
- Retired.

The project should define the actual state set and allowed transitions. Not every system needs every state.

A transition should validate:

1. The current state.
2. The requested action.
3. The caller's permissions.
4. Relevant business constraints.
5. Any outstanding reservation or allocation dependencies.
6. The required persistence and event behavior.

Avoid changing an asset to an unavailable or retired state without defining what happens to existing reservations.

## Provider Authorization

Provider-scoped assets require server-side access checks.

The system should ensure that:

- A provider can modify only assets it is authorized to manage.
- Read access follows the applicable visibility rules.
- Administrative overrides are explicitly permissioned and audited.
- Client-supplied provider IDs cannot bypass the authenticated caller's scope.
- Search and cache layers preserve the same access boundaries.

## Inventory and Availability

Asset metadata and available capacity are related but distinct concepts.

An asset may exist and be active while having no capacity available for a particular interval. Conversely, a marketplace projection may display an asset as available even though a recent reservation has consumed its capacity.

The authoritative reservation or capacity workflow must make the final availability decision. Asset metadata and search results should not replace concurrency-safe capacity validation.

## Updates and Concurrency

Concurrent updates can occur when providers, administrators, and automated processes modify the same asset.

Where lost updates would be harmful, use a defined concurrency mechanism such as optimistic versioning or conditional updates.

The API should specify how stale writes are reported. Clients may need to refresh the asset and reapply their changes.

## Search and Event Publication

Asset changes may need to update a marketplace index or notify downstream consumers.

If updates are propagated asynchronously:

- The event schema must be documented.
- The producer must handle publication failure.
- Consumers must tolerate duplicate delivery.
- Derived documents must not overwrite newer versions with stale events.
- Recovery and reconciliation must be defined.

Do not claim that asset changes are immediately visible in search unless the implementation guarantees that behavior.

## Retirement and Deletion

Asset retirement should be distinguished from permanent deletion.

Before removing an asset, evaluate:

- Active reservations.
- Existing allocations.
- Historical records.
- Audit requirements.
- Search documents and cache entries.
- Foreign-key relationships.
- Reconciliation needs.

The domain should define whether an asset with historical activity can be physically deleted or must remain as a retired record.

## Validation and Testing

Test:

- Required-field validation.
- Invalid attribute values.
- Duplicate identifiers.
- Unauthorized provider updates.
- Concurrent updates.
- Invalid lifecycle transitions.
- Retirement with outstanding reservations.
- Event publication and repeated delivery.
- Search projection refresh.
- Recovery from a stale derived view.

Tests should verify both the API response and the authoritative resulting state.

## Related Documents

- `docs/06-data/data-model.md`
- `docs/06-data/data-ownership.md`
- `docs/06-data/consistency-model.md`
- `docs/07-domain/capacity-management.md`
- `docs/07-domain/concurrency-control.md`
- `docs/05-events/delivery-semantics.md`
- `docs/18-validation/api-service-traceability.md`