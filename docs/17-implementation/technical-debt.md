# Technical Debt

# Technical Debt Register

## 1. Purpose

Define how known technical debt, incomplete integrations, architectural compromises, and deferred engineering work are identified, assessed, prioritized, and resolved in the Real-Time Asset Exchange.

This document establishes a management approach. Individual debt items must be verified against the repository and recorded with evidence before being treated as confirmed findings.

## 2. Definition of Technical Debt

Technical debt is a deliberate or accidental compromise that creates future maintenance cost, reliability risk, operational burden, or implementation constraints.

Examples include:

- Temporary implementations that have not been replaced.
- Missing automated tests for important workflows.
- Incomplete failure recovery.
- Unclear service or data ownership.
- Duplicated business logic.
- Unvalidated performance assumptions.
- Missing observability.
- Incomplete security controls.
- Placeholder integrations.
- Documentation that no longer matches implementation.

Not every simplification is technical debt. A deliberate trade-off may be acceptable when its scope, rationale, and consequences are understood.

## 3. Debt Categories

### 3.1 Architecture

Potential concerns:

- Service boundaries that do not match domain ownership.
- Excessive coupling between services.
- Circular dependencies.
- Unclear synchronous versus asynchronous integration.
- Unnecessary distributed transactions.
- Inconsistent architectural conventions.

### 3.2 Data and consistency

Potential concerns:

- Missing constraints or indexes.
- Unclear authoritative data ownership.
- Unsafe concurrent updates.
- Unbounded data growth.
- Incomplete migration or rollback procedures.
- Search indexes that can diverge without a recovery strategy.

### 3.3 Reliability

Potential concerns:

- Unbounded retries.
- Missing timeout or cancellation behavior.
- Unsafe replay of events.
- Incomplete duplicate-event handling.
- Missing recovery procedures.
- Unverified behavior during dependency outages.

### 3.4 Security

Potential concerns:

- Incomplete authorization checks.
- Inconsistent tenant isolation where multitenancy is implemented.
- Secrets in source-controlled files.
- Insufficient validation of untrusted input.
- Excessive logging of sensitive data.
- Outdated dependencies or unverified artifacts.

### 3.5 Testing and validation

Potential concerns:

- Critical workflows covered only by unit tests.
- Missing concurrency tests.
- Contract drift between services.
- Unverified failure scenarios.
- Performance claims without measurement.
- Missing evidence for important acceptance criteria.

### 3.6 Operations and observability

Potential concerns:

- Missing service health indicators.
- Incomplete logs, metrics, or traces.
- No actionable alerting.
- Unclear incident ownership.
- Unverified deployment or rollback procedures.
- Missing capacity and resource limits.

### 3.7 AI and integrations

Potential concerns:

- Simulated behavior mistaken for real functionality.
- Predictions without a documented baseline.
- Training and inference feature mismatches.
- Missing model-version traceability.
- No fallback for model-serving failure.
- External integrations without validated error handling.

## 4. Known Status Markers

The following repository-specific items have been identified as simulated or placeholders:

| Item | Known status | Follow-up |
|---|---|---|
| `PushNotificationSender.kt` | `[SIMULATED]` | Verify the delivery adapter and replace simulated delivery if real push delivery is required. |
| `payment-status-changed.json` | `[PLACEHOLDER]` | Define and validate the actual payment event contract before production use. |
| `V009__create_payments.sql` | `[PLACEHOLDER]` | Validate the required payment data model and implement an appropriate migration if payments are in scope. |
| `docs/16-ai/model-versioning.md` | `[PLACEHOLDER]` | Create and validate the model-versioning documentation when the file is added to the repository. |

These statuses do not establish that the items are the only outstanding debt. Confirm current file contents and implementation state before making changes.

## 5. Prioritization

Prioritize debt according to risk and expected impact rather than convenience alone.

| Priority | Guidance | Typical examples |
|---|---|---|
| Critical | Resolve before the affected workflow can be safely used | Confirmed authorization bypass or capacity invariant violation |
| High | Address before broad integration or release | Unsafe retries, missing recovery for critical state changes |
| Medium | Schedule into a planned engineering increment | Incomplete diagnostics or avoidable coupling |
| Low | Address when convenient or when related code changes | Minor duplication or noncritical documentation cleanup |

A priority must reflect an observed issue or a documented risk. Potential issues should be labeled as unverified until investigated.

## 6. Debt Assessment

For each debt item, record:

- Unique identifier.
- Title and category.
- Description of the compromise or gap.
- Evidence and affected files or components.
- Impact and likelihood.
- Priority.
- Workaround, if any.
- Remediation proposal.
- Dependencies.
- Owner.
- Target milestone or review date.
- Acceptance criteria.
- Current status.

Avoid recording credentials, sensitive customer data, or exploitable secrets in the debt register.

## 7. Debt Lifecycle

### Step 1: Identify

Discover debt through code review, test failures, incidents, architecture reviews, dependency scans, and implementation-status checks.

### Step 2: Verify

Confirm that the issue exists in the current repository or deployed environment. Distinguish observed defects from possible future risks.

### Step 3: Assess

Determine the effect on correctness, security, reliability, maintainability, delivery speed, and operational cost.

### Step 4: Prioritize

Assign a priority based on impact, likelihood, urgency, and dependencies.

### Step 5: Remediate

Implement the smallest safe change that resolves the underlying problem. Avoid introducing a larger abstraction without a clear benefit.

### Step 6: Validate

Run the relevant tests, scans, reviews, or operational checks. Verify that the original risk has been addressed.

### Step 7: Close

Record the evidence, remaining limitations, and any follow-up items.

## 8. Technical Debt Versus Incomplete Features

Do not classify every missing feature as technical debt.

- **Technical debt:** An existing compromise or design choice creates an ongoing cost or risk.
- **Incomplete feature:** A required capability has not yet been implemented.
- **Defect:** Existing behavior violates an established requirement.
- **Accepted limitation:** A documented constraint is intentionally retained.
- **Unverified concern:** A suspected problem requires investigation.

This distinction improves planning and prevents feature backlog items from being misreported as defects.

## 9. Debt Review Cadence

Review the register:

- During significant architecture changes.
- Before release-readiness reviews.
- After incidents or failed recovery exercises.
- When dependency or security scans identify material risks.
- When simulated integrations are replaced.
- During milestone planning.

Critical issues should be escalated immediately rather than waiting for a scheduled review.

## 10. Acceptance Criteria for Debt Closure

A debt item may be closed when:

- The underlying issue has been corrected or formally accepted.
- Relevant tests or checks have been executed.
- The result is supported by evidence.
- Documentation reflects the actual behavior.
- Remaining risks are recorded.
- Dependent debt items have been reviewed.

A code change alone is insufficient when the original issue concerns runtime behavior, security, performance, or recovery.

## 11. Register Template

Use the following structure for new entries:

| Field | Example format |
|---|---|
| ID | `TD-001` |
| Title | Short description |
| Category | Architecture, data, reliability, security, testing, operations, or AI |
| Status | Identified, verified, planned, in progress, resolved, or accepted |
| Priority | Critical, high, medium, or low |
| Evidence | Relevant file, test, report, or incident |
| Impact | Affected behavior and consequences |
| Remediation | Proposed corrective action |
| Owner | Accountable person or team |
| Acceptance criteria | Verifiable completion conditions |

Example identifiers are illustrative and must not be interpreted as existing issue records.

## 12. Maintenance

Keep this register consistent with the implementation roadmap, milestone plan, definition of done, and validation documentation.

Technical debt should remain visible until it is resolved or explicitly accepted with a documented rationale.