# Definition Of Done

# Definition of Done

## 1. Purpose

Define the minimum completion criteria for work delivered in the Real-Time Asset Exchange repository.

A task is not complete merely because code has been written. Completion requires appropriate validation, documentation, and an explicit understanding of any simulated or unfinished behavior.

## 2. General Completion Criteria

A feature is considered done when all applicable criteria below are satisfied:

- The requirement and expected behavior are documented.
- The implementation matches the agreed scope.
- Interfaces and data contracts are defined and compatible.
- Input validation and error handling are implemented.
- Authentication and authorization are enforced where required.
- State changes are safe under retries and concurrent requests.
- Relevant unit tests pass.
- Integration or contract tests pass where applicable.
- Failure paths have been considered and tested at an appropriate level.
- Logs, metrics, and traces support investigation where needed.
- Configuration and secrets are handled safely.
- Documentation reflects actual behavior.
- Known limitations and follow-up work are recorded.
- Code review and required checks are complete.

Not every criterion applies to every task. Any exception should be justified rather than silently ignored.

## 3. API Completion

API-related work should verify:

- Request and response schemas.
- Required-field and boundary validation.
- Authentication and authorization.
- Consistent error responses.
- HTTP status and retry semantics.
- Pagination and filtering behavior where relevant.
- Idempotency for operations that require it.
- Contract compatibility.
- Documentation and example requests.

A published API specification is not sufficient evidence that an endpoint exists or behaves according to the specification.

## 4. Event-Driven Completion

Event-related work should verify:

- Event schema and versioning.
- Producer and consumer responsibilities.
- Partition-key selection.
- Delivery and ordering assumptions.
- Duplicate-event handling.
- Retry and dead-letter behavior, if implemented.
- Consumer offset or acknowledgment behavior.
- Replay safety.
- Observability for processing failures.

Do not claim exactly-once business processing merely because a broker provides delivery guarantees. End-to-end behavior depends on consumer logic and state changes.

## 5. Data and Concurrency Completion

Data-related work should verify:

- Schema and migration correctness.
- Ownership of persisted state.
- Transaction boundaries.
- Required constraints and indexes.
- Concurrent update behavior.
- Duplicate request handling.
- Capacity and invariant protection.
- Recovery behavior for partial failures.
- Data-retention and privacy requirements.

Concurrency-sensitive operations must be tested against the relevant invariant, not only against successful single-request examples.

## 6. AI and Forecasting Completion

Model-related work should verify, where applicable:

- Prediction objective and target definition.
- Data-quality validation.
- Feature and schema compatibility.
- Baseline comparison.
- Evaluation methodology.
- Known model limitations.
- Output validation.
- Serving failure behavior.
- Model-version traceability.
- Monitoring plan.
- Human review or fallback requirements where needed.

A simulated prediction, hard-coded response, or unvalidated prototype must be identified as such.

## 7. Testing and Evidence

Test evidence should identify:

- The test suite or command executed.
- The environment and configuration used.
- Pass/fail status.
- Relevant test report or logs.
- Known exclusions.
- Any manual validation performed.

Never report a test as passing if it was not executed or if the result is unknown.

## 8. Security Completion

Security-sensitive work should verify:

- Authentication and authorization boundaries.
- Input validation.
- Secret handling.
- Appropriate logging and redaction.
- Dependency and container checks where required.
- Safe error behavior.
- Access to administrative operations.
- Protection of tenant-specific data where multitenancy is implemented.

Security documentation does not replace security testing.

## 9. Operational Completion

Operationally significant changes should include:

- Configuration documentation.
- Health and readiness behavior.
- Relevant metrics and logs.
- Deployment and rollback considerations.
- Resource and capacity implications.
- Alerting and incident-response guidance where appropriate.

If deployment automation or production infrastructure is not available, record the limitation explicitly.

## 10. Simulated and Placeholder Work

A file or component marked `[SIMULATED]` or `[PLACEHOLDER]` must retain that status until replaced and validated.

In particular, distinguish:

- A working implementation.
- A local simulation.
- A mock or stub.
- A documented design.
- A placeholder requiring future work.
- A capability that has been tested only in a limited environment.

Do not represent placeholder payment behavior, simulated push delivery, or other incomplete integrations as production capabilities.

## 11. Review and Acceptance

Before closing a task, the owner should be able to answer:

1. What requirement does the change satisfy?
2. Which implementation files and interfaces changed?
3. What validation was executed?
4. Which failure cases were tested?
5. What operational or security risks remain?
6. Are any components simulated or placeholders?
7. What evidence supports the completion claim?

## 12. Definition of Done Does Not Mean Production Readiness

A completed development task may still require system-level performance testing, security review, deployment validation, operational ownership, or business approval before production use.

Production readiness must be assessed separately using the relevant release and operational criteria.