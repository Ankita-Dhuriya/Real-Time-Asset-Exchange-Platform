# Api Service Traceability

# API-to-Service Traceability

## 1. Purpose

Define how API contracts are mapped to the services responsible for implementing them in the Real-Time Asset Exchange.

The objective is to verify that each documented API operation has a clear owner, a corresponding implementation, appropriate validation, and evidence that the implemented behavior matches the contract.

This document defines the traceability method. It does not claim that every listed API has been implemented or tested.

## 2. Traceability Model

Each API operation should be traceable through the following chain:

Requirements → API Contract → Gateway or Entry Point → Owning Service → Data or Event Effects → Tests → Validation Evidence

The chain helps identify:

- Contracts without implementations.
- Implementations without documented contracts.
- Unclear service ownership.
- Missing authorization or validation.
- Undocumented side effects.
- Missing integration and contract tests.
- Incorrect claims about implementation readiness.

## 3. API Inventory

The repository's API documentation should be inspected to establish the exact set of endpoints, RPC methods, and schema definitions.

Potential sources include:

- OpenAPI specifications.
- gRPC service and message definitions.
- API convention documentation.
- Error-model documentation.
- Service controller and handler implementations.
- API contract tests.
- Integration tests.

The authoritative API inventory must come from the actual repository. Do not infer that an endpoint exists solely because it appears in a requirements document or an example.

## 4. Service Ownership

Each API operation should have one clearly identified owning service responsible for its business semantics.

The gateway may provide shared concerns such as authentication, request correlation, routing, and rate limiting. Those responsibilities do not make the gateway the owner of every business operation it forwards.

A service owner is responsible for:

- Validating domain-specific inputs.
- Enforcing business rules.
- Controlling authoritative state changes.
- Returning the documented response or error.
- Publishing required events, where applicable.
- Exposing sufficient diagnostic information.
- Maintaining relevant automated tests.

Cross-service workflows must identify which service owns each state transition and which components participate through APIs or events.

## 5. Traceability Matrix

Maintain one row per API operation or clearly defined operation group.

| Field | Required information |
|---|---|
| Requirement ID | Requirement satisfied by the operation |
| API identifier | Method and route, or RPC service and method |
| Contract reference | OpenAPI, protobuf, or other authoritative contract |
| Entry point | Gateway route, controller, or RPC server |
| Owning service | Service responsible for business behavior |
| Data ownership | Authoritative entity or data store affected |
| Event effects | Events published or consumed, if applicable |
| Security | Authentication and authorization requirements |
| Error behavior | Expected errors and retry semantics |
| Test coverage | Contract, unit, integration, and end-to-end tests |
| Evidence | Test result, review record, or verified runtime observation |
| Status | Current traceability state |

Do not fill unknown fields with assumptions. Mark them as unknown or requiring verification.

## 6. Recommended API Categories

Use the actual API definitions to group operations by domain.

Possible categories include:

- Identity and access.
- Asset management.
- Marketplace search.
- Reservation lifecycle.
- Allocation.
- Pricing.
- Notifications.
- Administrative operations.
- Model-backed capabilities, if exposed through an API.

These categories are organizational examples, not confirmation that every category has a complete API implementation.

## 7. Validation Procedure

### Step 1: Extract the contract inventory

Enumerate operations from the authoritative OpenAPI and gRPC definitions.

For each operation, record its method, path or RPC name, request schema, response schema, and documented errors.

### Step 2: Locate the entry point

Find the gateway route, HTTP controller, RPC handler, or equivalent entry point.

Verify that routing and request handling correspond to the declared contract.

### Step 3: Identify the owner

Trace the entry point to the service responsible for the domain behavior.

Verify that ownership matches the data-ownership and architecture documentation.

### Step 4: Trace state and side effects

Identify:

- Database reads and writes.
- Transaction boundaries.
- Cache interactions.
- Events published or consumed.
- External integrations.
- Asynchronous follow-up work.

Confirm that side effects are consistent with the documented contract and failure semantics.

### Step 5: Validate security and errors

Verify authentication, authorization, input validation, and error mapping.

For state-changing operations, review concurrency control and idempotency requirements.

### Step 6: Identify test evidence

Locate applicable unit, contract, integration, and end-to-end tests.

Record the actual test command, execution environment, and result. A test file that has not been executed is not evidence of a passing test.

### Step 7: Record gaps

Classify any discrepancy and assign an owner or follow-up action.

## 8. Traceability Statuses

Use explicit status values:

- **Verified:** Contract, implementation, ownership, and required evidence have been checked.
- **Implemented, unverified:** An implementation has been located, but sufficient validation evidence is unavailable.
- **Contract only:** A contract exists, but a corresponding implementation has not been verified.
- **Implementation only:** An implementation exists, but the corresponding contract or requirement is missing or unclear.
- **Mismatch:** Implementation behavior differs from the contract or requirement.
- **Blocked:** Verification depends on an unavailable dependency or environment.
- **Not applicable:** The traceability field genuinely does not apply, with a recorded reason.

Do not label an operation verified solely because its source file exists.

## 9. Important Validation Cases

Depending on the operation, validation should cover:

- Valid requests.
- Missing and malformed fields.
- Unsupported values.
- Authentication failures.
- Authorization failures.
- Resource-not-found behavior.
- Conflicting state transitions.
- Capacity and concurrency violations.
- Duplicate requests.
- Dependency timeouts.
- Persistence failures.
- Event-publication failures.
- Error-response compatibility.
- Pagination and filtering boundaries, where applicable.

Not every case applies to every endpoint. The required cases should follow the operation's contract and risk profile.

## 10. Cross-Service Workflow Validation

For workflows spanning multiple services, trace the full path rather than stopping at the initial API response.

For example, a reservation-related workflow may involve:

1. API request validation.
2. Identity and authorization checks.
3. Reservation-state validation.
4. Capacity enforcement.
5. Persistence of the authoritative state.
6. Event publication, if required.
7. Downstream processing.
8. Final outcome and diagnostic evidence.

The exact sequence must be confirmed against the implementation. The example does not prescribe a transaction strategy or guarantee that these steps are already implemented.

## 11. Gap Classification

Record findings using a consistent classification:

| Finding | Meaning | Typical follow-up |
|---|---|---|
| Missing implementation | Contract exists without verified behavior | Implement the operation or update scope |
| Missing contract | Behavior exists without a clear API definition | Document and review the interface |
| Ownership ambiguity | No clear authoritative service | Resolve service and data ownership |
| Contract mismatch | Request, response, or errors differ from the contract | Align implementation and specification |
| Missing security control | Required access check is absent or unverified | Implement and test the control |
| Missing test evidence | Required behavior lacks verified validation | Add and execute appropriate tests |
| Unclear side effects | Data or event behavior is undocumented | Document and validate the workflow |

## 12. Completion Criteria

API-to-service traceability is sufficiently complete for a stated scope when:

- The relevant API inventory has been extracted.
- Each operation has a documented owner.
- Relevant data and event effects are identified.
- Security and error requirements are traceable.
- Required tests are mapped to operations.
- Validation evidence is recorded.
- Material mismatches and gaps are assigned or explicitly accepted.
- The report clearly identifies unverified areas.

## 13. Maintenance

Repeat traceability checks when:

- An API contract changes.
- A service boundary changes.
- A new endpoint or RPC method is introduced.
- Data ownership changes.
- Event side effects change.
- Authentication or authorization behavior changes.
- Integration tests reveal a mismatch.

Keep this document consistent with the API specifications, architecture documentation, event contracts, data-ownership documentation, and final validation reports.