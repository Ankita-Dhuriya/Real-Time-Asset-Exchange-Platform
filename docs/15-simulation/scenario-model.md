# Scenario Model

# Scenario Model

## 1. Purpose

The scenario model defines how simulation runs describe a workload, its starting conditions, injected failures, expected outcomes, and validation criteria.

A scenario should be sufficiently explicit that another engineer can understand what is being tested, reproduce the run, and determine whether it passed.

The schema and examples in this document are conceptual specifications. They should be mapped to the simulator's actual configuration format when implementation details are verified.

## 2. Scenario Structure

A scenario should define the following information.

| Field | Purpose |
|---|---|
| `scenario_id` | Stable identifier for the scenario |
| `name` | Human-readable scenario name |
| `description` | Business or engineering objective |
| `category` | Normal, peak, burst, contention, lifecycle, or failure |
| `environment` | Authorized environment in which it may run |
| `seed` | Optional deterministic seed for randomized generation |
| `initial_state` | Required assets, reservations, and capacity conditions |
| `workload` | Request mix, rate, duration, and distribution |
| `faults` | Optional controlled failures |
| `assertions` | Expected business and technical outcomes |
| `recovery` | Conditions for declaring recovery complete |
| `cleanup` | Required post-run cleanup |
| `metadata` | Build, configuration, and ownership information |

The exact field names may differ in the implemented simulator.

## 3. Scenario Categories

### 3.1 Normal operation

Purpose: verify ordinary workflows under a stable workload.

Example objectives:

- Asset search returns valid results.
- Reservation requests follow documented eligibility rules.
- Valid cancellations release the appropriate capacity.
- Events are processed under normal conditions.

### 3.2 Peak demand

Purpose: evaluate sustained demand above the normal baseline.

Example objectives:

- Critical API latency remains within configured thresholds.
- Resource utilization remains bounded.
- Consumer lag does not grow without limit.
- Reservation and capacity invariants remain satisfied.

### 3.3 Burst demand

Purpose: evaluate sudden traffic increases and subsequent recovery.

Example objectives:

- The system applies configured backpressure or rejection behavior.
- Retry volume remains controlled.
- Queues drain after the burst.
- Service performance returns to the baseline range.

### 3.4 Reservation contention

Purpose: test competing requests against the same limited resource.

Example objectives:

- Accepted reservations respect the authoritative capacity constraint.
- Competing requests receive consistent outcomes.
- Duplicate requests do not create duplicate reservations.
- Cancellation and expiration races do not release capacity multiple times.

### 3.5 Lifecycle races

Purpose: test competing state transitions.

Examples:

- Cancellation races with expiration.
- Repeated confirmation requests.
- A delayed event arrives after a newer state change.
- A client retries after a response is lost.

Expected outcomes must be based on the documented state machine and consistency guarantees.

### 3.6 Dependency failure

Purpose: test behavior when a dependency becomes unavailable.

Examples:

- PostgreSQL connectivity is interrupted.
- A Kafka consumer is stopped.
- Redis access fails.
- OpenSearch becomes unavailable.
- A notification provider returns errors.

The scenario must define whether the expected result is successful degradation, bounded request failure, delayed completion, or operator intervention.

### 3.7 Event-delivery failure

Purpose: validate duplicate, delayed, malformed, or out-of-order event handling.

Example objectives:

- Duplicate events do not create duplicate business effects.
- Invalid messages follow a defined error path.
- Delayed messages do not overwrite authoritative state incorrectly.
- Consumers recover after interruption.

## 4. Initial State

A scenario should state the conditions required before workload execution.

Possible initial-state dimensions include:

- Number and distribution of assets.
- Asset availability states.
- Number of capacity pools.
- Capacity per pool.
- Existing reservations.
- Reservations close to expiration.
- Existing marketplace index entries.
- Cache warmness.
- Kafka backlog.
- Number of active service instances.

Initial-state requirements should be validated before the run begins.

If the setup cannot establish the requested initial state, the scenario should fail preconditions rather than produce misleading results.

## 5. Workload Definition

The workload describes what happens during the scenario.

Recommended dimensions:

- Operation mix.
- Target request rate.
- Concurrent clients.
- Duration.
- Warm-up period.
- Ramp-up profile.
- Asset-selection distribution.
- Hot-key concentration.
- Cancellation frequency.
- Expiration frequency.
- Duplicate-request frequency.
- Event-processing delay.
- Failure activation timing.

The workload should avoid accidental ambiguity. For example, a target rate of 500 requests per second should specify whether this is an attempted rate or a successfully completed rate.

## 6. Fault Definition

Each fault should describe:

- Target component or dependency.
- Failure type.
- Activation trigger.
- Start time or event-relative condition.
- Duration or stop condition.
- Intensity, where relevant.
- Expected system behavior.
- Recovery action.

Faults should be bounded. A scenario should not leave the environment in a degraded state after the test completes.

