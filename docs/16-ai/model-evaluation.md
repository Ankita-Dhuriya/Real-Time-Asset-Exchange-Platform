# Model Evaluation

# Model Evaluation

## 1. Purpose

This document defines the evaluation process for machine-learning models used by the Real-Time Asset Exchange platform.

Evaluation should determine whether a model improves on an appropriate baseline, generalizes to unseen observations, satisfies the intended business objective, and can operate within defined reliability and resource constraints.

A successful training run is not evidence that a model is accurate or production-ready.

## 2. Evaluation Principles

1. Define the prediction task before choosing metrics.
2. Establish a baseline.
3. Separate training, validation, and test data appropriately.
4. Respect temporal ordering for time-dependent problems.
5. Prevent data leakage.
6. Evaluate relevant data segments where justified.
7. Measure operational behavior as well as predictive quality.
8. Record model and dataset versions.
9. Document limitations and uncertainty.
10. Define acceptance criteria before reviewing final results.

## 3. Evaluation Questions

Every model evaluation should answer:

- What target or behavior is being predicted?
- Which decision will consume the output?
- What data was available at prediction time?
- How was the dataset split?
- What baseline was used?
- Which metrics were selected and why?
- How does the model compare with the baseline?
- Where does performance deteriorate?
- What are the consequences of incorrect predictions?
- Can the model meet operational requirements?
- What fallback applies when the model is unavailable?
- What evidence supports deployment?

## 4. Dataset Partitioning

### Training set

Used to fit model parameters and training-dependent transformations.

### Validation set

Used for model selection, hyperparameter tuning, threshold selection, and other decisions made during development.

### Test set

Used for a final evaluation after model-selection decisions are complete.

The test set should not repeatedly influence model development. If it is used to change the model or tune thresholds, it is no longer an untouched final test set.

## 5. Temporal Evaluation

For forecasting and other time-dependent tasks, evaluation must respect the order in which observations become available.

A recommended approach is:

1. Define a historical training period.
2. Define a later validation period.
3. Define a still-later test period.
4. Fit preprocessing on training data only.
5. Generate predictions using only information available at each prediction timestamp.
6. Compare predictions with subsequent observations.
7. Repeat across multiple temporal windows when sufficient data exists.

Random splitting can lead to optimistic results when nearby observations share temporal information or when future data influences feature construction.

## 6. Demand-Forecasting Metrics

### Mean Absolute Error (MAE)

MAE measures the average absolute prediction error.

\[
MAE = \frac{1}{n}\sum_{i=1}^{n}|y_i-\hat{y}_i|
\]

It is interpretable in the target variable's units.

### Root Mean Squared Error (RMSE)

RMSE penalizes larger errors more strongly.

\[
RMSE = \sqrt{\frac{1}{n}\sum_{i=1}^{n}(y_i-\hat{y}_i)^2}
\]

It can be useful when large forecast misses carry greater cost.

### Weighted Absolute Percentage Error (WAPE)

A common definition is:

\[
WAPE = \frac{\sum_{i=1}^{n}|y_i-\hat{y}_i|}{\sum_{i=1}^{n}|y_i|}
\]

WAPE requires care when the aggregate actual demand is zero or very small. Its behavior should be documented for the target dataset.

### Mean Absolute Percentage Error (MAPE)

MAPE is sensitive to zero and near-zero actual values. It should not be used without addressing this limitation.

Select metrics according to the prediction task and business consequences rather than reporting every available metric.

## 7. Anomaly-Detection Metrics

When reliable labels are available, evaluate:

- Precision.
- Recall.
- F1 score.
- Precision-recall curves.
- False-positive rate.
- Detection delay.
- Alert volume.

Accuracy can be misleading when anomalies are rare because a detector that labels almost everything normal may still appear accurate.

When reliable labels are unavailable, use a combination of controlled synthetic anomalies, expert review, stability analysis, and operational alert-volume measurements.

