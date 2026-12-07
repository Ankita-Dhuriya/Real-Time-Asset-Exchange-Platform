# Consistency Model

# Data Consistency Model

## Purpose

Define consistency expectations for authoritative business data and derived views in the Real-Time Asset Exchange platform.

The platform supports asset discovery, inventory updates, reservations, allocations, and pricing. These capabilities have different consistency requirements. A slightly stale marketplace result may be acceptable, but an operation that commits more reservations than available capacity is not.

## Consistency Categories

### Strong consistency for critical invariants

Operations that enforce reservation and capacity invariants must use a concurrency-safe mechanism at the authoritative persistence boundary.

Examples include:

- Preventing two reservations from consuming the same exclusive capacity.
- Preventing a reservation from being confirmed after it has expired.
- Preventing cancellation and allocation from both consuming the same reservation.
- Preventing duplicate requests from creating duplicate business effects.

The implementation may use database transactions, constraints, conditional updates, locks, or another documented coordination mechanism. The chosen mechanism must be supported by actual code and tests.

### Eventual consistency for derived views

Marketplace search documents, cached details, analytics, and other projections may update asynchronously.

A successful write to an authoritative store does not necessarily mean every downstream projection has already caught up. APIs and user interfaces should account for that delay where it affects the user experience.

### Read-your-writes expectations

After a user creates or updates a resource, the application should define whether subsequent reads are guaranteed to reflect that write immediately.

Possible approaches include returning the committed resource representation, reading from the authoritative store, or waiting for a projection to reach a known version. The appropriate choice depends on the operation and the implementation.

## Source of Truth

Every business fact should have one clearly identified authoritative owner.

| Business fact | Required design decision |
|---|---|
| Asset identity and core attributes | Identify the owning service and authoritative store |
| Provider inventory | Define who can change inventory and how changes are validated |
| Reservation status | Define the service responsible for lifecycle transitions |
| Reserved capacity | Define the authoritative capacity commitment mechanism |
| Allocation status | Define the service that owns allocation transitions |
| Pricing quote | Define inputs, validity period, and whether the quote is persisted |
| Marketplace search document | Treat as a derived view if authoritative data lives elsewhere |

The repository's migrations and service code determine the actual ownership model. This table is a design checklist, not proof that every listed entity is implemented.

## Transaction Boundaries

Transactions should protect related changes that must succeed or fail together.

For a reservation, the implementation must establish how reservation state and capacity commitment remain consistent. If both changes occur in one database, a transaction may be appropriate. If they span services or databases, the workflow requires an explicit coordination and recovery design.

Do not assume a transaction can atomically commit changes across independent services without a specific distributed-transaction mechanism.

## Eventual Consistency and Projections

When a business change is published as an event and consumed asynchronously:

1. The authoritative write commits.
2. The event becomes available to consumers according to the producer's delivery design.
3. Consumers process the event.
4. Derived state is updated.
5. The system observes and reports processing delays or failures.

The design should account for the possibility that any step is delayed or repeated.

Consumers should be idempotent, and projections should have a recovery or rebuild strategy where required.

## Versioning and Stale Updates

When concurrent updates are possible, the service should define how stale writes are detected.

Possible mechanisms include:

- Optimistic version numbers.
- Conditional database updates.
- Aggregate sequence numbers.
- Explicit state-transition validation.
- Comparison with authoritative state before applying an event.

Timestamps alone may not provide sufficient ordering guarantees.

## Failure Scenarios

The consistency design must address:

- Database commit succeeds but the client times out.
- Database commit succeeds but event publication fails.
- An event is delivered more than once.
- A delayed event arrives after a newer update.
- A search index remains stale during an outage.
- Cancellation races with allocation.
- Two clients attempt to reserve the same capacity.
- A service restarts during a multi-step workflow.

For each scenario, document the expected state, recovery mechanism, and observable signal.

## Reconciliation

Reconciliation compares related records or derived views against their authoritative source.

It may identify:

- Missing search documents.
- Stale capacity projections.
- Invalid reservation-to-allocation relationships.
- Incomplete event processing.
- Business state that does not match the expected workflow.

Reconciliation must be safe to repeat and must not overwrite newer authoritative data with stale information.

## Testing

Consistency tests should include concurrent writes, duplicate requests, delayed event delivery, service restarts, partial failures, stale updates, and projection recovery.

Tests should verify business invariants, not just HTTP status codes or successful message consumption.

## Related Documents

- `docs/06-data/data-ownership.md`
- `docs/06-data/caching-strategy.md`
- `docs/07-domain/concurrency-control.md`
- `docs/07-domain/capacity-management.md`
- `docs/07-domain/cancellation.md`
- `docs/08-workflows/README.md`
- `docs/09-reliability/consistency-recovery.md`