# Observability Strategy

# Observability Strategy

## 1. Purpose

Define how the Real-Time Asset Exchange platform exposes enough operational
information to understand service behavior, detect failures, investigate
incidents, and validate business correctness.

The observability strategy covers logs, metrics, distributed traces, health
checks, business signals, and operational alerts.

## 2. Objectives

The platform should make it possible to:

- Detect service degradation before it becomes a major incident.
- Identify the service or dependency responsible for a failure.
- Trace a request across service boundaries.
- Understand the lifecycle of a reservation or allocation.
- Detect event-processing delays and repeated failures.
- Identify capacity or consistency discrepancies.
- Measure recovery time.
- Validate critical workflows after deployments or incidents.

## 3. Three Pillars of Observability

### 3.1 Logs

Logs provide contextual records of discrete events.

Use structured logs with consistent fields, such as:

- Timestamp.
- Log level.
- Service name.
- Environment.
- Correlation ID.
- Request or operation ID.
- Event or message ID where applicable.
- Outcome category.
- Error classification.

Logs should explain significant decisions and failures without exposing
credentials, access tokens, or unnecessary personal information.

### 3.2 Metrics

Metrics provide aggregated numerical measurements over time.

Recommended categories include:

- Request throughput.
- Request latency.
- Request failure rate.
- Database connection and transaction health.
- Kafka consumer lag.
- Event-processing failures.
- Cache hit and miss rates.
- Search latency and projection freshness.
- Reservation and allocation conflicts.
- Background-job completion and failure rates.

Metrics should use bounded labels to prevent excessive cardinality.

### 3.3 Distributed Traces

Traces connect spans across a request's execution path.

Trace important boundaries such as:

- Gateway to application service.
- Service to database.
- Service to message broker.
- Service to service.
- Consumer processing.
- External dependency calls.

Propagate trace context through asynchronous workflows where supported.

Do not assume that a trace remains continuous across a message boundary unless
the producer and consumer instrumentation propagate the relevant context.

## 4. Correlation and Context

Use stable correlation identifiers to connect logs and traces belonging to
the same logical operation.

Where useful, distinguish:

- Request ID: identifies an individual HTTP or RPC request.
- Correlation ID: links related operations across a workflow.
- Operation ID: identifies a logical business operation.
- Event ID: identifies an event.
- Aggregate ID: identifies the relevant domain aggregate.

Validate externally supplied correlation values and apply appropriate length
and character limits.

Correlation metadata must not be treated as authentication or authorization
evidence.

## 5. Service-Level Metrics

For each service, measure:

- Request rate.
- Error rate.
- Latency distribution.
- Dependency failure rate.
- Resource utilization.
- Queue or backlog depth where applicable.
- Retry volume.
- Restart frequency.

Use latency percentiles alongside averages because averages can hide
long-tail latency.

Separate expected business rejections, such as insufficient capacity, from
unexpected infrastructure or application failures.

## 6. Business-Level Observability

Technical health alone does not establish that the platform is functioning
correctly.

Track business signals such as:

- Reservation creation attempts and outcomes.
- Confirmation and cancellation outcomes.
- Allocation success and conflict rates.
- Reservation expiration processing delay.
- Capacity reconciliation discrepancies.
- Asset publication failures.
- Search projection lag.
- Notification failures.
- Stuck or unusually long-running workflows.

Define each metric carefully so that retries and duplicate requests do not
inflate business counts incorrectly.

## 7. Event-Driven Observability

For asynchronous processing, monitor:

- Event publication success and failure.
- Publication delay where measurable.
- Consumer lag.
- Processing duration.
- Retry counts.
- Dead-letter queue volume and message age.
- Duplicate-event detection.
- Schema-validation failures.
- Replay progress.
- Projection freshness.

Alerts should identify the affected topic, consumer group, service, and
failure category where that information is available.

Avoid placing arbitrary message payloads in metric labels.

## 8. Health and Readiness

### Liveness

Indicates whether a process is functioning sufficiently to continue running.

### Readiness

Indicates whether an instance is ready to receive its intended traffic.

### Dependency Health

Reports the state of critical dependencies such as databases, brokers, caches,
or search infrastructure.

Do not make liveness checks depend indiscriminately on every external
dependency. A temporary dependency outage should not trigger an unnecessary
restart loop across all application instances.

## 9. Alerting Strategy

Alerts should be actionable and tied to user impact or a meaningful
operational risk.

Potential alerts include:

- Sustained elevation in API error rates.
- Critical API latency exceeding its target.
- Database connection pool exhaustion.
- Kafka consumer lag exceeding an agreed threshold.
- Growing dead-letter queues.
- Repeated reservation or allocation failures.
- Capacity reconciliation discrepancies.
- Critical background jobs failing repeatedly.
- Unexpected service restarts.
- Security-related anomalies.

Thresholds must be selected using service objectives, baseline measurements,
and operational experience.

Each alert should include a description, severity, affected component,
diagnostic context, and a link to the relevant runbook where available.

## 10. Sampling and Data Volume

High-volume systems may require trace sampling and log-retention policies.

Sampling decisions should preserve enough visibility into failures and
important workflows.

Avoid indiscriminate capture of sensitive request bodies or complete event
payloads.

Retention periods and access controls must follow operational, privacy, and
security requirements.

## 11. Tooling and Instrumentation

The architecture may use technologies such as OpenTelemetry for
instrumentation and Prometheus for metrics collection.

The selected deployment may additionally provide log aggregation, dashboards,
trace storage, and alert routing.

The presence of a technology in this document does not prove that its
collectors, exporters, dashboards, or alert rules are configured.

## 12. Observability Testing

Validate that:

- Correlation IDs survive gateway and service boundaries.
- Important request outcomes generate appropriate telemetry.
- Errors are recorded without leaking sensitive values.
- Metrics distinguish domain conflicts from system errors.
- Consumer lag and processing failures are visible.
- Health checks return appropriate results.
- Alerts trigger under controlled test conditions.
- Traces include relevant dependency calls.
- Telemetry remains useful during dependency failures.

## 13. Dashboard Recommendations

### Platform Overview

Show overall request throughput, latency, error rates, and dependency health.

### Reservation Operations

Show reservation attempts, success and rejection outcomes, expiration delay,
and cancellation results.

### Event Processing

Show publication failures, consumer lag, retries, dead-letter queues, and
projection freshness.

### Data and Capacity Integrity

Show reconciliation results, allocation conflicts, and other indicators
of potential business inconsistency.

### Infrastructure

Show CPU, memory, restarts, database connections, and relevant queue depths.

## 14. Related Documentation

- `incident-response.md`
- `../09-reliability/README.md`
- `../09-reliability/consistency-recovery.md`
- `../05-events/delivery-semantics.md`
- `../15-simulation/load-test-plan.md`
- `../18-validation/failure-recovery-matrix.md`

## 15. Implementation Status

Verify all instrumentation, dashboards, alerts, exporters, and retention
settings against the actual deployment configuration.

Document missing instrumentation explicitly and avoid claiming an operational
alert exists without validating its configuration and behavior.