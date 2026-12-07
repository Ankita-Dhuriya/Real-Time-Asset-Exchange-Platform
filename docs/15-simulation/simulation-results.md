# Simulation Results

# Simulation Results

## 1. Purpose

This document defines how simulation results for the Real-Time Asset Exchange platform should be recorded, evaluated, and communicated.

Simulation results provide evidence about system behavior under a defined workload and environment. They help identify performance bottlenecks, correctness defects, reliability risks, and gaps between expected and observed behavior.

Results must be reproducible where practical and must distinguish measured observations from assumptions and recommendations.

## 2. Reporting Principles

1. Record the exact scenario and effective configuration.
2. Identify the application build and test environment.
3. Separate observed measurements from expected thresholds.
4. Include business-correctness assertions alongside performance metrics.
5. Preserve failed and inconclusive runs.
6. Disclose simulated dependencies and test-environment limitations.
7. Do not invent benchmark values or claim tests passed without evidence.
8. Compare runs only when differences in workload and environment are understood.

## 3. Required Run Metadata

Each simulation run should capture:

- Run identifier.
- Scenario identifier and version.
- Start and end timestamps.
- Application commit or build identifier.
- Simulator version.
- Environment identifier.
- Service replica counts.
- Infrastructure configuration.
- Dependency versions.
- Dataset identifier and size.
- Random seed, if applicable.
- Workload parameters.
- Failure-injection parameters.
- Test operator or responsible automation.
- Report-generation version.

Missing metadata should be explicitly marked as unavailable rather than inferred.

## 4. Workload Summary

Record the workload that was actually generated, not only the intended configuration.

Recommended fields include:

| Metric | Description |
|---|---|
| Attempted requests | Requests initiated by the simulator |
| Completed requests | Requests that reached a recorded terminal outcome |
| Successful requests | Requests satisfying the configured success definition |
| Failed requests | Requests that returned an error or failed an assertion |
| Timed-out requests | Requests that exceeded the applicable deadline |
| Achieved throughput | Completed operations per unit of time |
| Concurrent clients | Observed or configured concurrent clients |
| Test duration | Effective workload execution interval |
| Event volume | Events generated and processed during the run |
| Retry count | Recorded retry attempts |
| Duplicate count | Duplicate requests or events intentionally or unintentionally observed |

The report must define how each metric is calculated.

## 5. Performance Measurements

Where telemetry is available, record:

- p50 request latency.
- p95 request latency.
- p99 request latency.
- Maximum observed latency.
- Request throughput.
- Error and timeout rates.
- CPU utilization.
- Memory utilization.
- Database query latency and lock waits.
- Cache latency and hit rate.
- Search latency.
- Kafka consumer lag.
- Background-job duration.
- Recovery duration after a controlled failure.

Percentile calculations should specify the measured population and time window.

A percentile without its workload, sample size, and measurement interval can be misleading.

## 6. Business-Correctness Results

Performance results must be accompanied by checks of the platform's business invariants.

Recommended checks include:

- Reservation counts reconcile with the generated request outcomes.
- Capacity limits are not exceeded.
- Duplicate logical requests do not produce unintended duplicate effects.
- Cancellation and expiration do not release capacity more than once.
- Invalid state transitions are rejected or handled according to the documented state machine.
- Event consumers converge on the expected state.
- Search projections and caches converge where eventual consistency is expected.
- Authorization checks prevent access to protected resources.

A run that meets performance thresholds but violates a critical business invariant must be classified as failed.

## 7. Result Status

Each run should have one of the following statuses.

### PASS

The scenario executed as intended, all mandatory assertions passed, and all applicable acceptance thresholds were satisfied.

### FAIL

A mandatory assertion or configured acceptance threshold was violated.

### INCONCLUSIVE

The test did not execute as intended, the required evidence was unavailable, or the environment prevented a reliable conclusion.

### BLOCKED

A required prerequisite was unavailable and the test could not begin or proceed.

Do not treat inconclusive or blocked runs as successful.

## 8. Recommended Report Structure

A report should contain the following sections.

### Executive summary

- Scenario and objective.
- Final status.
- Main observations.
- Critical failures.
- Recommended next action.

### Environment and configuration

- Build and dependency versions.
- Infrastructure details.
- Workload settings.
- Relevant configuration differences from previous runs.

### Measurements

- Throughput and latency.
- Error rates.
- Resource utilization.
- Queue and event-processing behavior.
- Recovery measurements.

### Correctness

- Business invariant results.
- Reservation and capacity reconciliation.
- Duplicate-effect checks.
- Final consistency checks.

### Findings

For each finding, record:

- Finding identifier.
- Observed symptom.
- Supporting evidence.
- Impact.
- Suspected cause, clearly labeled as a hypothesis where unconfirmed.
- Recommended investigation or remediation.
- Owner and follow-up status, if assigned.

### Limitations

Document missing telemetry, simplified dependencies, incomplete workloads, and differences between the test environment and the intended deployment.

## 9. Comparing Runs

When comparing two runs, check whether they use comparable:

- Application builds.
- Hardware and resource limits.
- Dataset sizes.
- Request distributions.
- Concurrency levels.
- Dependency configurations.
- Warm-up procedures.
- Measurement windows.
- Failure conditions.

When these factors differ, describe the comparison as directional unless a controlled experiment supports a stronger conclusion.

## 10. Regression Detection

A regression is a meaningful deterioration relative to an established baseline.

Potential regression signals include:

- Higher p95 or p99 latency.
- Lower achieved throughput.
- Higher error rates.
- Increased database lock contention.
- Increasing event-processing lag.
- Longer recovery time.
- New invariant violations.
- Increased resource use for the same workload.

Regression thresholds should be defined before automated comparison is enabled.

## 11. Result Retention

Retain, where available:

- Scenario configuration.
- Run metadata.
- Machine-readable metrics.
- Human-readable report.
- Application logs.
- Relevant traces.
- Failure-injection records.
- Invariant-check output.
- Links to defects or follow-up work.

Retention duration and storage location should follow the repository's operational and security requirements.

## 12. Current Evidence Status

This document defines the reporting standard. It does not contain actual benchmark results.

Numerical performance claims, capacity estimates, recovery-time claims, and pass rates must be added only after the relevant test has been executed and its evidence reviewed.