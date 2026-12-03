# Readme

# Capacity Planning

## Purpose

Define how the Real-Time Asset Exchange platform should be sized, load-tested, and scaled as users browse assets, check availability, create reservations, request allocations, and retrieve pricing information.

This document describes the capacity-planning approach. It does not claim that a particular throughput, latency, or availability target has been achieved.

## Workload Characteristics

The platform may experience several distinct workload patterns:

- **Read-heavy traffic:** asset discovery, marketplace search, asset details, and pricing queries.
- **Reservation traffic:** availability checks followed by reservation creation, modification, or cancellation.
- **Provider traffic:** asset publication, inventory changes, and capacity updates.
- **Allocation traffic:** requests to allocate available assets to confirmed reservations.
- **Administrative traffic:** configuration, provider management, and operational queries.
- **Burst traffic:** sudden increases caused by campaigns, scheduled demand, retries, or simulator scenarios.

These patterns have different resource and consistency requirements. Search traffic can often use derived or cached data, while reservation and capacity operations must protect authoritative business invariants.

## Capacity Dimensions

Capacity assessments should include:

| Dimension | What to measure |
|---|---|
| Request throughput | Requests per second by endpoint and operation |
| Latency | p50, p95, and p99 response times |
| Error rate | Errors grouped by endpoint, dependency, and error code |
| Concurrency | Simultaneous searches, reservation attempts, and updates |
| Database load | Connection utilization, query latency, lock waits, and transaction duration |
| Search load | Query rate, indexing delay, and search latency |
| Cache behavior | Hit rate, miss rate, eviction rate, and stale-data exposure |
| Event processing | Consumer lag, processing rate, retries, and dead-letter volume |
| Resource usage | CPU, memory, network, disk, and connection pools |

Measurements should be collected separately for normal, peak, and burst workloads.

## Workload Model

Use the simulator to model a mix of user and provider actions. A workload should specify:

- Number of simulated users and providers.
- Asset inventory size and distribution.
- Read-to-write request ratio.
- Reservation creation and cancellation rates.
- Search filters and result-page sizes.
- Arrival rate and duration.
- Retry behavior and injected failure conditions.
- Warm-up period and measurement window.

The workload must be reproducible. Record configuration, random seed when supported, environment, software revision, and run duration.

## Scaling Principles

1. Scale stateless request-processing components horizontally where the deployment architecture supports it.
2. Bound request queues, connection pools, and concurrent downstream calls.
3. Apply timeouts and bounded retries to prevent resource exhaustion.
4. Protect reservation and capacity invariants at the authoritative persistence boundary.
5. Treat search indexes and caches as derived views unless the implementation explicitly defines otherwise.
6. Scale event consumers according to partitioning, ordering requirements, and consumer-group constraints.
7. Avoid increasing concurrency when the database or a downstream dependency is already saturated.

Horizontal scaling alone does not solve database contention, hot partitions, lock contention, or a single constrained downstream service.

## Load-Test Procedure

1. Verify the target environment and its dependencies.
2. Confirm that test data and simulator scenarios are appropriate.
3. Establish a baseline with a low, steady request rate.
4. Increase traffic gradually while recording latency, errors, and resource usage.
5. Run peak and burst scenarios.
6. Exercise reservation contention and repeated requests.
7. Inject selected dependency failures where the environment permits it.
8. Observe recovery after traffic returns to normal.
9. Repeat the run to check whether the results are reproducible.
10. Record findings, bottlenecks, limitations, and follow-up actions.

Do not run destructive or high-volume tests against production systems without explicit authorization and an approved test plan.

## Acceptance Criteria

A capacity test should define its acceptance criteria before execution. Criteria may include:

- Maximum acceptable p95 and p99 latency.
- Maximum error rate.
- Minimum successful reservation rate.
- Maximum database connection utilization.
- Maximum consumer lag.
- Recovery time after a defined dependency failure.
- No duplicate business effects from retried requests.
- No overselling or double allocation under contention.

Targets are project decisions and must not be presented as measured results until a test provides evidence.

## Reporting Requirements

For every recorded benchmark, include:

- Test date and software revision.
- Environment and deployment configuration.
- Workload profile and duration.
- Request mix and concurrency.
- Dataset size.
- Metrics and observed results.
- Known simulator or dependency limitations.
- Bottlenecks and recommended changes.

## Limitations

The presence of a simulator or load-test plan does not establish production capacity. Any simulated dependency, placeholder infrastructure, or unverified deployment configuration must be identified in the report.

## Related Documents

- `docs/15-simulation/README.md`
- `docs/15-simulation/traffic-model.md`
- `docs/15-simulation/load-test-plan.md`
- `docs/09-reliability/consistency-recovery.md`
- `docs/11-observability/observability-strategy.md`
- `docs/18-validation/implemented-vs-simulated.md`