Such evaluations should disclose that they do not fully establish real-world detection performance.

## 8. Baseline Comparison

Compare the candidate model with an appropriate baseline.

Examples:

- A seasonal naive forecast compared with a more complex forecasting model.
- A rolling statistical threshold compared with a learned anomaly detector.
- A deterministic data-quality rule compared with a statistical detector for the same condition.

A more complex model should demonstrate meaningful improvement in the target use case.

If improvement is small, unstable, or outweighed by operational cost, prefer the simpler approach.

## 9. Segment-Level Evaluation

Aggregate metrics can conceal poor performance for specific groups.

Where relevant and supported by sufficient data, evaluate across segments such as:

- Asset category.
- Region or operational group.
- Time period.
- Demand level.
- Data completeness.
- New versus established entities.

Segment analysis should respect privacy requirements and avoid drawing strong conclusions from very small samples.

A model should not be assumed to perform equally well across segments without evidence.

## 10. Uncertainty and Calibration

If the model provides prediction intervals, probabilities, or confidence-related outputs, evaluate whether those outputs behave as intended.

For example:

- Prediction-interval coverage can be compared with its stated coverage level.
- Classification probabilities can be checked for calibration.
- Uncertainty behavior can be compared across relevant segments.

A model's self-reported confidence must not automatically be treated as calibrated uncertainty.

## 11. Operational Evaluation

Predictive quality alone is insufficient.

Measure, where applicable:

- Inference latency.
- Batch-processing duration.
- Throughput.
- Memory and CPU usage.
- Failure rate.
- Output freshness.
- Artifact-loading reliability.
- Behavior under invalid inputs.
- Behavior during dependency outages.
- Recovery after a failed run.

A model that cannot meet its operational requirements may be unsuitable even if its offline metrics are strong.

## 12. Robustness Tests

Test the model and its surrounding pipeline against:

- Missing features.
- Invalid values.
- Duplicate records.
- Delayed observations.
- Previously unseen categories.
- Distribution shifts.
- Extreme but valid inputs.
- Empty or insufficient datasets.
- Unavailable model artifacts.

The expected outcome may be a validated prediction, an explicit rejection, a documented fallback, or an unavailable status.

Do not allow malformed inputs to produce unqualified predictions silently.

## 13. Acceptance Criteria

Define acceptance criteria before final evaluation.

They may include:

- Improvement over the selected baseline.
- Maximum acceptable forecast error.
- Minimum precision or recall for a labeled detection task.
- Acceptable false-alert volume.
- Maximum inference latency.
- Maximum output staleness.
- Required input-data quality.
- Successful fallback behavior.
- No violation of authoritative business invariants.

Numerical thresholds must be justified by the use case and available evidence.

Do not invent target values merely to create the appearance of a passing evaluation.

## 14. Evaluation Report

Each evaluation report should include:

- Model name and version.
- Training code version.
- Feature-schema version.
- Dataset identifiers.
- Training, validation, and test periods.
- Data-cleaning and preprocessing steps.
- Baseline definition.
- Selected metrics.
- Results by relevant segment.
- Operational measurements.
- Robustness-test outcomes.
- Known limitations.
- Acceptance decision.
- Reviewer and approval information, where applicable.

Store enough metadata to reproduce or investigate the evaluation while respecting data-access and retention requirements.

## 15. Promotion and Rollback

A model should be promoted only after the required evaluation and operational checks pass.

The release process should define:

- Approved model artifact.
- Compatible feature schema.
- Runtime requirements.
- Deployment configuration.
- Smoke tests.
- Monitoring requirements.
- Rollback procedure.
- Fallback behavior.

A new model version should not replace a working version solely because it is newer.

## 16. Implementation Status

This document defines the evaluation methodology. It does not provide measured model results or prove that evaluation automation, a model registry, or an approval workflow exists.

Actual quality claims must reference completed evaluations with recorded datasets, metrics, baselines, and limitations.