## 7. Assertions

Assertions define how success is determined.

### Business assertions

Examples:

- No capacity limit is exceeded.
- No unauthorized reservation is created.
- A duplicate logical request does not create duplicate business effects.
- Terminal states remain terminal except for explicitly supported transitions.
- Capacity is released exactly once for a qualifying terminal transition.

### API assertions

Examples:

- Responses conform to the documented contract.
- Validation errors use the documented error model.
- Requests fail within configured deadlines.
- Authorization is enforced consistently.

### Event assertions

Examples:

- Published events conform to their schemas.
- Consumers reach the expected final state.
- Duplicate events are handled safely.
- Backlog returns to the expected range after recovery.

### Performance assertions

Examples:

- Latency percentiles remain within predefined limits.
- Error rates remain within configured bounds.
- Consumer lag remains bounded.
- Resource usage does not exceed the environment's configured safety limits.

### Recovery assertions

Examples:

- Failed dependencies become available again.
- New operations succeed after recovery.
- Previously ambiguous requests have a known outcome.
- Projections and indexes converge where required.
- No unresolved capacity discrepancy remains.

## 8. Scenario Example: Concurrent Reservations

### Objective

Validate capacity enforcement when multiple clients attempt to reserve the same constrained resource.

### Preconditions

- The test environment is isolated.
- A synthetic asset or capacity pool exists.
- Its available capacity is known.
- Reservation eligibility rules are configured.
- Initial reservations and capacity are recorded.

### Workload

- Submit concurrent reservation requests.
- Use a mix of unique requests and controlled duplicate retries.
- Optionally delay selected responses to reproduce client uncertainty.
- Record all request and reservation identifiers.

### Assertions

- Successful reservations do not exceed available capacity.
- Each logical idempotent request produces no more than one intended business effect.
- Rejected requests receive documented outcomes.
- Persisted state agrees with the authoritative capacity rules.
- Any emitted events are consistent with committed business state.

### Recovery and cleanup

- Stop traffic.
- Wait for required asynchronous processing.
- Compare reservation records with capacity accounting.
- Remove or reset synthetic data using approved test cleanup procedures.
- Record discrepancies and the evidence used to resolve them.

## 9. Scenario Example: Duplicate Event Delivery

### Objective

Verify that repeated delivery does not cause duplicate business effects.

### Preconditions

- A supported event type and valid test fixture are available.
- The target consumer and its dependencies are healthy.
- The initial business state is recorded.

### Workload

- Deliver a valid event.
- Deliver the same logical event again using the same event identifier.
- If supported, restart the consumer at a controlled processing boundary.
- Capture processing attempts and resulting state.

### Assertions

- The event is either recognized as already processed or safely handled by equivalent idempotent logic.
- The business effect is not applied twice.
- Consumer progress follows the documented acknowledgement semantics.
- Processing outcomes are observable.

### Limitations

The test must not assume exactly-once behavior across all services merely because duplicate events are harmless in one consumer. The guarantee must be evaluated at the relevant business-effect boundary.

## 10. Scenario Example: Dependency Recovery

### Objective

Validate behavior when a dependency is temporarily unavailable.

### Preconditions

- The target dependency and failure mechanism are identified.
- A bounded failure window is configured.
- Baseline health and request behavior are recorded.

### Workload

- Run a stable workload.
- Interrupt the dependency using an approved mechanism.
- Maintain the failure for the configured duration.
- Restore the dependency.
- Continue traffic during recovery.

### Assertions

- Failure behavior matches the documented policy.
- Timeouts and retries remain bounded.
- Critical business invariants hold.
- The dependency recovers successfully.
- Queues and pending operations settle within configured limits.
- The final state is consistent or any required reconciliation is documented.

## 11. Reproducibility

For each run, retain:

- Scenario definition.
- Effective configuration.
- Random seed, if used.
- Application build identifier.
- Infrastructure configuration.
- Synthetic dataset identifiers.
- Start and end times.
- Relevant logs, metrics, and traces.
- Assertion results.
- Deviations from the planned execution.

Reproducing a scenario may require the same data shape and dependency behavior, not only the same random seed.

## 12. Pass, Fail, and Inconclusive

### Pass

All required preconditions were met, the intended workload and fault were applied, and every mandatory assertion passed.

### Fail

A required assertion failed, a business invariant was violated, or the system did not recover within the configured limit.

### Inconclusive

The scenario did not execute as intended, required telemetry was missing, or the evidence was insufficient to determine the outcome.

Do not classify an inconclusive run as a pass.

## 13. Scenario Governance

New scenarios should include:

- A clear objective.
- A named owner or responsible team.
- Explicit preconditions.
- Defined expected outcomes.
- Safe execution boundaries.
- A cleanup plan.
- Evidence requirements.

Changes to workload assumptions or acceptance criteria should be reviewed and recorded so results from different versions remain interpretable.