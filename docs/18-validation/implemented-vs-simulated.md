# Implemented vs. Simulated Capability Register

## 1. Purpose

This document distinguishes implemented behavior, simulated integrations, placeholders, generated artifacts, architecture-only specifications, and capabilities that still require verification in the Real-Time Asset Exchange platform.

The repository describes a distributed asset exchange with asset discovery, reservations, capacity management, allocation, pricing, notifications, and supporting infrastructure. Architectural documentation and source files alone do not prove that every component is production-ready or that its behavior has been validated under real operating conditions.

This register prevents demonstrations, simulations, generated scaffolds, and planned integrations from being presented as completed production capabilities.

## 2. Maturity and Status Classification

Every capability or component is classified using four primary maturity labels paired with verification evidence:

| Maturity Label | Meaning | Evidence required |
|---|---|---|
| `IMPLEMENTED` | Concrete application logic, configuration, or tests exist in the repository for the capability | Source inspection and relevant automated or integration test results |
| `SIMULATED` | A local simulator, mock, stub, or synthetic generator emulates an external system or workload | Simulator implementation, deterministic/seed assumptions, and documented gaps |
| `ARCHITECTURE-ONLY` | Capability is specified in docs, ADRs, schemas, or target designs without verified runtime implementation | Design reference and explicit backlog/completion criteria |
| `GENERATED` | Artifacts, templates, or scaffolds produced by tooling or code/config generation without manual production hardening | Generation source/context and post-generation review/test evidence |

A maturity label must be assigned per capability, not inferred from the existence of a directory, interface, schema, or documentation page.

## 3. Reconciled Component Status

| Component | Maturity Label | Interpretation | Completion / Verification Requirement |
|---|---|---|---|
| Reservation lifecycle & concurrency (`ReservationService`, `ConcurrencyReservationTest`) | `IMPLEMENTED` | Core reservation creation, state transitions, idempotency, and capacity protection exist with concurrency tests | Verify end-to-end persistence, broker/outbox durability, and fault recovery under deployed conditions |
| Anomaly detection & validation (`AnomalyDetector`, `AnomalyService`, `prediction.py`) | `IMPLEMENTED` | Z-score detection, finite-score sanitization, and schema guards are implemented and unit-tested | Validate model/serving integration, dataset evaluation, and fallback behavior under production load |
| Web reservation API & session handling (`client.ts`, `reservations.ts`, `useReservations.ts`, `ReservationPage.tsx`) | `IMPLEMENTED` | Structured API error parsing, session-expiration handling, and error/retry UI states are implemented | Run browser/integration tests against live auth and error payloads |
| `PushNotificationSender.kt` | `SIMULATED` | Notification delivery is represented by a simulated sender; successful invocation does not prove delivery to a real push provider | Integrate a provider SDK or API, manage credentials, handle delivery receipts and provider failures, and test retry behavior |
| Deterministic traffic & failure simulation | `SIMULATED` | Synthetic workload and failure injection simulate traffic and faults rather than real production user behavior | Pair simulation results with real workload traces and fault-injection runs against deployed services |
| `payment-status-changed.json` | `ARCHITECTURE-ONLY` | The event contract defines a planned payment state change but is not a working payment integration | Finalize event schema, ownership, versioning, and compatibility rules; implement and test producing and consuming workflows |
| `V009__create_payments.sql` | `ARCHITECTURE-ONLY` | The migration sketches payment storage intent rather than a complete, verified payment persistence model | Define payment lifecycle, provider references, constraints, reconciliation requirements, and migration tests |
| `docs/16-ai/model-versioning.md` | `ARCHITECTURE-ONLY` | AI model-versioning procedures are documented as target design rather than proven operational tooling | Define model artifacts, immutable version identifiers, promotion and rollback rules, compatibility, and audit history |
| Scaffolded dashboards, stubs & generated manifests | `GENERATED` | Generated or templated files provide starting structure and may not reflect verified live telemetry or cluster state | Review generated fields, bind to live verified metrics/endpoints, and validate in a target environment |

The exact implementation state of other components must be confirmed by examining the current source, configuration, and test evidence. This register does not claim that every other component is complete or production-verified.

## 4. Capability Classification

### 4.1 Asset management and discovery

Expected responsibilities include asset metadata, lifecycle management, search, and retrieval.

Validation should establish:

- Whether asset creation and updates are backed by persistent storage.
- Whether asset identifiers and ownership rules are enforced.
- Whether search indexing and database state can diverge.
- Whether deletion, deactivation, and updates propagate to search results.
- Whether authorization is enforced for asset operations.

A marketplace search implementation or OpenSearch configuration alone does not prove end-to-end consistency.

### 4.2 Reservation lifecycle

Expected responsibilities include reservation creation, state transitions, expiration, cancellation, capacity protection, and idempotent request handling.

Validation should establish:

- Which states and transitions are allowed.
- Whether invalid transitions are rejected.
- Whether concurrent requests can over-reserve capacity.
- Whether duplicate requests return a consistent result.
- Whether expired reservations release capacity.
- Whether cancellation and expiration race conditions are handled.
- Whether state changes and emitted events remain consistent after failures.

