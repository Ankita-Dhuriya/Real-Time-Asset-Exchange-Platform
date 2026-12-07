# Caching Strategy

# Caching Strategy

## Purpose

Describe how caching can reduce repeated reads and improve responsiveness without weakening critical reservation, capacity, or allocation correctness.

The repository structure includes Redis configuration in the marketplace service. Its presence indicates a planned or configured caching capability, but actual cache usage, expiration policies, and production behavior must be verified in the implementation.

## Cache Design Principles

1. Identify the source of truth for every cached value.
2. Cache derived or read-heavy data where staleness is acceptable.
3. Do not treat a cache entry as authoritative capacity unless the domain explicitly supports that design.
4. Define expiration and invalidation behavior.
5. Bound memory usage and monitor eviction.
6. Avoid cache stampedes and unbounded cache keys.
7. Handle cache unavailability without compromising business invariants.
8. Prevent cross-tenant or cross-provider data leakage.
9. Measure cache benefit rather than assuming every cache improves performance.

## Candidate Cache Uses

| Data | Potential benefit | Correctness consideration |
|---|---|---|
| Asset details | Reduce repeated reads | Invalidate or expire after asset changes |
| Marketplace search results | Reduce repeated query work | Results may be stale; revalidate important details |
| Public or non-sensitive reference data | Avoid repeated database reads | Define update frequency and freshness |
| Pricing inputs or rules | Reduce repeated configuration reads | Invalidate when rules change |
| Availability display | Improve browsing responsiveness | Must not be used as final reservation authority without concurrency-safe validation |
| Authentication or permission metadata | Reduce lookup cost | Use short, appropriate lifetimes and safe revocation behavior |

These are candidate uses. Implement only the entries supported by actual service code and requirements.

## Cache-Aside Pattern

A common pattern is cache-aside:

1. The application requests a value from the cache.
2. If a valid entry exists, the application returns it.
3. If the entry is missing, the application reads from the authoritative data store.
4. The application stores the result with a defined expiration policy.
5. Subsequent requests may reuse the cached value until expiry or invalidation.

The cache must distinguish a missing entry from a legitimate empty result when that distinction affects behavior.

Cache-aside is not appropriate for every data type. Critical write paths require stronger control over state transitions and capacity commitments.

## Cache Invalidation

Define how cache entries become stale and how they are refreshed.

Possible strategies include:

- Time-to-live expiration.
- Explicit invalidation after a successful write.
- Event-driven invalidation.
- Versioned cache keys.
- Short-lived caching for rapidly changing data.
- Periodic refresh for selected derived data.

Each strategy has trade-offs. Event-driven invalidation may be delayed or missed during an outage, so expiration and reconciliation may still be necessary.

Avoid invalidating before the authoritative write succeeds. Otherwise, a failed write may cause unnecessary misses without correcting the underlying state.

## Reservation and Capacity Safety

The reservation workflow must not rely solely on cached availability.

Two clients may observe the same cached capacity and attempt to reserve it concurrently. The authoritative reservation or capacity operation must enforce the required invariant using database constraints, transactions, locks, conditional updates, or another explicitly documented coordination mechanism.

A cache lock alone should not be assumed to provide complete protection against overselling unless its failure model, lease behavior, fencing, and interaction with authoritative state have been rigorously designed and tested.

## Stale Data

Every cached data category should have an acceptable staleness policy.

For each cache, document:

- Source of truth.
- Maximum acceptable age.
- Expiration policy.
- Invalidation trigger.
- Behavior during cache outage.
- Whether stale values may be served.
- Whether the caller must revalidate before performing a write.

If a value affects a consequential business decision, the caller should verify the relevant authoritative state at the appropriate point in the workflow.

## Cache Stampede and Hot Keys

When a popular cache entry expires, many requests may attempt to rebuild it at once.

Potential mitigations include:

- Request coalescing.
- Randomized expiration jitter.
- Bounded refresh concurrency.
- Short-lived stale-while-revalidate behavior where acceptable.
- Controlled prewarming.
- Per-key refresh limits.

Hot-key mitigation must not introduce inconsistent behavior for data that requires ordered updates.

## Cache Failure

If the cache is unavailable:

1. Detect the failure within a bounded timeout.
2. Decide whether the operation can safely fall back to the authoritative store.
3. Limit fallback concurrency to avoid overloading the database.
4. Return a clear error if a safe fallback is not possible.
5. Record metrics and diagnostic context.
6. Recover without allowing a cache outage to trigger an uncontrolled retry storm.

A cache outage must not silently turn a correctness-sensitive operation into an unsafe one.

## Security and Privacy

Cache keys and values must respect the same access boundaries as the underlying data.

Do not cache sensitive information without a documented need and appropriate controls. Avoid placing credentials, tokens, or other secrets in cache keys.

For tenant- or provider-scoped data, include the correct authorization scope in the cache design and verify access before returning a cached value.

## Observability

Monitor, where supported:

- Hit and miss rates.
- Read and write latency.
- Evictions.
- Memory usage.
- Connection errors.
- Timeouts.
- Key-expiration behavior.
- Fallback database load.
- Cache refresh failures.

Metrics should use bounded labels. Do not label metrics with raw cache keys or unique resource IDs.

## Testing Requirements

Test:

- Cache hit and miss behavior.
- Expiration.
- Invalidation after a successful update.
- Delayed or missed invalidation.
- Cache unavailability.
- Database fallback under bounded load.
- Concurrent writes.
- Stale availability followed by reservation validation.
- Tenant or provider isolation.
- Hot-key and stampede behavior where relevant.

## Decision Record

For each production cache, document why caching is needed, which alternative was considered, how staleness is controlled, and how the system behaves during cache failure.

Do not add Redis or another caching layer to a workflow merely because it is common in distributed systems.

## Related Documents

- `docs/06-data/consistency-model.md`
- `docs/06-data/data-ownership.md`
- `docs/07-domain/capacity-management.md`
- `docs/07-domain/concurrency-control.md`
- `docs/09-reliability/consistency-recovery.md`
- `docs/11-observability/observability-strategy.md`
- `docs/18-validation/architecture-consistency-check.md`