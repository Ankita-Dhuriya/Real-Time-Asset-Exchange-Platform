# Anomaly Detection

# Anomaly Detection

## 1. Purpose

This document describes the intended anomaly-detection capability for identifying unusual patterns in Real-Time Asset Exchange activity.

Anomaly detection may help surface unexpected operational behavior, data-quality problems, or changes in marketplace activity that deserve investigation.

It is an investigative signal, not proof that an event is erroneous or malicious.

## 2. Objectives

The anomaly-detection capability should:

- Identify deviations from defined or learned behavioral patterns.
- Produce results that can be investigated.
- Support controlled evaluation using known or synthetic anomalies.
- Make detector versions and thresholds identifiable.
- Handle missing and invalid input data safely.
- Avoid interfering with authoritative business transactions.
- Expose operational health and, where possible, detection-quality metrics.

## 3. Candidate Detection Areas

The following are candidate use cases, subject to data availability.

### Reservation activity

Potential signals:

- Sudden changes in reservation creation rate.
- Unusual cancellation frequency.
- Unexpected concentrations of requests.
- Changes in reservation lifecycle patterns.

### Asset availability

Potential signals:

- Unexpected changes in asset-state frequency.
- Large differences between expected and observed availability.
- Repeated transitions that merit investigation.

### Operational behavior

Potential signals:

- Sudden changes in request failure rates.
- Unusual event-processing delays.
- Abrupt increases in retries.
- Changes in processing volume.

### Data quality

Potential signals:

- Abrupt changes in missing-value rates.
- Unusual distributions of numerical features.
- Unexpected event frequency.
- Values outside historically observed ranges.

Exact business rules should be used when a condition has a clear deterministic definition.

## 4. Detection Approaches

### 4.1 Rule-based detection

Rules detect explicitly defined conditions.

Examples include a value outside a valid range or a sudden request-rate increase beyond a configured threshold.

Advantages:

- Easy to interpret.
- Deterministic.
- Straightforward to test.

Limitations:

- Requires explicit rules and thresholds.
- May not detect complex patterns.
- Can require maintenance as operating conditions change.

### 4.2 Statistical detection

Statistical methods identify observations that differ from a baseline distribution or time-series pattern.

Possible approaches include:

- Rolling-window statistics.
- Robust deviation measures.
- Seasonal baselines.
- Control-chart techniques.

These methods require attention to seasonality, outliers, and changes in the underlying distribution.

### 4.3 Machine-learning detection

A machine-learning detector may learn patterns from historical observations or from data assumed to represent normal behavior.

Candidate techniques depend on data characteristics and available labels.

Model complexity should be justified against a simpler baseline. An unsupervised detector should not be assumed to distinguish malicious behavior from legitimate rare events.

## 5. Input Contract

The input contract should define:

- Observation type.
- Observation timestamp.
- Entity or grouping identifier.
- Feature names and types.
- Feature units.
- Missing-value handling.
- Source-data requirements.
- Feature version.
- Aggregation window.
- Maximum acceptable input age.

Invalid records should be rejected, quarantined, or handled according to an explicit policy.

Do not silently convert invalid data into valid-looking observations.

## 6. Detection Output

A detection result should include, where applicable:

- Detection identifier.
- Observation identifier.
- Detection timestamp.
- Entity or grouping identifier.
- Detector name and version.
- Feature-schema version.
- Anomaly score.
- Classification or severity, if defined.
- Threshold or policy version.
- Relevant feature values or explanation.
- Processing status.

The output contract should distinguish the score from any subsequent operational decision.

## 7. Threshold Management

Thresholds influence the balance between false positives and false negatives.

A threshold that is too sensitive can create excessive alerts. A threshold that is too permissive can miss meaningful deviations.

Threshold selection should consider:

- Validation data.
- Expected anomaly prevalence.
- Cost of missed detections.
- Cost of unnecessary investigation.
- Alert-processing capacity.
- Differences across relevant operating segments.

Thresholds should be versioned and reviewed when data distributions change.

## 8. Evaluation

Where reliable labels are available, use:

- Precision.
- Recall.
- F1 score.
- Precision-recall curves.
- Detection delay.
- False alerts per unit of time.

Accuracy alone may be misleading when anomalies are rare.

When labeled data is unavailable, evaluation may combine:

- Synthetic anomaly injection.
- Expert-reviewed samples.
- Historical incident replay, where authorized.
- Stability analysis.
- Alert-volume measurements.

Synthetic anomalies help test known cases but do not establish performance on all real-world anomalies.

## 9. False Positives and False Negatives

### False positives

A legitimate observation is flagged as anomalous.

Potential consequences include unnecessary investigations, alert fatigue, and reduced trust in the detector.

### False negatives

A meaningful anomaly is not flagged.

Potential consequences include delayed investigation or missed operational issues.

The acceptable trade-off depends on the use case. It should be documented rather than assumed to be the same for every detector.

## 10. Integration with Platform Services

Anomaly detection may consume approved application events, metrics, or historical records.

The integration should define:

- Source and ownership of input data.
- Event or batch-processing semantics.
- Processing delay.
- Duplicate handling.
- Error handling.
- Result storage or publication.
- Access controls.
- Retention.
- Consumer behavior when the detector is unavailable.

Anomaly processing should not block critical reservation transactions unless a separately approved requirement explicitly calls for it and its failure behavior has been validated.

## 11. Alert Lifecycle

If detections are presented as alerts, define their lifecycle.

Possible stages include:

1. Detection generated.
2. Detection validated.
3. Alert created or updated.
4. Alert reviewed.
5. Investigation outcome recorded.
6. Alert resolved or dismissed.
7. Feedback made available for evaluation, where appropriate.

Not every detection must become an operator-facing alert. Deduplication and aggregation may be necessary to control alert volume.

## 12. Monitoring

Monitor operational indicators:

- Input processing rate.
- Input validation failures.
- Detection latency.
- Detector errors.
- Processing backlog.
- Output freshness.
- Alert volume.

Monitor quality indicators when evidence becomes available:

- Precision and recall.
- False-positive rate.
- Detection delay.
- Score distribution.
- Feature distribution.
- Performance by relevant segment.

Operational health and detection quality must be assessed separately.

## 13. Failure Handling

Define behavior for:

- Missing features.
- Invalid timestamps.
- Duplicate observations.
- Detector timeouts.
- Missing model artifacts.
- Unexpected score values.
- Output-publication failures.
- Stale baselines.

A failed detector should not silently return a normal score.

If detection is unavailable, report the unavailable condition or apply a documented fallback.

## 14. Security and Governance

Use approved data sources and access controls.

Avoid exposing unnecessary user or customer data in detection results and logs.

Any automated enforcement based on a detection must have an explicit policy, authorization controls, auditability, and independent validation.

Anomaly detection alone must not bypass reservation, capacity, identity, or ownership constraints.

## 15. Implementation Status

This document defines the intended detection design and evaluation requirements. The actual algorithms, thresholds, input sources, alert workflow, and monitoring capabilities must be verified against the implementation.

Do not report detection accuracy or production readiness without supporting evaluation evidence.