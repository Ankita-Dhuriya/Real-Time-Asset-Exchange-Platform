# Architecture Consistency Check

## 1. Purpose

Define a systematic process for checking whether the Real-Time Asset Exchange implementation is consistent with its documented architecture, service boundaries, data ownership, API contracts, event flows, and operational assumptions.

The objective is to identify discrepancies between the intended design and the actual repository or deployed behavior, explicitly reconciling each item across `IMPLEMENTED`, `SIMULATED`, `ARCHITECTURE-ONLY`, and `GENERATED` states.

This document defines the review procedure. It does not certify that the current implementation has passed the checks or is production-ready.

## 2. Validation Principles

Architecture validation should:

- Compare documentation with actual source code and configuration.
- Verify service ownership and dependency direction.
- Check API and event contracts against implementations.
- Confirm data ownership and transaction boundaries.
- Review security and trust boundaries.
- Evaluate failure handling and recovery assumptions.
- Identify undocumented infrastructure dependencies.
- Distinguish `IMPLEMENTED`, `SIMULATED`, `ARCHITECTURE-ONLY`, and `GENERATED` artifacts and capabilities.
- Record evidence for each conclusion.

A design diagram, generated template, or architecture decision record is not sufficient evidence that the described architecture has been implemented or deployed.

## 3. Validation Scope

Review the following areas:

1. Repository and module structure.
2. Service boundaries and responsibilities.
3. API and event contracts.
4. Data ownership and consistency.
5. Inter-service dependencies.
6. Persistence and schema migrations.
7. Security and authorization boundaries.
8. Asynchronous processing and delivery semantics.
9. Failure handling and recovery.
10. Deployment and configuration.
11. Observability and operational readiness.
12. AI and external integrations, where applicable.
13. Maturity reconciliation (`IMPLEMENTED`, `SIMULATED`, `ARCHITECTURE-ONLY`, `GENERATED`).

## 4. Architecture Sources of Truth

Use the most authoritative available source for each concern.

| Concern | Primary evidence |
|---|---|
| Intended architecture | Architecture documentation and reviewed ADRs (`ARCHITECTURE-ONLY` until realized) |
| Service boundaries | Module definitions, service code, and architecture documentation |
| API behavior | OpenAPI or gRPC contracts, handlers, and contract tests |
| Event behavior | Event schemas, producers, consumers, and integration tests |
| Data ownership | Domain services, repositories, migrations, and ownership documentation |
| Security | Authentication, authorization, gateway configuration, and security tests |
| Deployment | Container definitions, infrastructure configuration, and deployment manifests (`IMPLEMENTED` or `GENERATED`) |
| Runtime behavior | Test results, logs, metrics, traces, and verified environment observations |
| AI and simulation functionality | Model code, serving interfaces, simulators (`SIMULATED`), evaluation evidence, and capability registers |

When sources conflict, record the discrepancy and determine which source is authoritative. Do not silently choose one interpretation.

## 5. Service-Boundary Checks

For each service, verify:

- Its business responsibility is documented.
- Its owned entities and state are identified.
- Other services access its state through approved interfaces.
- Business rules are not inconsistently duplicated across services.
- Dependencies do not create unintended cycles.
- Shared libraries contain reusable technical concerns rather than competing domain ownership.
- Cross-service workflows have explicit coordination and failure semantics.
- Whether adjacent integrations are `IMPLEMENTED`, `SIMULATED`, or `ARCHITECTURE-ONLY`.

A service name or directory does not prove that the service has a valid boundary.

## 6. API and Event Checks

For each API operation, verify:

- The contract corresponds to an `IMPLEMENTED` handler rather than an `ARCHITECTURE-ONLY` spec.
- The intended service owns the business behavior.
- Authentication and authorization are appropriate.
- Request validation matches the documented schema.
- Responses and errors match the contract.
- State changes and side effects are documented.
- Relevant tests validate the behavior.

For each event flow, verify:

- Producers and consumers are identifiable and `IMPLEMENTED` (not merely `ARCHITECTURE-ONLY` schemas).
- The event schema is compatible.
- Event ownership and meaning are clear.
- Delivery and ordering assumptions are documented.
- Duplicate processing is handled where required.
- Retry and replay behavior is safe.
- Consumer state changes are consistent with the documented delivery semantics.

## 7. Data and Consistency Checks

Review:

- Authoritative ownership of each important entity.
- Database transaction boundaries.
- Required uniqueness and integrity constraints.
- Concurrent update behavior.
- Cache invalidation and freshness rules.
- Search-index synchronization and recovery.
- Event publication relative to state changes.
- Migration ordering and compatibility (distinguishing `IMPLEMENTED` migrations from `ARCHITECTURE-ONLY` placeholders).

The architecture should not imply stronger consistency than the implementation can provide.

For example, an event-driven workflow may provide eventual consistency between services even if one service maintains strongly consistent local transactions.

## 8. Security Checks

Verify:

- External requests enter through approved boundaries.
- Authentication is applied consistently.
- Authorization is enforced at the appropriate resource or operation boundary.
- Service-to-service trust is explicit.
- Tenant-specific data is isolated where multitenancy is implemented.
- Administrative operations have appropriate controls.
- Secrets are not embedded in source code, `GENERATED` files, or logs.
- Internal errors do not expose sensitive implementation details.

A gateway authentication check does not automatically replace authorization checks required within the owning service.

## 9. Infrastructure and Operational Checks

Inspect the available configuration for:

- Service discovery and routing.
- Network boundaries.
- Environment-specific settings.
- Secret injection.
- Health and readiness checks.
- Resource limits.
- Database and broker connectivity.
- Logging, metrics, and tracing.
- Deployment ordering.
- Rollback behavior.
- Whether manifests/dashboards are `IMPLEMENTED` or `GENERATED` and whether runtime telemetry confirms deployment.

Infrastructure definitions should be compared with the actual deployment process and environment. Configuration files alone do not prove successful deployment.

## 10. Consistency-Check Procedure

### Step 1: Establish scope

Identify the repository revision, services, contracts, maturity classifications (`IMPLEMENTED`, `SIMULATED`, `ARCHITECTURE-ONLY`, `GENERATED`), and deployment configuration included in the review.

### Step 2: Extract the intended design

Collect relevant architecture documents, ADRs, API specifications, event schemas, and data-ownership definitions.

### Step 3: Inspect implementation

Review source files, build configuration, migrations, tests, generated artifacts, and infrastructure definitions.

### Step 4: Trace representative workflows

Follow important requests and events through their entry points, owning services, persistence changes, and downstream effects, noting any `SIMULATED` or `ARCHITECTURE-ONLY` hops.

### Step 5: Compare design and implementation

Record each discrepancy, including maturity mismatches between docs and code, with evidence and an impact assessment.

### Step 6: Validate critical assumptions

Run the relevant tests or inspect runtime evidence where available.

### Step 7: Report findings

Classify findings, assign priorities, identify owners, and document remediation or accepted limitations.

## 11. Finding Classification

| Classification | Meaning |
|---|---|
| Consistent | Implementation and documentation agree on behavior and maturity status, with supporting evidence |
| Mismatch | Verified implementation behavior or maturity status differs from the documented design |
| Missing implementation | Design (`ARCHITECTURE-ONLY`) describes behavior that has not been verified in code |
| Undocumented implementation | Code or configuration (`IMPLEMENTED` or `GENERATED`) exists without adequate architectural documentation |
| Unverified | Evidence is insufficient to determine consistency or runtime status |
| Accepted deviation | A documented and approved design deviation or `SIMULATED` boundary exists |
| Not applicable | The check does not apply to the reviewed scope, with justification |

## 12. Validation Report

Each finding should include:

- Finding identifier.
- Affected service or component.
- Maturity classification (`IMPLEMENTED`, `SIMULATED`, `ARCHITECTURE-ONLY`, `GENERATED`).
- Relevant architecture reference.
- Observed implementation evidence.
- Expected behavior.
- Actual or unverified behavior.
- Impact and priority.
- Recommended action.
- Owner.
- Validation method.
- Resolution status.

Do not report a check as passed when it was not executed or when the available evidence is inconclusive.

## 13. Completion Criteria

An architecture consistency review is complete for its stated scope when:

- Relevant architecture sources have been reviewed.
- Critical service boundaries and workflows have been traced.
- Material discrepancies and maturity-status discrepancies have been documented.
- Important security and consistency assumptions have been examined.
- Findings have owners or explicit acceptance decisions.
- Unverified areas are clearly identified.
- The report identifies the repository revision and evidence used.

## 14. Maintenance

Repeat the review when service boundaries, API contracts, event flows, persistence ownership, trust boundaries, maturity classifications, or deployment architecture materially change.

Keep findings synchronized with the implementation roadmap, technical-debt register, `implemented-vs-simulated.md`, and validation traceability documents.