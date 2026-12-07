# Chaos Testing

# Chaos Testing

## 1. Purpose

This document defines a chaos-testing strategy for the Real-Time Asset Exchange
platform.

Chaos testing evaluates whether the platform continues to preserve business
invariants, handles infrastructure failures predictably, and recovers correctly
when dependencies or individual services become unavailable or behave
unexpectedly.

The objective is not simply to make services fail. It is to validate the
system's resilience under controlled, measurable, and recoverable failure
conditions.

## 2. Scope

Chaos testing covers the following components and interactions:

- API gateway and service-to-service communication.
- Identity and authorization dependencies.
- Asset management and marketplace services.
- Reservation and allocation services.
- Pricing and notification services.
- PostgreSQL and database connection pools.
- Kafka producers, brokers, and consumers.
- Redis cache and distributed coordination dependencies, where applicable.
- OpenSearch and marketplace search projections.
- Scheduled workers and reservation-expiration processing.
- Containerized services and deployment infrastructure.

The exact test scope must match the components implemented in the repository
and the environment in which the experiments are executed.

## 3. Chaos-Testing Principles

Every experiment must follow these principles.

### 3.1 Define a Hypothesis

Before injecting a failure, document the expected system behavior.

Example:

"If the search index becomes unavailable, asset discovery may fail or degrade
according to the configured policy, but existing authoritative asset records
and reservation correctness must remain intact."

### 3.2 Limit the Blast Radius

Experiments should begin in a local development or isolated test environment.

Use staging for experiments that require realistic infrastructure behavior.
Production experiments require a separate approval process, explicit safety
controls, and a verified rollback procedure.

### 3.3 Preserve Business Invariants

Experiments must not compromise core domain guarantees:

- Exclusive assets must not receive conflicting active allocations.
- Shared capacity must not be exceeded.
- Repeated commands must not create duplicate logical reservations.
- Cancelled or expired reservations must not be incorrectly confirmed.
- Failed operations must not leave unrecoverable partial state.
- Event replay must not apply stale state over newer authoritative state.

### 3.4 Measure Before and After

Collect baseline metrics before injecting a fault. Continue measuring during
the experiment and after recovery.

The experiment should identify both the immediate failure behavior and the
time required for the system to return to its expected operating condition.

### 3.5 Stop Safely

Every experiment must have defined abort conditions and a practical method for
stopping the fault injection and restoring normal operation.

## 4. Preconditions

Before running an experiment, verify that:

- The target environment is isolated or explicitly approved.
- Test data is available and its cleanup procedure is understood.
- Critical metrics, logs, and traces are being collected.
- The experiment has a documented hypothesis and expected outcome.
- The fault injection mechanism has a known removal procedure.
- Database backups or environment-reset procedures are available when needed.
- The system can be returned to a known-good state.
- No unintended production traffic or real customer commitments are exposed.

Do not execute destructive database, broker, or infrastructure experiments
against production resources without explicit authorization and safeguards.

## 5. Experiment Categories

### 5.1 Network Failures

Inject controlled latency, packet loss, connection resets, or temporary
service-to-service connectivity failures.

Validate:

- Request deadlines are respected.
- Retries remain bounded.
- Client timeouts do not cause duplicate business operations.
- Circuit breakers or other configured protections behave as expected.
- Correlation identifiers remain available for diagnosis.
- Recovery occurs after normal connectivity is restored.

### 5.2 Database Failures

Simulate database unavailability, connection exhaustion, elevated query
latency, or transaction conflicts.

Validate:

- Requests fail predictably when authoritative data cannot be accessed.
- Transactions roll back when required.
- Connection pools recover after the database becomes available.
- A retry does not duplicate a previously committed operation.
- Reservation and capacity invariants remain intact.
- Recovery does not require unsafe manual data edits.

### 5.3 Kafka and Event-Processing Failures

Simulate broker unavailability, producer failures, consumer restarts, delayed
message delivery, and repeated message delivery.

Validate:

- Producer failures are observable.
- Required events are not silently lost.
- Consumers handle duplicate messages safely.
- Retry and dead-letter policies behave as configured.
- Consumer lag is measured and eventually returns to an acceptable level.
- Event replay does not create duplicate reservations or allocations.
- Projection recovery does not overwrite newer state with stale events.

### 5.4 Cache Failures

Simulate Redis unavailability, increased response latency, cache misses, or
stale cache entries.

Validate:

- Cache failures do not bypass authorization.
- Cached availability does not authorize an invalid reservation.
- Fallback traffic does not overwhelm PostgreSQL.
- Cache refresh or invalidation works after recovery.
- The system does not rely on stale cached data for authoritative capacity
  decisions unless the design explicitly supports that behavior.

### 5.5 Search-Index Failures

Simulate OpenSearch unavailability, indexing delays, or failed document updates.

Validate:

- Search failures produce the documented response or degradation behavior.
- Authoritative asset records remain correct.
- Failed indexing work can be identified and recovered.
- Reindexing or event replay restores the search projection.
- Reservation creation independently validates authoritative availability.

