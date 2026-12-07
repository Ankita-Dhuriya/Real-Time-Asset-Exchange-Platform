# Readme

# Business Workflows

## 1. Purpose

This section documents the end-to-end workflows that connect the asset,
reservation, allocation, and supporting services.

Each workflow describes the expected sequence of operations, authoritative
state changes, failure handling, and recovery behavior.

The workflows should remain consistent with the API contracts, event
contracts, domain state machines, and implementation.

## 2. Workflow Principles

All workflows should follow these principles:

- Define a clear business trigger and expected outcome.
- Identify the service that owns each authoritative state change.
- Validate authorization and domain constraints before accepting commands.
- Protect concurrent operations from violating domain invariants.
- Use idempotency for retryable commands where appropriate.
- Make asynchronous processing and eventual consistency explicit.
- Define timeouts, retries, and terminal failure outcomes.
- Provide correlation identifiers across service boundaries.
- Record significant business state transitions for audit and troubleshooting.
- Avoid assuming that a distributed workflow can be rolled back atomically.

## 3. Primary Workflows

### 3.1 Asset Registration and Publication

Typical sequence:

1. An authorized user submits asset details.
2. The asset service validates required fields and domain rules.
3. The service persists the asset in its authoritative data store.
4. The asset becomes available for discovery according to its lifecycle state.
5. An asset-created or asset-updated event is published if supported.
6. Search or read projections are updated asynchronously where applicable.

Failure considerations:

- Invalid asset details must not create a partial record.
- Repeated requests must follow the API's idempotency policy.
- Search-index failure must not silently corrupt authoritative asset data.
- An unpublished or inactive asset must not become reservable accidentally.

### 3.2 Asset Discovery

Typical sequence:

1. A client submits search criteria.
2. The marketplace validates and normalizes the criteria.
3. The search service retrieves matching assets.
4. Results are filtered according to supported visibility and lifecycle rules.
5. The API returns the results with clearly defined availability semantics.

Search results may be eventually consistent. A matching result does not necessarily
guarantee that capacity remains available when a reservation is submitted.

The reservation workflow must validate capacity against authoritative state.

### 3.3 Reservation Creation

Typical sequence:

1. A client submits a reservation command.
2. The gateway authenticates the request and applies request policies.
3. The reservation service validates the asset, requested interval, quantity,
   and applicable business rules.
4. The service checks idempotency when required.
5. The service atomically secures the necessary capacity.
6. The reservation is persisted in its initial state.
7. The service publishes or schedules relevant follow-up work using the
   configured reliable publication mechanism.
8. The API returns the reservation result.

Failure considerations:

- Insufficient capacity must produce a defined business response.
- Duplicate requests must not create duplicate logical reservations.
- A failed transaction must not leave capacity held without a corresponding
  authoritative reservation.
- A client timeout does not prove that the operation failed.

### 3.4 Reservation Confirmation

Typical sequence:

1. The client or an authorized system submits a confirmation command.
2. The reservation service loads the current reservation state.
3. The service verifies that confirmation is allowed.
4. The service checks expiration and capacity conditions.
5. The state transition and required capacity changes are committed.
6. Relevant events or notifications are scheduled.
7. The caller receives the confirmation result.

Confirmation must be coordinated with expiration and cancellation so that
competing commands cannot produce incompatible final states.

### 3.5 Reservation Cancellation

Typical sequence:

1. An authorized caller requests cancellation.
2. The reservation service validates the request and current state.
3. The service applies the cancellation policy.
4. Any capacity release is performed safely and exactly once at the logical
   operation level.
5. The updated state is persisted.
6. Relevant events or notifications are scheduled.
7. The result is returned to the caller.

The service must define behavior for repeated cancellation requests and for
cancellation attempts against reservations that are already completed,
expired, or otherwise terminal.

### 3.6 Reservation Expiration

Typical sequence:

1. A scheduled worker or expiration mechanism identifies a candidate
   reservation whose deadline has passed.
2. The worker re-checks the authoritative reservation state and deadline.
3. The reservation service performs the permitted expiration transition.
4. Any associated capacity hold is released safely.
5. Relevant events or notifications are scheduled.
6. Processing outcomes are recorded for monitoring and recovery.

Delayed expiration processing must not invalidate a reservation that was
successfully confirmed before the expiration transition committed.

### 3.7 Allocation

Typical sequence:

1. An allocation request is received or triggered by a domain event.
2. The allocation service validates eligibility and constraints.
3. The service determines a suitable asset or resource assignment.
4. The allocation is persisted according to the allocation model.
5. Any required capacity or reservation relationship is updated.
6. An allocation event or notification is published if supported.
7. The resulting allocation state is exposed through the relevant API.

Allocation failures must have explicit retry, rejection, and manual-recovery
policies. A retry must not create multiple conflicting allocations.

## 4. Cross-Service Workflow Design

A workflow may span several independently deployed services. Such a workflow
must not assume that all services participate in a single database transaction.

For multi-step operations, document:

- The workflow initiator.
- The authoritative service for each state change.
- The sequence of commands and events.
- Durable progress tracking, if applicable.
- Timeout and retry behavior.
- Duplicate-message handling.
- Compensation or recovery actions.
- Terminal success and failure states.
- Operational alerts and manual intervention procedures.

Use a saga or explicit orchestration mechanism when the business process
requires coordinated steps across service boundaries. The actual pattern
should be selected according to the workflow's consistency requirements.

## 5. Workflow Observability

Each workflow should expose enough information to reconstruct its progress.

Recommended fields include:

- Correlation ID.
- Workflow or operation ID.
- Reservation ID, where applicable.
- Asset ID, where applicable.
- Current workflow stage.
- Attempt count.
- Outcome category.
- Failure classification.
- Timestamps for important transitions.

Do not place secrets, access tokens, or unnecessary personal information in
logs or event payloads.

## 6. Workflow Testing

Tests should cover:

- Successful completion.
- Invalid initial state.
- Duplicate command delivery.
- Timeout after a successful state change.
- Temporary dependency failure.
- Persistent dependency failure.
- Delayed and duplicate events.
- Concurrent commands.
- Partial workflow completion.
- Retry exhaustion and manual recovery.
- Recovery after service restart.

Integration and end-to-end tests should verify persisted outcomes and
cross-service invariants, not merely individual service responses.

## 7. Related Documentation

See the following documentation areas:

- `docs/04-api/` for request and response contracts.
- `docs/05-events/` for event delivery and recovery behavior.
- `docs/06-data/` for consistency, ownership, and caching.
- `docs/07-domain/` for asset, reservation, capacity, and concurrency rules.
- `docs/09-reliability/` for failure handling and recovery.
- `docs/adrs/` for architecture decisions.

## 8. Implementation Status

The sequences above describe expected workflow behavior. Verify each step
against the current service code, database migrations, event definitions,
and automated tests before treating it as an implemented capability.