The presence of a state machine, lock, or idempotency key is not sufficient proof of correctness without concurrency and recovery tests.

### 4.3 Allocation and pricing

Expected responsibilities include assigning eligible assets or capacity and calculating applicable prices.

Validation should establish:

- How eligible candidates are selected.
- Which capacity and business constraints apply.
- How pricing inputs and effective dates are determined.
- Whether calculations are deterministic for identical inputs.
- Whether retries can create duplicate allocations or charges.
- Whether unavailable dependencies cause safe failure or controlled fallback.

If payment processing remains `ARCHITECTURE-ONLY` or incomplete, allocation and pricing must not be represented as proof that real payments can be authorized, captured, refunded, or reconciled.

### 4.4 Notifications

The notification workflow must distinguish between creating a notification request and delivering a notification externally.

Validation should establish:

- Whether notification intent is persisted.
- Whether delivery is asynchronous or synchronous.
- How retries, duplicate deliveries, and permanent failures are handled.
- Whether delivery status is observable.
- Whether provider credentials and sensitive payloads are protected.

For the `SIMULATED` push sender, report simulated delivery rather than confirmed external delivery.

### 4.5 AI and forecasting

AI documentation may describe demand forecasting, feature engineering, anomaly detection, training, serving, and monitoring. Each capability requires separate evidence.

Validation should establish:

- Whether a real dataset and training pipeline exist.
- Whether trained model artifacts can be reproduced and identified.
- Whether evaluation results are generated from a defined dataset.
- Whether inference is served by a working model or a deterministic mock/simulator (`SIMULATED`).
- Whether predictions affect downstream decisions.
- Whether model failures and stale predictions are handled safely.

Do not claim measured accuracy, production inference, online learning, drift detection, or model rollback without corresponding implementation and evidence.

### 4.6 Infrastructure and observability

Configuration files for Docker, Terraform, Kubernetes, metrics, tracing, or alerting demonstrate configuration intent (`IMPLEMENTED` or `GENERATED` config). They do not independently prove successful deployment or operational readiness.

Validation should establish:

- Whether images build reproducibly.
- Whether infrastructure plans can be applied in a controlled environment.
- Whether deployments become healthy and recover from failures.
- Whether health checks, metrics, logs, and traces are actually emitted.
- Whether alerts reach their intended destination.
- Whether backups and restore procedures have been exercised.

## 5. Evidence Requirements

Each capability should have an evidence record containing:

| Field | Required information |
|---|---|
| Capability | The specific behavior under evaluation |
| Implementation location | Relevant source, configuration, or schema paths |
| Maturity & verification status | `IMPLEMENTED`, `SIMULATED`, `ARCHITECTURE-ONLY`, or `GENERATED`, plus whether verified by tests/runtime evidence |
| Test evidence | Test name, command, environment, and result |
| Failure coverage | Relevant negative, concurrency, or recovery tests |
| External dependencies | Providers, brokers, databases, or services required |
| Limitations | Known gaps, assumptions, and untested conditions |
| Reviewer and date | Who validated the evidence and when |

Evidence must be reproducible where practical. A successful local test should not be described as proof of production-scale behavior.

## 6. Completion Checklist

- [ ] Review every externally visible capability against the current implementation.
- [ ] Tag each capability with `IMPLEMENTED`, `SIMULATED`, `ARCHITECTURE-ONLY`, or `GENERATED`.
- [ ] Identify simulated clients, fake providers, stubs, mocks, and deterministic fixtures (`SIMULATED`).
- [ ] Identify generated scaffolds, templates, or unreviewed outputs (`GENERATED`).
- [ ] Identify design-only contracts, migrations, and specs (`ARCHITECTURE-ONLY`).
- [ ] Link each capability to tests and test results.
- [ ] Verify failure and recovery behavior for critical state transitions.
- [ ] Record external dependencies that have not been exercised.
- [ ] Remove or clearly label unsupported production-readiness claims.
- [ ] Update this register when implementation or evidence changes.

## 7. Reporting Rule

Use precise statements such as:

- "The reservation workflow is `IMPLEMENTED` and passes the listed concurrency tests."
- "The push-notification sender is `SIMULATED`; external delivery is not verified."
- "The payment migration and status event are `ARCHITECTURE-ONLY` placeholders and are not implemented end-to-end."
- "The deployment or dashboard artifact is `GENERATED` or configuration-only; live deployed health has not been established by this document alone."

Avoid unqualified claims such as "fully production-ready," "payment integration complete," or "AI accuracy validated" unless the required implementation and evidence exist.

## 8. Maintenance

Update this register whenever an `ARCHITECTURE-ONLY` item is implemented, a `SIMULATED` adapter becomes a real integration, a `GENERATED` artifact is modified or verified, a capability is added, or new verification evidence becomes available.

The repository's current code, test output, deployment records, and operational evidence take precedence over assumptions based solely on architectural intent.