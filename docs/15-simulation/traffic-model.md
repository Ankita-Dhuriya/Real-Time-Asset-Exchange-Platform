# Traffic Model

# Traffic Model

## 1. Purpose

The traffic model defines how synthetic requests are distributed over time, operations, assets, and capacity pools during simulation.

A useful traffic model should represent both overall request volume and the distribution of requests across resources. Uniform traffic alone may fail to reveal contention and hot-key bottlenecks.

## 2. Modeling Dimensions

The model should describe:

- Request arrival pattern.
- Target request rate.
- Concurrent clients.
- Operation mix.
- Asset-selection distribution.
- Capacity-pool distribution.
- Request burstiness.
- Retry behavior.
- Duplicate-request frequency.
- Cancellation and expiration frequency.
- Event production and consumption rates.
- Workload duration.
- Warm-up and cool-down periods.

Each parameter should have a documented meaning and unit.

## 3. Arrival Patterns

### 3.1 Constant-rate traffic

Requests are generated at an approximately stable rate.

Use this profile for baseline measurements and controlled comparisons.

### 3.2 Ramp-up traffic

The target request rate increases over a configured interval.

Use this profile to identify the point at which latency, error rate, or resource utilization begins to deteriorate.

### 3.3 Step traffic

The workload moves between defined request-rate levels.

This helps compare behavior at distinct load levels without continuously changing the workload.

### 3.4 Burst traffic

A sudden increase in request volume occurs over a bounded interval.

Use this profile to evaluate queue growth, backpressure, retry behavior, and recovery.

### 3.5 Periodic traffic

The request rate changes according to a recurring pattern.

Use this profile when the intended workload includes repeated busy and quiet periods.

The pattern should be explicitly configured rather than inferred from real-world assumptions.

## 4. Operation Mix

A workload should define the proportion of requests assigned to each operation category.

Candidate operations include:

- Asset discovery.
- Asset detail retrieval.
- Reservation creation.
- Reservation status retrieval.
- Cancellation.
- Allocation requests.
- Pricing requests.
- Background event processing.

The actual mix should reflect the scenario's objective and any known usage assumptions.

If the mix is synthetic, record it as a modeling assumption rather than a production usage statistic.

## 5. Asset-Selection Distributions

### Uniform distribution

Requests are distributed approximately evenly across eligible assets.

This is useful for testing general throughput and avoiding intentional hot spots.

### Skewed distribution

Some assets receive more requests than others.

This can reveal uneven load distribution and cache concentration.

### Hot-key distribution

A small subset of assets receives a large fraction of requests.

This is useful for testing:

- Database row-lock contention.
- Capacity serialization.
- Hot cache keys.
- Uneven message partitioning.
- Repeated conflicts.
- Retry amplification.

### Explicit target distribution

A scenario targets selected assets or capacity pools deliberately.

Use this profile for deterministic correctness tests, such as simultaneous reservation attempts against a known capacity limit.

## 6. Reservation Traffic

Reservation traffic should model the lifecycle of a reservation, not only the initial create request.

Relevant operations may include:

1. Search for a candidate asset.
2. Request a reservation.
3. Retrieve reservation status.
4. Confirm the reservation, if the workflow supports confirmation.
5. Cancel the reservation.
6. Process expiration.
7. Retry an operation after a timeout.

The simulator should respect the documented API and reservation state machine.

It should not assume that every reservation uses the same transition sequence.

## 7. Contention Model

Contention occurs when multiple operations compete for a shared resource or capacity limit.

A contention scenario should define:

- Number of competing clients.
- Number of targeted assets or capacity pools.
- Available capacity.
- Request overlap window.
- Proportion of requests targeting the same resource.
- Expected acceptance and rejection rules.

The key measure is not just request throughput. It is whether the resulting state obeys the capacity invariant.

A useful contention test also checks the behavior of repeated requests and retries.

## 8. Retry and Duplicate Traffic

Retries may occur because of:

- Client timeouts.
- Network interruption.
- Transient dependency errors.
- Lost responses.
- Explicit retry logic.

The traffic model should distinguish:

- A new logical business request.
- A retry of an existing logical request.
- A duplicate event delivery.
- An independently generated request with similar parameters.

These cases are not equivalent.

Where idempotency is supported, retries should use the same logical request identity and idempotency key according to the API contract.

## 9. Event Traffic

Event-driven workloads should describe:

- Event types.
- Event production rate.
- Consumer processing rate.
- Partition distribution.
- Duplicate delivery frequency.
- Delayed event frequency.
- Invalid event frequency.
- Consumer interruption windows.
- Expected backlog recovery.

If the event-processing rate falls below the production rate for a sustained interval, consumer lag will tend to increase. The test should measure both the growth and the recovery of that backlog.

## 10. Workload Phases

A traffic scenario may contain the following phases.

### Setup

Create the required synthetic data and verify initial conditions.

### Warm-up

Allow processes, caches, and connections to reach their expected operating state.

### Steady state

Apply the principal workload and collect stable measurements.

### Stress or burst

Increase the load or apply a selected contention pattern.

### Recovery

Return to normal traffic and observe how quickly the system stabilizes.

### Drain and validation

Stop new requests, allow required asynchronous processing to settle, and verify final business invariants.

Not every scenario requires every phase, but omitted phases should be deliberate.

## 11. Example Traffic Profiles

The following are illustrative profile definitions, not measured production traffic.

| Profile | Arrival pattern | Distribution | Primary objective |
|---|---|---|---|
| Baseline | Constant | Broad asset distribution | Establish reference performance |
| Ramp | Gradually increasing | Broad distribution | Identify saturation behavior |
| Peak | Sustained high rate | Mixed distribution | Evaluate sustained capacity |
| Burst | Sudden increase | Mixed distribution | Evaluate backpressure and recovery |
| Hot-key | Constant or stepped | Concentrated on selected assets | Evaluate contention |
| Lifecycle | Mixed operations | Existing reservations | Validate state transitions |
| Retry-heavy | Elevated retries | Selected requests | Validate idempotency and retry control |
| Event-backlog | Producer rate exceeds processing temporarily | Configured event mix | Evaluate backlog recovery |

## 12. Calibration and Validation

Before using a traffic profile for capacity conclusions:

1. Confirm the generator can achieve the intended request rate.
2. Check that the generator itself is not saturated.
3. Verify that requests follow the configured operation mix.
4. Check that asset-selection distributions match the scenario.
5. Confirm that timeouts and retries are counted consistently.
6. Verify that measurement timestamps are aligned sufficiently for comparison.
7. Confirm that the workload is not unintentionally limited by test-data generation.
8. Record all deviations from the requested workload.

A generator that cannot sustain the configured rate cannot establish the platform's maximum capacity.

## 13. Interpretation

Traffic-model results should be interpreted in the context of:

- Workload assumptions.
- Dataset size and distribution.
- Resource limits.
- Request correctness.
- Dependency behavior.
- Background processing.
- Measurement methodology.

Do not extrapolate directly from synthetic requests per second to production user capacity without a justified workload and environment model.