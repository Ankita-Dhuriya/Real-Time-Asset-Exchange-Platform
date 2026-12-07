# Ai Limitations

# AI Limitations

## 1. Purpose

This document describes the limitations, risks, and operational constraints associated with AI and machine-learning capabilities in the Real-Time Asset Exchange platform.

The goal is to prevent model outputs from being treated as authoritative facts and to establish the conditions under which predictions or anomaly scores can be used responsibly.

## 2. Predictions Are Estimates

Forecasts and anomaly scores are estimates derived from available inputs and model assumptions.

They may be wrong because of:

- Incomplete historical observations.
- Measurement errors.
- Missing or delayed events.
- Changes in user behavior.
- New asset categories or market conditions.
- Unusual events not represented in training data.
- Incorrect feature definitions.
- Model limitations.
- Incorrect evaluation methodology.

Predictions should be presented with appropriate timestamps, scope, and uncertainty information when available.

## 3. Historical Data Limitations

Historical application data may not represent future demand.

Potential problems include:

- Sparse activity for newly introduced assets.
- Short observation periods.
- Missing cancellation or availability history.
- Changes in business rules.
- Changes in marketplace participation.
- Incomplete coverage of quiet periods or peak periods.
- Biased observations caused by prior allocation decisions.

Before selecting a model, evaluate whether the dataset is adequate for the intended prediction task.

If there is insufficient evidence, use a simpler baseline or defer the capability.

## 4. Data Quality Risks

Incorrect input data can lead to incorrect model outputs even when the model implementation is technically sound.

Examples include:

- Duplicate events.
- Incorrect timestamps.
- Inconsistent identifiers.
- Missing values.
- Invalid units.
- Delayed records.
- Incorrectly joined entities.
- Training data that includes information unavailable at prediction time.

Input validation, deduplication where appropriate, temporal consistency checks, and documented missing-value handling are necessary.

## 5. Data Leakage

Data leakage occurs when training or evaluation uses information that would not have been available at the time a prediction was made.

For time-dependent demand forecasting, random train/test splitting may produce overly optimistic results if observations from the future influence training or feature construction.

Use a validation strategy appropriate to the temporal nature of the problem. Feature generation must respect the prediction timestamp.

## 6. Distribution Shift

The distribution of inputs may change after deployment.

Examples include:

- A sudden change in reservation volume.
- A new asset category.
- Different geographic or seasonal demand.
- A changed cancellation policy.
- A marketplace promotion.
- A major change in inventory.

A model that performs well on historical data may perform poorly after such a change.

Monitor input and prediction distributions and evaluate model quality when new ground truth becomes available.

A distribution shift is a signal for investigation, not automatic proof that the model has become unusable.

## 7. Forecasting Limitations

Demand forecasting may be unreliable when:

- Historical observations are sparse.
- Demand is highly irregular.
- The forecast horizon is too long.
- Important external factors are unavailable.
- Asset availability constrains observed reservations.
- Business rules have changed substantially.
- The training dataset does not represent the current operating environment.

Forecast evaluation should include simple baselines and metrics appropriate to the demand distribution.

The model should not claim to predict demand for categories or regions where the evidence is insufficient.

## 8. Anomaly-Detection Limitations

Anomaly detection identifies observations that differ from learned patterns or configured expectations. An unusual observation is not necessarily malicious or incorrect.

Possible failure modes include:

- False positives from legitimate unusual activity.
- False negatives for subtle or previously unseen anomalies.
- High alert volume during normal seasonal changes.
- Sensitivity to poor-quality input data.
- Thresholds that become unsuitable after distribution changes.
- Difficulty explaining individual scores.

Anomaly alerts should include enough context for investigation, subject to privacy and data-minimization requirements.

Automatic enforcement based solely on an anomaly score requires a separately approved risk policy and appropriate safeguards.

## 9. Model Quality Versus Business Value

A model can perform well on a statistical metric without improving the business outcome.

For example:

- Lower average forecast error may not improve operational decisions.
- An anomaly detector may achieve high recall but generate too many false alarms.
- A small accuracy improvement may require disproportionate infrastructure complexity.

Evaluate models against the decision they support, not only against a generic model-quality score.

## 10. Model Availability and Latency

Inference can fail because of:

- Service outages.
- Runtime incompatibility.
- Memory or CPU pressure.
- Input-validation errors.
- Dependency failures.
- Timeouts.
- Missing model artifacts.
- Deployment or configuration mistakes.

Each model-assisted capability must define whether it can be skipped, served from a valid prior result, or replaced by a deterministic baseline.

Optional AI failures must not silently compromise reservation correctness, capacity enforcement, or access control.

## 11. Explainability and Interpretability

Not every model can provide a reliable explanation for an individual prediction.

Where explanations are exposed, distinguish between:

- Directly observed input values.
- Model-derived explanations.
- Correlations.
- Causal claims.

Feature importance or an explanation method does not, by itself, prove causation.

The user interface and API should not promise explanations that the underlying model does not support.

## 12. Fairness and Coverage

If model outputs differ across asset categories, geographic regions, customer segments, or other relevant groups, evaluate whether those differences are justified by the intended task and data quality.

This requires identifying relevant segments and defining appropriate metrics.

Do not assume fairness merely because sensitive attributes are omitted from the model inputs. Other variables may act as proxies.

The exact assessment depends on the use case and the data the platform is authorized to process.

## 13. Privacy and Security

AI pipelines can create additional copies of application data through:

- Training datasets.
- Feature stores.
- Experiment artifacts.
- Model-serving logs.
- Evaluation reports.
- Cached predictions.

Apply access controls, retention rules, and data minimization across the entire lifecycle.

Protect model artifacts and pipeline credentials from unauthorized modification or disclosure.

Do not send production data to an external model provider unless the integration, authorization, and data-handling requirements have been reviewed.

## 14. Operational Complexity

Machine-learning capabilities introduce maintenance responsibilities beyond ordinary application code.

These may include:

- Data-quality validation.
- Feature compatibility.
- Training reproducibility.
- Artifact versioning.
- Evaluation review.
- Deployment compatibility.
- Drift investigation.
- Retraining decisions.
- Model rollback.
- Prediction auditability.

A model should not be deployed solely because a training script completes successfully.

## 15. Recommended Safeguards

For each AI use case:

1. Define the business problem and decision being supported.
2. Establish a simple baseline.
3. Define the training and evaluation data.
4. Select appropriate quality metrics.
5. Validate temporal and feature leakage risks.
6. Document known limitations.
7. Define output contracts and validity periods.
8. Define behavior when inference fails.
9. Monitor operational health and prediction quality.
10. Establish a model replacement or rollback procedure.

## 16. Decision Boundary

AI outputs should remain advisory unless the relevant use case has an explicitly approved and validated automated decision policy.

Authoritative rules must continue to govern:

- Identity and authorization.
- Reservation state transitions.
- Capacity limits.
- Transaction integrity.
- Idempotency guarantees.
- Resource ownership.

A forecast or anomaly score cannot override these controls.

## 17. Evidence and Implementation Status

The limitations described here are design and governance considerations.

Actual model quality, fairness, prediction latency, drift behavior, and production readiness require evidence from the implemented system and its evaluation results. Do not claim that these properties have been validated merely because a monitoring or evaluation design is documented.