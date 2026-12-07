# Model Monitoring

# Model Monitoring

## 1. Purpose

Define how machine-learning models used by the Real-Time Asset Exchange are monitored after deployment or integration. Monitoring focuses on prediction quality, data quality, operational health, and the downstream effects of model outputs.

The monitoring strategy distinguishes model behavior from the reliability of the services that consume model predictions.

## 2. Scope

Monitoring applies to supported forecasting and other approved model-backed capabilities. The exact metrics depend on the model's purpose, available ground truth, and integration status.

The primary monitoring dimensions are:

- Prediction quality.
- Input-data quality.
- Feature distribution changes.
- Prediction distribution changes.
- Model-serving availability and latency.
- Downstream business and workflow outcomes.
- Model version and configuration traceability.

## 3. Monitoring Layers

### 3.1 Input-data monitoring

Inspect incoming records for:

- Missing required features.
- Null or invalid values.
- Unexpected data types.
- Values outside documented domain constraints.
- Duplicate or stale observations.
- Unexpected changes in input volume.
- Timestamp and freshness violations.

Invalid inputs should be rejected, quarantined, or handled through an explicitly documented fallback. They must not silently become valid training or inference data.

### 3.2 Prediction monitoring

Where prediction output is available, track:

- Prediction volume.
- Prediction latency.
- Missing or invalid outputs.
- Output ranges and distributions.
- Confidence or uncertainty indicators, if supported by the model.
- Prediction failures and fallback frequency.

Output validation must reflect the model's documented contract. A prediction that is syntactically valid can still be inaccurate.

### 3.3 Model-quality monitoring

When reliable ground truth becomes available, calculate appropriate evaluation metrics for the model task.

For forecasting, candidate metrics include:

- Mean absolute error (MAE).
- Root mean squared error (RMSE).
- Weighted absolute percentage error, where its denominator is meaningful.
- Error by forecast horizon.
- Error by asset category, market segment, or other relevant cohort.

Metric selection must account for the distribution and business meaning of the target. Percentage-based metrics can be misleading when actual values are zero or close to zero.

### 3.4 Operational monitoring

Measure model-serving and integration health independently from model accuracy.

Examples include:

- Request rate and error rate.
- Inference latency percentiles.
- Timeout and dependency failure rates.
- Resource consumption.
- Queue backlog, if asynchronous inference is used.
- Model-loading and initialization failures.

Operational metrics should use the same correlation and observability conventions as the surrounding services.

## 4. Drift Detection

Drift monitoring should distinguish between different phenomena.

| Type | Meaning | Example |
|---|---|---|
| Data-quality degradation | Inputs no longer satisfy expected quality constraints | Required values become missing |
| Feature drift | Input distributions change over time | Asset activity patterns shift |
| Prediction drift | Model outputs change materially | Forecasts become systematically higher |
| Concept drift | The relationship between inputs and outcomes changes | Historical patterns no longer predict observed demand |

A change in feature distribution is a signal to investigate, not proof that a model is inaccurate. Where ground truth is unavailable, quality conclusions must remain provisional.

## 5. Alerting and Response

Monitoring thresholds must be configured according to the model's risk, baseline behavior, and service objectives. This document does not assert that particular thresholds have already been measured or deployed.

A response workflow should:

1. Detect the condition.
2. Record the affected model version and time window.
3. Inspect input quality and upstream dependencies.
4. Compare prediction behavior with the established baseline.
5. Evaluate downstream impact.
6. Apply a documented mitigation where necessary.
7. Record the investigation and outcome.

Possible mitigations include rejecting invalid inputs, disabling an affected model path, using an approved baseline predictor, or reverting to a previous validated model version.

## 6. Model Version Traceability

Every production prediction should be attributable to the extent supported by the implementation to:

- Model identifier and version.
- Feature-schema version.
- Prediction timestamp.
- Relevant input or dataset reference, subject to data-retention and privacy controls.
- Serving configuration.
- Request or correlation identifier.

Sensitive source data should not be copied into logs merely to make model investigations easier.

## 7. Dashboards

A model-monitoring dashboard should present:

- Data freshness and validation failures.
- Prediction volume and latency.
- Model-quality metrics when ground truth is available.
- Drift indicators.
- Fallback and error rates.
- Model-version distribution.
- Relevant downstream workflow outcomes.

Dashboard availability and the existence of actual metric values must be verified in the deployed environment.

## 8. Validation

Monitoring is considered implemented only when:

- Metrics are emitted by the relevant code paths.
- Metric labels avoid unbounded cardinality.
- Alerts have defined owners and response procedures.
- Failure conditions have been tested.
- Model versions can be traced during investigation.
- Dashboards and alert rules have been verified in the target environment.

A monitoring design or dashboard mock-up alone does not demonstrate that model monitoring is operational.