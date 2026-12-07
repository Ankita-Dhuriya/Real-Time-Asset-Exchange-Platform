# Feature Engineering

# Feature Engineering

## 1. Purpose

Feature engineering defines how approved source data is transformed into inputs suitable for demand forecasting and anomaly detection.

Reliable features are essential because data errors, inconsistent transformations, and unavailable-at-prediction-time information can invalidate model results even when the model implementation is correct.

## 2. Principles

- Derive features from approved and documented sources.
- Preserve the meaning and units of source values.
- Use consistent transformations during training and inference.
- Version feature definitions.
- Prevent future-information leakage.
- Make missing-data handling explicit.
- Validate feature types and ranges.
- Track feature freshness and lineage.
- Avoid unnecessary or unauthorized personal data.
- Prefer simple, interpretable features when they meet the use case.

## 3. Candidate Feature Families

The following feature families are candidates, not confirmation that all fields exist in the repository.

### 3.1 Temporal features

Potential features include:

- Hour of day.
- Day of week.
- Day of month.
- Month.
- Weekend indicator.
- Time since the previous observation.
- Aggregation-window start and end times.

Temporal features must use a documented time zone and consistent timestamp interpretation.

### 3.2 Historical demand features

Potential features include:

- Request count over a prior interval.
- Reservation count over a prior interval.
- Cancellation count over a prior interval.
- Rolling mean.
- Rolling maximum.
- Lagged observations.
- Historical variability.

Every historical window must end at or before the prediction timestamp.

### 3.3 Asset-related features

Where available and authorized:

- Asset category.
- Availability status.
- Historical utilization.
- Time since a relevant state change.
- Aggregated demand for a category or group.

Current asset state and historical state must not be confused.

### 3.4 Operational features

Potential features include:

- Request volume.
- Error rate.
- Event-processing delay.
- Retry frequency.
- Data-ingestion lag.

Operational features may be useful for anomaly detection but should not be included in a demand model without a clear rationale.

### 3.5 Data-quality features

Potential features or validation signals include:

- Missing-value indicator.
- Observation age.
- Duplicate-record indicator.
- Input completeness.
- Source-data freshness.

In many cases, these should be used to validate or qualify an observation rather than to compensate for corrupted input.

## 4. Feature Definitions

Each feature should have a documented definition.

Recommended metadata:

- Feature name.
- Business meaning.
- Data type.
- Unit.
- Source table, event, or field.
- Transformation logic.
- Aggregation window.
- Time semantics.
- Missing-value policy.
- Valid range.
- Availability timestamp.
- Version.
- Owning team or component.

Names should be stable and meaningful. Avoid ambiguous features such as `count` without specifying what is counted and over which interval.

## 5. Temporal Correctness and Leakage Prevention

A feature is valid for a prediction only if its required information was available at the prediction time.

For example, when predicting demand for the next hour, a rolling request count must use observations from the preceding window rather than the target hour itself.

Common leakage risks include:

- Using final reservation outcomes that were not yet known at prediction time.
- Aggregating records across both past and future intervals.
- Applying preprocessing fitted on the entire dataset before splitting training and evaluation periods.
- Using post-event status fields to predict the same event.
- Joining data using timestamps that do not reflect actual availability.

Feature construction and evaluation should preserve temporal boundaries.

## 6. Missing Values

Missing values can arise from:

- No observation in an interval.
- Delayed event processing.
- Incomplete source records.
- Newly introduced assets.
- Failed data ingestion.
- Invalid joins.

The pipeline must distinguish missing information from a genuine zero.

Possible policies include:

- Reject the record.
- Mark the feature as missing.
- Use a justified imputation strategy.
- Apply a documented fallback for the affected prediction.
- Exclude the observation when evaluation rules permit.

The selected policy should be consistent between training and inference.

## 7. Outliers and Invalid Values

Outliers may represent genuine rare behavior rather than errors.

Before removing or transforming an outlier, determine whether it is:

- A data-entry error.
- A measurement error.
- A legitimate extreme event.
- A distribution shift.
- A previously unseen operating condition.

Use explicit validation rules for impossible values. Use statistical treatment only when the assumptions and consequences are documented.

Retain enough lineage to explain how a source observation was transformed.

## 8. Categorical Features

Categorical values may represent asset categories, operational groups, or other approved classifications.

Potential approaches include:

- One-hot encoding.
- Frequency-based encoding.
- Learned embeddings, where justified.
- Explicit handling of unknown categories.

The chosen representation should be evaluated against model complexity, data volume, and interpretability needs.

Unknown categories must not cause silent schema failures or arbitrary mappings.

## 9. Numerical Scaling and Transformation

Some algorithms benefit from scaling or transforming numerical features.

Potential techniques include:

- Standardization.
- Min-max scaling.
- Logarithmic transformations for suitable nonnegative distributions.
- Robust scaling in the presence of extreme values.

Transformation parameters must be fitted on training data and reused consistently for validation, testing, and inference.

Do not fit preprocessing parameters using future evaluation data.

## 10. Training and Inference Consistency

Training and inference should use compatible feature logic.

Potential failure modes include:

- Different default values.
- Different time zones.
- Different aggregation windows.
- Different category mappings.
- Different numerical units.
- Missing transformations in serving.
- Incompatible feature-schema versions.

Use shared transformations or equivalent implementations with contract tests where practical.

Record the feature version used to produce each model artifact.

## 11. Feature Validation

Feature validation should check:

- Required feature presence.
- Data types.
- Valid ranges.
- Timestamp consistency.
- Missing-value rates.
- Unknown categories.
- Source freshness.
- Duplicate observations.
- Expected feature distributions.

Validation failures should be visible and classified.

Do not silently substitute plausible-looking values for invalid features without a documented policy.

## 12. Feature Lineage

For reproducibility, retain information about:

- Source dataset or event version.
- Transformation code version.
- Feature schema version.
- Training period.
- Inference timestamp.
- Model version.
- Relevant data-quality warnings.

Lineage should allow an engineer to investigate why a model received a particular feature representation, subject to data-retention and privacy constraints.

## 13. Feature Monitoring

Monitor changes in:

- Missing-value rates.
- Numerical distributions.
- Categorical frequencies.
- Observation freshness.
- Feature-generation failures.
- Feature availability by relevant segment.

A distribution change should trigger investigation when appropriate. It does not automatically prove that model performance has degraded.

## 14. Feature Selection

Feature selection should consider:

- Predictive value.
- Data reliability.
- Availability at prediction time.
- Interpretability.
- Operational cost.
- Stability over time.
- Privacy implications.
- Risk of leakage.

Prefer the smallest feature set that supports the business objective with acceptable evaluation results.

## 15. Implementation Status

This document defines feature-engineering requirements and candidate transformations. It does not confirm that a feature store, shared transformation library, automated lineage system, or drift-monitoring pipeline is implemented.

Verify the actual feature schema and transformation code before claiming those capabilities.