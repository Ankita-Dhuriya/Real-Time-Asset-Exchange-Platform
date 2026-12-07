# Failure Injection

# Failure Injection

## 1. Purpose

Failure injection provides controlled ways to test how the Real-Time Asset Exchange platform behaves when services, infrastructure, networks, or external dependencies fail.

The objective is to identify unsafe state transitions, duplicate business effects, capacity leaks, retry storms, stale marketplace results, and incomplete recovery.

Failure injection must be deliberate, bounded, observable, and repeatable.

## 2. Safety Rules

Before executing a failure scenario:

1. Use a dedicated test or staging environment.
2. Confirm that no production traffic or credentials are involved.
3. Record the baseline health of relevant services.
4. Define the expected failure duration and termination condition.
5. Confirm that operators can stop the scenario.
6. Capture relevant logs, metrics, traces, and state snapshots.
7. Establish cleanup and recovery procedures.
8. Avoid injecting multiple unrelated failures until each individual failure is understood.

Destructive database actions and uncontrolled infrastructure termination are not acceptable substitutes for controlled failure testing.

## 3. Failure Categories

### 3.1 Application failures

Examples:

- Reservation service process terminates.
- Marketplace service restarts.
- Allocation worker exits during processing.
- Forecasting job fails before producing output.
- Notification sender returns an error.

Expected validation:

- In-flight requests have a defined outcome.
- Durable state remains valid.
- Restarted processes can resume safely.
- Failed operations are observable.
- Retry behavior is bounded.

### 3.2 Database failures

Examples:

- PostgreSQL connection refusal.
- Connection pool exhaustion.
- Query timeout.
- Transaction rollback.
- Lock contention.
- Temporary loss of database connectivity.

Expected validation:

- Transactions do not leave partial committed business state.
- Requests fail within configured deadlines.
- Retries do not amplify overload.
- Capacity accounting remains correct.
- The service recovers after connectivity returns.

A database failure during a transaction must be tested separately from a failure after the transaction commits but before the client receives a response.

### 3.3 Message-broker failures

Examples:

- Kafka broker becomes unavailable.
- Consumer is stopped.
- Consumer processing is delayed.
- A message is delivered more than once.
- A consumer restarts after committing business state but before committing its offset.
- A malformed event reaches a consumer.

Expected validation:

- Producers and consumers follow their documented retry policies.
- Duplicate delivery does not create duplicate business effects.
- Consumer lag is measurable.
- Invalid messages follow a defined quarantine or rejection path.
- Backlogs drain safely after recovery.

### 3.4 Cache failures

Examples:

- Redis is unavailable.
- Cache reads time out.
- Cache entries expire earlier than expected.
- Cached availability differs from authoritative state.

Expected validation:

- The application follows the documented fallback policy.
- Cache failure does not bypass authorization.
- Stale data does not authorize an unsafe reservation.
- Recovery does not create a sudden, uncontrolled load spike.

### 3.5 Search-index failures

Examples:

- OpenSearch is unavailable.
- Search requests time out.
- Index updates lag behind authoritative data.
- A document is missing or contains an outdated status.

Expected validation:

- Search failures are distinguished from authoritative reservation failures.
- Index lag is observable.
- Reconciliation or reindexing can restore the expected view.
- The user-facing contract clearly describes any degraded search behavior.

### 3.6 Network failures

Examples:

- Added latency.
- Connection reset.
- Intermittent packet loss.
- DNS resolution failure in a controlled environment.
- Request timeout after the remote operation may have completed.

Expected validation:

- Timeouts are bounded.
- Retry policies avoid synchronized retry storms.
- Correlation identifiers survive service boundaries where supported.
- Idempotent operations can be retried safely.
- Non-idempotent operations require an explicit reconciliation strategy.

## 4. Core Failure Scenarios

| Scenario | Injection | Expected behavior | Evidence |
|---|---|---|---|
| Reservation service restart | Stop the service during test traffic | No invalid reservation state | Database state and request outcomes |
| Database outage | Block test database connectivity | Bounded failures; recovery after restoration | Error rates, logs, state checks |
| Duplicate event | Publish the same event more than once | One logical business effect | Consumer state and side-effect counts |
| Consumer interruption | Stop a consumer while events accumulate | Backlog is processed after restart | Consumer lag and final state |
| Cache outage | Disable Redis access | Defined fallback or controlled failure | Request results and dependency metrics |
| Search outage | Make OpenSearch unavailable | Search degrades without corrupting authoritative state | API responses and reconciliation results |
| Notification failure | Return simulated provider errors | Business transaction remains consistent | Reservation state and delivery outcome |
| Delayed expiration event | Delay expiration processing | No capacity over-allocation | Reservation states and capacity ledger |
| Response lost after commit | Drop response after a successful write | Safe client retry or status reconciliation | Idempotency record and resulting state |
| Malformed event | Submit invalid schema | Message rejected or quarantined | Consumer outcome and error record |

These are proposed test scenarios. The table is not evidence that they have already been executed.

## 5. Injection Controls

Each injection should define:

- `scenario_id`
- `target_component`
- `failure_type`
- `start_condition`
- `duration_or_stop_condition`
- `traffic_profile`
- `expected_behavior`
- `success_assertions`
- `recovery_procedure`
- `cleanup_procedure`

The exact configuration format depends on the simulator and test harness implementation.

Failure controls should support explicit activation and deactivation. Avoid hidden, permanent failure flags.

## 6. Retry and Timeout Validation

Failure injection should verify the interaction among:

- Client timeout.
- Gateway timeout.
- Service-level deadline.
- Database timeout.
- Broker delivery and acknowledgement behavior.
- Retry count and backoff.
- Circuit-breaker behavior, if implemented.
- Idempotency and reconciliation.

The combined retry behavior matters more than any one setting in isolation.

For example, a client retrying a timed-out reservation can overlap with a server retrying a dependency call. Tests should establish that this overlap cannot create multiple reservations or exceed capacity.

## 7. Recovery Validation

A scenario is not successful merely because the failed dependency becomes healthy again.

Verify that:

1. The dependency is restored.
2. New requests succeed.
3. Previously failed operations have known outcomes.
4. Backlogs drain at a sustainable rate.
5. Reservation and capacity invariants still hold.
6. Search and cache projections converge where required.
7. Error rates return to the expected baseline.
8. No manual cleanup remains undocumented.

If reconciliation is required, record its execution and result explicitly.

## 8. Failure Injection Results

For each run, record:

- Scenario identifier.
- Build and configuration.
- Start and end timestamps.
- Failure duration.
- Request volume and traffic profile.
- Errors and timeouts.
- Maximum observed queue lag.
- Recovery duration.
- Invariant-check results.
- Residual inconsistencies.
- Known limitations.

Do not report recovery time or reliability percentages without measured evidence.

## 9. Exit Criteria

A failure scenario passes when:

- The injected failure was applied as intended.
- Expected failure behavior was observed.
- Critical business invariants remained satisfied.
- Recovery completed within the configured threshold.
- The result is supported by logs, metrics, or state assertions.
- Any known deviation is documented.

A scenario should be marked inconclusive if the injection did not occur reliably or the evidence is insufficient.