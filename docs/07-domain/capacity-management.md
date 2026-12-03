# Capacity Management

# Capacity Management

## 1. Purpose

This document describes how the asset-exchange platform should represent,
reserve, allocate, and release limited asset capacity.

Capacity management ensures that accepted reservations do not collectively
exceed the supply that can actually be provided.

## 2. Capacity Models

Different asset types may require different capacity models.

### 2.1 Exclusive Capacity

An exclusive asset can serve at most one conflicting reservation during a
given interval.

Examples include a unique physical item or a dedicated resource.

### 2.2 Unit-Based Capacity

A resource may contain a finite number of equivalent units.

Examples include a pool of identical devices or a set of bookable units.

### 2.3 Quantity-Based Capacity

A reservation may consume a specified quantity from a shared pool.

The system must ensure that the sum of active commitments does not exceed
the pool's effective capacity.

### 2.4 Time-Bounded Capacity

Capacity may be available only during particular periods. In such cases,
availability must be calculated for the requested time interval rather than
from a single global availability flag.

The domain model should explicitly state which capacity model applies to each
asset category.

## 3. Capacity Terms

- **Total capacity:** The configured maximum supply.
- **Committed capacity:** Capacity already consumed by active allocations.
- **Held capacity:** Capacity temporarily reserved while a reservation awaits
  confirmation or completion of another workflow step.
- **Available capacity:** Capacity that can still be committed.
- **Effective capacity:** Capacity currently usable after maintenance,
  restrictions, or operational adjustments.

For a simple unit-based model:

    available_capacity =
        effective_capacity
        - committed_capacity
        - held_capacity

This formula is conceptual. Exclusive assets and time-windowed capacity
require conflict-aware availability calculations.

## 4. Capacity Lifecycle

A typical lifecycle is:

1. An asset is registered with its capacity and availability rules.
2. A request checks the relevant capacity scope.
3. The reservation operation atomically holds the required capacity.
4. Confirmation converts held capacity into committed capacity, if the
   domain model distinguishes those quantities.
5. Cancellation or expiration releases the applicable hold or commitment.
6. Asset maintenance or policy changes update effective capacity.
7. Reconciliation detects discrepancies between capacity records and active
   reservations or allocations.

Every step that changes capacity must have a defined failure and retry policy.

## 5. Preventing Overbooking

A read-then-write sequence without concurrency protection is unsafe:

1. Request A reads one available unit.
2. Request B reads the same available unit.
3. Both requests decide that capacity is available.
4. Both create reservations.

The system must use an atomic conditional update, a transaction with suitable
locking, a database constraint, or another mechanism that protects the
authoritative capacity invariant.

A distributed lock alone should not be treated as the only correctness
mechanism unless its failure modes, lease semantics, and fencing behavior are
explicitly addressed.

## 6. Reservation Holds and Expiration

Temporary holds prevent multiple users from claiming the same capacity while
they complete a reservation workflow.

A hold should define:

- The reservation identifier.
- The asset or capacity pool.
- The quantity or interval held.
- The hold creation time.
- The expiration deadline.
- The current hold status.
- The operation responsible for releasing it.

Expiration processing must be idempotent. Reprocessing an expired hold must
not release the same capacity multiple times.

The expiration worker should re-check authoritative state before applying a
release. A delayed expiration event must not undo a valid confirmation.

## 7. Capacity and State Transitions

Capacity changes and reservation transitions should be coordinated.

For example, confirming a reservation must not result in both a retained hold
and a second independent commitment unless the model intentionally accounts
for them separately.

Similarly, cancellation should not release capacity if the reservation was
already cancelled and its capacity was previously released.

Where multiple records must change together, use a local transaction within
the service that owns the authoritative records.

## 8. Capacity Adjustments

Capacity can change because of:

- Asset maintenance.
- Asset retirement or removal.
- Inventory corrections.
- Operational restrictions.
- Changes to permitted reservation windows.
- Administrative adjustments.

An adjustment must not silently invalidate existing commitments.

If effective capacity falls below already committed capacity, the system
should identify the conflict and apply an explicit policy, such as blocking
new reservations, escalating for manual resolution, or initiating a
domain-approved reallocation workflow.

The policy must be visible to operators and auditable.

## 9. Availability Queries

Availability results should specify their meaning and freshness.

Consider documenting:

- The asset and capacity scope.
- The requested quantity or interval.
- Whether temporary holds are excluded or included.
- Whether the response is strongly consistent or a projection.
- When the availability result was calculated.
- Whether the result is advisory or guarantees that capacity can be reserved.

A search result should not be presented as a guaranteed reservation unless
capacity has been authoritatively secured.

## 10. Reconciliation

A reconciliation process can compare:

- Configured effective capacity.
- Active reservation holds.
- Confirmed allocations.
- Recorded capacity counters.
- Expired or cancelled reservations that still appear to consume capacity.

Reconciliation should report discrepancies before attempting any automatic
repair that could affect customer commitments.

Repairs must be idempotent, auditable, and constrained by domain invariants.

## 11. Metrics

Recommended metrics include:

- Total and available capacity by asset category.
- Active holds and their age distribution.
- Hold expiration delay.
- Capacity conflict rate.
- Rejected reservations due to insufficient capacity.
- Capacity reconciliation discrepancies.
- Capacity adjustment count.
- Reservation-to-confirmation conversion rate.

Avoid unbounded metric labels such as arbitrary user IDs or reservation IDs.

## 12. Test Scenarios

Test at least:

- Reservation when capacity is zero.
- Reservation for the exact remaining capacity.
- Two requests competing for the final unit.
- Partial quantity requests against shared capacity.
- Hold expiration and retry.
- Confirmation concurrent with expiration.
- Cancellation repeated multiple times.
- Capacity reduction below existing commitments.
- Recovery after a failed transaction.
- Reconciliation after intentionally introduced counter drift.

## 13. Implementation Notes

Capacity definitions and algorithms must match the asset schema, reservation
state machine, allocation service, and database constraints. Do not assume
that all asset categories use the same capacity formula.