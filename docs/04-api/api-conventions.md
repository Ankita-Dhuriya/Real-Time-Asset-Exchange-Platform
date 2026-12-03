# Api Conventions

# API Conventions

## Purpose

Define consistent API design and implementation conventions for the Real-Time Asset Exchange platform.

Use resource-oriented paths, explicit HTTP methods, JSON request and response bodies where appropriate, and stable error representations. Keep API definitions, examples, and service implementations aligned.

## Contract Sources

Use the repository's API artifacts as follows:

- `api/openapi/` — API contract definitions.
- `api/examples/` — representative request and response examples.
- `api/postman/` — request collection for manual or automated exploration.
- Service code and tests — evidence of implemented runtime behavior.

A contract file alone does not prove that an endpoint is implemented or that its documented behavior has been tested.

## Resource Naming

Use nouns to identify resources and HTTP methods to express the operation.

Illustrative patterns include:

- `GET /assets` — list or search assets.
- `GET /assets/{assetId}` — retrieve an asset.
- `POST /assets` — create an asset, if supported by the service.
- `GET /reservations/{reservationId}` — retrieve a reservation.
- `POST /reservations` — request a reservation.
- `POST /reservations/{reservationId}/cancel` — request cancellation if this action-oriented pattern is part of the established contract.

These examples are conventions, not a declaration that each route exists. The OpenAPI specification must define the actual paths.

Avoid creating multiple routes that perform the same business operation without a documented compatibility reason.

## HTTP Method Semantics

- `GET` retrieves data and should not intentionally change business state.
- `POST` submits a command or creates a resource when defined by the contract.
- `PUT` replaces a resource representation when full replacement semantics are intended.
- `PATCH` applies a partial update when supported.
- `DELETE` requests deletion when deletion is allowed by the domain.

Do not use a method solely because it is convenient. Its semantics must match the operation, authorization requirements, and retry behavior.

## Request Validation

Validate input at the API boundary and enforce domain invariants in the owning service.

Validation should cover, where applicable:

- Required fields.
- Type and format constraints.
- Length and range limits.
- Valid enum values.
- Identifier formats.
- Date and time consistency.
- Pagination bounds.
- Filter and sort allowlists.
- Cross-field business rules.
- Authorization to access the referenced resource.

Reject invalid input with a stable machine-readable error. Do not silently transform invalid values in ways that change the caller's intended operation.

## Pagination, Filtering, and Sorting

List endpoints should define pagination behavior explicitly.

Document:

- Supported filter fields.
- Supported sort fields and directions.
- Default page size.
- Maximum page size.
- Whether ordering is stable.
- How the next page is represented.
- Behavior when records change between requests.

Use an allowlist for fields that can be sorted or filtered. Do not directly interpolate user-provided field names into database queries.

Cursor-based pagination may be appropriate for large or frequently changing datasets, but the selected approach must match the actual API contract.

## Authentication and Authorization

Protected endpoints should specify their authentication requirements and the permissions needed to access or modify a resource.

Authorization should be enforced server-side. Frontend visibility rules are not a security boundary.

For multi-tenant or provider-scoped resources, validate that the authenticated principal is permitted to access the requested tenant, provider, asset, reservation, or administrative function.

Do not include credentials, bearer tokens, or secrets in URLs.

## Idempotency and Retries

Write operations that may be retried after timeouts or connection failures need explicit retry semantics.

For operations that support idempotency:

1. The client supplies an idempotency key using the documented mechanism.
2. The server associates the key with the authenticated caller and relevant operation.
3. The server records the operation result durably according to the implementation.
4. Repeated requests with the same key do not create duplicate business effects.
5. Reuse of a key with a materially different request is rejected or handled according to the contract.

The implementation must define key scope, retention, concurrency behavior, and response replay semantics.

Do not claim idempotency merely because a request contains a unique identifier.

## Response Design

Successful responses should be predictable and documented. Use appropriate HTTP status codes and a stable response schema.

Where applicable:

- Return `200 OK` for successful requests that return a representation.
- Return `201 Created` when a resource is created and the contract uses creation semantics.
- Return `202 Accepted` only when processing has been accepted but is not yet complete.
- Return `204 No Content` when the operation succeeds and no response body is intended.

The exact status code must match the endpoint contract. Avoid changing status codes or response fields without considering client compatibility.

## Error Responses

Errors should include a stable code and a safe message. Validation failures may include field-level details. Include a request or correlation identifier when available.

Never expose stack traces, SQL statements, internal hostnames, credentials, or sensitive data to API consumers.

See `docs/04-api/error-model.md` for the error-response conventions.

## Compatibility

Treat changes to public request fields, response fields, status codes, error codes, and event-triggering behavior as contract changes.

Prefer additive changes when backward compatibility is required. Removing or changing a field requires a documented migration or versioning strategy.

Run contract tests and update examples when changing API definitions.

## Observability

API handling should provide useful operational signals, including:

- Request count by route template and method.
- Latency distribution.
- Error count by stable error category.
- Rate-limit outcomes.
- Dependency failures.
- Correlation or trace identifiers in logs.

Avoid recording credentials, sensitive request bodies, or unbounded identifiers as metric labels.

## Review Checklist

- The route and method match the resource operation.
- Request and response schemas are defined.
- Authentication and authorization are documented.
- Validation and error behavior are consistent.
- Retry and idempotency semantics are explicit.
- Examples match the schema.
- Contract tests cover important behavior.
- Sensitive data is excluded from logs and error responses.
- The implementation status is represented accurately.

## Related Documents

- `docs/04-api/error-model.md`
- `docs/05-events/delivery-semantics.md`
- `docs/06-data/consistency-model.md`
- `docs/07-domain/concurrency-control.md`
- `docs/10-security/trust-boundaries.md`
- `docs/18-validation/api-service-traceability.md`