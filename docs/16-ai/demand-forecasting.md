# Demand Forecasting

# Demand Forecasting

## 1. Purpose

This document defines the intended demand-forecasting capability for the Real-Time Asset Exchange platform.

Demand forecasting estimates future demand from historical observations and relevant features. Forecasts may support planning, operational analysis, and resource preparation.

A forecast is an estimate rather than a guarantee and must not override authoritative asset availability or reservation constraints.

## 2. Business Objective

The forecasting objective must specify what is being predicted.

Possible targets include:

- Reservation request count.
- Confirmed reservation count.
- Asset demand by category.
- Demand within a defined geographic or organizational grouping.
- Demand over a specified future interval.

These targets are not interchangeable. For example, requested demand may differ from confirmed reservations because inventory or capacity constraints prevent some requests from succeeding.

The chosen target should align with the decision the forecast is intended to support.

## 3. Forecast Definition

Each forecast should specify:

- Target variable.
- Aggregation level.
- Prediction horizon.
- Time interval.
- Forecast-generation timestamp.
- Model identifier and version.
- Feature-schema version.
- Predicted value.
- Uncertainty estimate, if supported.
- Output validity or expiration.

The forecast contract should make clear whether a prediction represents requests, accepted reservations, utilization, or another measure.

## 4. Candidate Input Data

Depending on availability and authorization, useful inputs may include:

- Historical reservation records.
- Request timestamps.
- Confirmation and cancellation outcomes.
- Asset availability history.
- Asset categories.
- Time-of-day and day-of-week features.
- Historical utilization.
- Relevant operational calendar features.
- Other approved external variables, if their provenance is documented.

Do not assume that all candidate features exist or are reliable in the current dataset.

Record missing sources and their expected impact on the forecast.

## 5. Data Preparation

Forecasting data preparation should address:

- Invalid records.
- Duplicate observations.
- Missing time intervals.
- Inconsistent timestamps.
- Time-zone handling.
- Delayed event arrival.
- Changes in target definitions.
- Incomplete historical periods.
- Outliers and unusual incidents.

The pipeline should distinguish between a true zero and a missing observation.

A missing interval should not automatically be interpreted as zero demand.

## 6. Forecasting Baselines

Establish at least one simple baseline before evaluating more complex models.

Candidate baselines include:

- Historical mean.
- Last-observation or persistence baseline.
- Seasonal naive baseline.
- Moving average.
- Simple trend model.

The appropriate baseline depends on the target and the amount of history available.

A complex model should be adopted only when it demonstrates meaningful improvement under a suitable evaluation procedure.

## 7. Model Selection

Model selection should consider:

- Data volume.
- Seasonality.
- Trend behavior.
- Number of distinct entities or groups.
- Forecast horizon.
- Missing-data patterns.
- Interpretability requirements.
- Serving latency.
- Training and operational cost.

Do not assume that a particular algorithm is optimal without comparative evaluation.

A model suitable for aggregate demand may not be suitable for sparse individual assets.

## 8. Temporal Evaluation

Forecasting is time-dependent. Evaluation must respect the order in which observations would become available.

A recommended procedure is:

1. Define the prediction horizon.
2. Construct a training period.
3. Construct a later validation period.
4. Evaluate predictions against observations not used in training.
5. Repeat across multiple temporal windows when sufficient data exists.
6. Compare results with the baseline.
7. Evaluate relevant segments separately where justified.

Random splitting can produce misleading results when future information leaks into training or feature construction.

## 9. Evaluation Metrics

### Mean Absolute Error (MAE)

Measures the average absolute difference between predictions and observed values.

Useful when the absolute size of forecast errors matters.

### Root Mean Squared Error (RMSE)

Penalizes larger errors more strongly because errors are squared before averaging.

Useful when large misses carry a disproportionate cost.

### Weighted Absolute Percentage Error (WAPE)

Compares aggregate absolute error with aggregate actual demand.

Its interpretation depends on the denominator and the distribution of demand.

### Mean Absolute Percentage Error (MAPE)

Measures percentage error but can become undefined or unstable when actual values are zero or close to zero.

Use it only when its limitations are appropriate for the data.

Metrics should be selected before evaluation and interpreted in the context of the target variable.

## 10. Forecast Uncertainty

A point estimate does not communicate the full range of possible outcomes.

Where supported, the system may expose prediction intervals or quantile forecasts.

Uncertainty estimates should be evaluated for calibration and coverage rather than assumed to be reliable because the model returns them.

If uncertainty is unavailable, the interface should not imply that the point forecast is exact.

## 11. Forecast Serving

### Batch forecasting

Generate forecasts on a schedule and store results for downstream consumers.

This is suitable when a forecast can tolerate a defined generation interval.

### Online forecasting

Generate forecasts in response to a request.

This is suitable when the use case requires on-demand results and the latency budget permits model inference.

### Hybrid serving

Use precomputed forecasts for routine access and refresh them when appropriate.

The selected approach should document freshness requirements, computation cost, and failure behavior.

## 12. Freshness and Staleness

Each forecast should carry a generation timestamp and an explicit freshness policy.

Consumers should be able to distinguish:

- A fresh forecast.
- A stale but still displayable forecast.
- A missing forecast.
- A failed forecasting run.
- A forecast produced by an older model version.

Do not present a stale prediction as newly generated.

## 13. Operational Integration

Forecast outputs may be consumed by analytical views or planning workflows.

The integration should define:

- Forecast schema.
- Storage or publication mechanism.
- Access controls.
- Model and feature versions.
- Update cadence.
- Duplicate-output handling.
- Failure handling.
- Retention.
- Consumer behavior when a forecast is unavailable.

Forecasts should not independently authorize reservations or override capacity enforcement.

## 14. Monitoring

### Operational metrics

- Training-job duration.
- Forecast-generation duration.
- Processing failures.
- Output freshness.
- Job backlog.
- Resource consumption.

### Quality metrics

- MAE, RMSE, or other selected error measures.
- Baseline-relative performance.
- Prediction distribution.
- Input-feature distribution.
- Forecast error by relevant segment.
- Prediction-interval coverage, if supported.

Quality metrics may require actual outcomes to become available before they can be calculated.

## 15. Retraining and Model Updates

Retraining decisions should consider:

- New data availability.
- Changes in the target definition.
- Sustained degradation against a baseline.
- Feature-distribution changes.
- Operational incidents.
- Changes in business behavior.

A drift signal alone should not automatically trigger deployment of a new model.

Every replacement model should be evaluated before it is promoted.

## 16. Failure and Fallback Behavior

Potential failures include:

- Insufficient input data.
- Invalid feature values.
- Training failure.
- Model-artifact loading failure.
- Forecast-generation timeout.
- Output-storage failure.
- Unavailable serving dependency.

Define whether the system should return an unavailable status, retain a clearly labeled previous forecast, or use a documented baseline.

Forecasting failures must not corrupt authoritative business state.

## 17. Implementation Status

This document specifies the intended forecasting workflow and evaluation requirements. It does not establish that a particular model, training pipeline, forecast store, or serving endpoint is implemented.

Actual forecast quality and readiness must be supported by measured evaluation results.