### 5.6 Service Restarts

Restart a service while it is receiving traffic or processing asynchronous work.

Validate:

- In-flight requests fail or complete according to documented semantics.
- Consumers resume safely after restarting.
- Duplicate delivery does not create duplicate side effects.
- Readiness checks prevent traffic from reaching an unready instance.
- Background workers resume pending work.
- No required operation is permanently lost due to an in-memory-only state.

### 5.7 Resource Exhaustion

In a controlled environment, simulate CPU pressure, memory pressure, connection
pool saturation, or constrained worker capacity.

Validate:

- Resource usage is observable.
- Timeouts and overload responses are predictable.
- Work queues do not grow without bound.
- One unhealthy dependency does not consume all resources needed by unrelated
  operations.
- The service recovers after the resource constraint is removed.

### 5.8 External Dependency Failures

Where external integrations exist, simulate timeout responses, unavailable
endpoints, malformed responses, or rate limiting.

Validate:

- The integration fails safely.
- Retries respect the dependency's error semantics.
- Non-essential operations can be delayed where supported.
- Core domain state is not falsely reported as successful.
- Operators can distinguish external failures from internal failures.

## 6. Critical Business Scenarios

Infrastructure resilience is insufficient unless the platform's domain
invariants are also tested.

### Scenario A: Database Failure During Reservation Creation

**Fault:** Make the authoritative database unavailable during a reservation
request.

**Expected behavior:**

1. The request fails or is deferred according to the documented API policy.
2. No partial reservation is exposed as successfully committed.
3. Capacity is not permanently consumed by an incomplete operation.
4. The failure is visible through metrics and logs.
5. The service recovers when the database returns.
6. A client retry follows the idempotency policy.

**Validation:** Inspect persisted reservation records, capacity state, and
request outcomes after recovery.

### Scenario B: Kafka Failure After a Domain Update

**Fault:** Interrupt event publication while the service is processing a
business operation.

**Expected behavior:**

1. The service follows its configured event-publication strategy.
2. If a transactional outbox is implemented, pending outbox records remain
   available for later publication.
3. Publication failures are observable.
4. Recovery publishes pending events without losing their logical identity.
5. Consumers process the events according to the documented delivery
   semantics.

**Validation:** Compare authoritative records, outbox state where applicable,
published events, and consumer projections.

This scenario must be adapted if the implementation uses a different
publication mechanism.

### Scenario C: Duplicate Reservation Requests

**Fault:** Submit concurrent or repeated requests with the same idempotency
key and equivalent payload.

**Expected behavior:**

1. The system applies its documented idempotency policy.
2. Repeated requests do not create duplicate logical reservations.
3. The resulting capacity consumption remains valid.
4. The caller receives a consistent result or a documented conflict response.

**Validation:** Check reservation records, idempotency records, and capacity
invariants.

### Scenario D: Confirmation Races With Expiration

**Fault:** Run confirmation and expiration processing concurrently for the
same reservation.

**Expected behavior:**

1. Only a permitted state transition wins.
2. The final state is valid under the reservation state machine.
3. Capacity is not released and committed inconsistently.
4. Repeated processing does not apply the transition twice.
5. The result can be explained through state-transition records and logs.

**Validation:** Repeat the experiment under different timing conditions and
inspect the final authoritative state.

### Scenario E: Search Index Becomes Unavailable

**Fault:** Stop or isolate the search service while asset data continues to
exist in the authoritative database.

**Expected behavior:**

1. Marketplace requests follow the documented failure or degradation policy.
2. Asset records are not corrupted by the search outage.
3. Reservation operations continue to enforce authoritative business rules.
4. Indexing failures can be detected and repaired.
5. Search results become consistent according to the defined recovery policy.

### Scenario F: Consumer Restart During Processing

**Fault:** Terminate a consumer while it is processing a message.

**Expected behavior:**

1. Processing resumes according to the consumer's delivery semantics.
2. Duplicate delivery is handled safely.
3. Required durable effects are not lost.
4. Consumer lag and restart activity are observable.
5. The consumer eventually catches up when dependencies are healthy.

## 7. Experiment Definition Template

Document every experiment using the following structure.

### Experiment ID

Assign a unique identifier, such as `CHAOS-001`.

### Objective

Describe the reliability property being tested.

### Hypothesis

State what should happen when the fault is introduced.

### Environment

Identify the local, integration, or staging environment.

### Preconditions

List required services, test data, configuration, and baseline health checks.

### Fault Injection

Specify the failure, target component, duration, intensity, and removal method.

### Workload

Describe the requests, event volume, concurrency, and business operations
running during the experiment.

### Expected Behavior

Define expected API outcomes, state transitions, and recovery behavior.

### Safety Limits

Define maximum error rates, latency limits, resource thresholds, or other
conditions that require the experiment to stop.

### Observations

Capture relevant logs, metrics, traces, and persisted state.

### Recovery Validation

Verify that the injected fault has been removed and the system has returned
to its expected condition.

