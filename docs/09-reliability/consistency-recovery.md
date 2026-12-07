# Consistency Recovery

# Consistency and Recovery

## 1. Purpose

This document describes how the asset-exchange platform should preserve
business correctness and recover from failures across databases, message
brokers, caches, search indexes, and independently deployed services.

The primary goal is to preserve authoritative domain invariants while
allowing recoverable infrastructure failures to be handled safely.

## 2. Consistency Boundaries

Not every component requires the same consistency guarantee.

### 2.1 Strongly Consistent Operations

Operations that determine whether a reservation or allocation is valid
require authoritative validation.

Examples include:

- Securing exclusive asset capacity.
- Reserving the final available unit.
- Applying a reservation state transition.
- Preventing conflicting active allocations.
- Releasing a capacity hold.

These operations should use the authoritative service and its consistency
mechanisms rather than trusting a potentially stale search result or cache.

### 2.2 Eventually Consistent Views

Some data can be propagated asynchronously.

Examples may include:

- Marketplace search indexes.
- Analytics projections.
- Notification status.
- Reporting summaries.
- Non-authoritative read models.

For these views, the platform should define expected freshness, lag monitoring,
and recovery procedures.

### 2.3 Explicit Consistency Contracts

Every cross-service interaction should identify:

- The authoritative data owner.
- The consistency guarantee.
- The acceptable propagation delay, if applicable.
- The behavior when a projection is stale.
- The recovery mechanism when updates are missed.

Avoid using the term "eventually consistent" without specifying the expected
business behavior during the consistency window.

## 3. Database Recovery

Database recovery procedures should cover:

- Transaction rollback.
- Connection interruption.
- Deadlocks and lock timeouts.
- Temporary unavailability.
- Migration failure.
- Data corruption or accidental modification.
- Backup restoration.
- Recovery-point and recovery-time objectives.

A transaction that fails before commit should not expose partial changes.

If the client loses its connection while a commit is in progress, the outcome
may be uncertain from the client's perspective. The client should use the
supported idempotency or operation-status mechanism rather than blindly
creating a new business operation.

Backups must be tested through restoration exercises. A successful backup
job alone does not prove that recovery will work.

## 4. Event Publication and Database Consistency

A service may commit a database transaction but fail before publishing the
corresponding event. Conversely, an event may be published even though a
separate database update fails.

Where database changes and event publication must remain coordinated, consider
the transactional outbox pattern:

1. Persist the domain change and an outbox record in one local transaction.
2. Have a publisher deliver pending outbox records.
3. Mark records as published or otherwise track their delivery status.
4. Allow retries without losing the original event identity.
5. Make consumers idempotent because delivery may be repeated.

The outbox does not make the entire distributed workflow atomic. It reduces
the risk of losing events between a database commit and event publication.

The selected publication mechanism must be verified against the actual
repository implementation.

## 5. Consumer Recovery

Consumers should be resilient to duplicate delivery, restarts, and temporary
dependency failures.

A recovery-capable consumer should:

- Validate the message envelope and schema.
- Identify the event and aggregate.
- Detect duplicates where necessary.
- Validate ordering or aggregate version where required.
- Apply changes to the authoritative or projected state.
- Commit processing progress according to the chosen delivery semantics.
- Retry transient failures using bounded policies.
- Route persistent failures to an inspectable failure mechanism.

The consumer must not acknowledge successful processing before the required
durable effects have been completed, unless the processing design explicitly
supports later recovery.

## 6. Projection and Search-Index Recovery

Search indexes and read projections may become stale or inconsistent.

Recovery options include:

- Reprocessing retained events.
- Rebuilding a projection from authoritative records.
- Replaying events from a known checkpoint.
- Comparing projection records against authoritative state.
- Reindexing affected entities.
- Reconciliation jobs for missing or outdated records.

A rebuild must define how updates occurring during the rebuild are handled.
Without a clear checkpoint or catch-up strategy, the rebuilt projection may
immediately become stale again.

## 7. Cache Recovery

Caches should be treated as derived data unless the architecture explicitly
defines another role.

When cache data is unavailable or stale:

- Use an authoritative fallback when feasible.
- Apply bounded timeouts and concurrency limits.
- Avoid an uncontrolled surge of requests to the backing database.
- Invalidate or refresh affected entries after authoritative changes.
- Ensure cached values cannot authorize an invalid reservation.

Cache recovery must not weaken capacity or reservation invariants.

## 8. Retry and Backoff

Retries are useful for transient errors but can amplify failures when
unbounded or synchronized.

A retry policy should define:

- Retryable error categories.
- Maximum attempts or total elapsed time.
- Exponential or otherwise controlled backoff.
- Jitter where appropriate.
- Per-request or per-operation deadlines.
- Idempotency requirements.
- Behavior after retry exhaustion.

Do not automatically retry every error. Invalid input, authorization failure,
and permanent domain conflicts generally require a different response.

## 9. Reconciliation

Reconciliation compares related representations of business state to detect
missed or inconsistent updates.

Potential reconciliation targets include:

- Reservations and capacity holds.
- Reservations and allocations.
- Domain records and search projections.
- Outbox records and publication status.
- Reservation state and notification state.
- Recorded capacity and active commitments.

A reconciliation job should produce observable findings and should not
silently overwrite authoritative data.

Automated repairs must be safe to repeat, constrained by domain invariants,
and recorded for audit.

## 10. Disaster Recovery

Document and periodically test:

- Backup frequency and retention.
- Database restoration.
- Message retention and replay capability.
- Recovery of application configuration.
- Secret restoration and rotation procedures.
- Infrastructure recreation.
- Search-index reconstruction.
- Recovery of scheduled workers.
- Validation of business invariants after recovery.

Define recovery-point objective (RPO) and recovery-time objective (RTO) for
critical components according to business requirements.

Do not claim an RPO or RTO until it has been agreed upon and validated through
testing.

## 11. Failure Scenarios

The reliability test plan should include:

1. Database unavailable during reservation creation.
2. Database commit succeeds but the client times out.
3. Event publication is delayed after a domain update.
4. A consumer receives the same event more than once.
5. A consumer processes events out of order.
6. Search indexing fails while authoritative writes continue.
7. Redis becomes unavailable.
8. A service restarts while processing a message.
9. A poison message repeatedly fails.
10. Reconciliation discovers a capacity mismatch.
11. A projection is rebuilt while new events arrive.
12. Recovery is interrupted and must be resumed.

## 12. Reliability Metrics

Recommended measurements include:

- Request error rate by failure category.
- Database transaction failure rate.
- Event publication delay.
- Consumer lag.
- Retry volume and retry exhaustion.
- Dead-letter queue size and age.
- Projection freshness.
- Reconciliation discrepancies.
- Recovery duration.
- Backup and restore test results.

Alerts should be based on user impact and defined service objectives rather
than raw error counts alone.

## 13. Operational Guidance

For each significant incident, record:

- User-visible impact.
- Start and end times.
- Affected services and workflows.
- Detection method.
- Immediate mitigation.
- Root cause, when established.
- Data-integrity assessment.
- Recovery actions.
- Follow-up prevention work.

## 14. Implementation Notes

This document defines reliability expectations, not proof of implementation.
Confirm actual retry policies, outbox behavior, event retention, backup
procedures, and reconciliation jobs in the codebase and deployment setup.