### Result

Classify the experiment as:

- **PASS:** The hypothesis was validated and the defined invariants held.
- **FAIL:** The system violated an expected behavior or invariant.
- **INCONCLUSIVE:** The evidence was insufficient to determine the outcome.

### Follow-Up Actions

Record defects, configuration changes, architectural improvements, owners,
and retest requirements.

## 8. Safety and Abort Conditions

Stop an experiment if any of the following occurs:

- A production resource is affected unexpectedly.
- Reservation or allocation invariants appear to be violated.
- Data corruption or irreversible data loss is suspected.
- Error rates exceed the approved threshold.
- Resource usage threatens the stability of the environment.
- Recovery is not proceeding within the approved time window.
- The fault-injection mechanism cannot be controlled or removed safely.
- The experiment affects unrelated workloads beyond the approved scope.

After an abort, remove the injected fault, stabilize the environment, and
verify business data before resuming normal testing.

## 9. Metrics and Observability

Collect metrics before, during, and after each experiment.

### Application Metrics

- Request success and failure rates.
- Request latency percentiles.
- Reservation conflict rate.
- Allocation failure rate.
- Idempotency conflict or duplicate-detection rate.
- State-transition rejection rate.

### Infrastructure Metrics

- CPU and memory utilization.
- Database connection pool usage.
- Database transaction latency and failures.
- Kafka consumer lag.
- Message publication failures.
- Redis latency and availability.
- Search-index update delay.
- Container restarts.

### Recovery Metrics

- Time to detect the failure.
- Time to stop the injected fault.
- Time to restore dependency health.
- Time to drain processing backlogs.
- Time to restore projection freshness.
- Number and severity of reconciliation discrepancies.

Use stable, bounded metric labels. Do not label metrics with arbitrary
reservation IDs, user IDs, or other high-cardinality values.

## 10. Automation and CI Integration

Not every chaos experiment should run in every CI build.

A practical strategy is:

### Pull-Request Tests

Run deterministic failure tests, including:

- Simulated dependency errors.
- Duplicate event delivery.
- Retry behavior.
- Transaction rollback.
- Concurrent reservation attempts.
- Idempotency validation.

### Scheduled Integration Tests

Run controlled experiments involving:

- Service restarts.
- Broker interruptions.
- Database connectivity failures.
- Delayed event processing.
- Projection rebuilding.

### Staging Experiments

Run infrastructure-level experiments that require a realistic deployment,
including resource constraints and network fault injection.

Production experiments require a separately approved operational program and
must not be introduced implicitly through ordinary CI pipelines.

## 11. Tooling

Select tooling based on the deployment environment and the specific failure
being tested.

Possible categories include:

- Container orchestration fault injection.
- Network latency and packet-loss simulation.
- Process termination and restart automation.
- Database test containers and dependency proxies.
- Kafka test environments and controlled consumer interruption.
- Load-generation tools.
- Metrics, logs, and distributed tracing.
- Automated invariant checks and reconciliation scripts.

The presence of a tool in this document does not imply that it is installed
or configured in the repository.

## 12. Acceptance Criteria

A chaos experiment is considered successful only when:

1. The intended fault was applied and measured.
2. The observed behavior matched the documented hypothesis.
3. Critical domain invariants remained valid.
4. Failures were observable and diagnosable.
5. Retry, fallback, or recovery behavior operated as designed.
6. The fault was removed safely.
7. The system returned to its expected operating condition.
8. Relevant persisted state was verified.
9. Findings and follow-up actions were recorded.

A successful experiment does not prove resilience against every possible
failure. Continue expanding the test scenarios based on incidents, system
changes, and newly discovered risks.

## 13. Implementation Checklist

- [ ] Document the hypothesis and expected outcomes.
- [ ] Define the target environment and blast radius.
- [ ] Confirm baseline metrics and logging.
- [ ] Define explicit abort conditions.
- [ ] Verify the fault-injection and cleanup procedures.
- [ ] Exercise the intended failure mode.
- [ ] Validate API and event-processing behavior.
- [ ] Verify reservation, allocation, and capacity invariants.
- [ ] Confirm successful recovery.
- [ ] Record the result and follow-up work.
- [ ] Retest after implementing reliability improvements.

## 14. Related Documentation

- `README.md` — reliability engineering overview.
- `consistency-recovery.md` — consistency boundaries and recovery.
- `../05-events/event-failure-handling.md` — event-processing failures.
- `../05-events/replay-strategy.md` — event replay and recovery.
- `../07-domain/concurrency-control.md` — concurrent domain operations.
- `../07-domain/capacity-management.md` — capacity invariants.
- `../07-domain/cancellation.md` — cancellation behavior.
- `../08-workflows/README.md` — end-to-end business workflows.

## 15. Implementation Status

This document defines a chaos-testing plan. It does not claim that the
experiments, fault-injection tools, automated recovery procedures, or
production safeguards already exist.

Before marking a scenario as implemented, identify its test code or
configuration, record an execution result, and verify the expected business
invariants.