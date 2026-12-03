# Error Model

# Error Model

## Purpose

Define a consistent, safe, and machine-readable error model for API consumers and internal callers.

An error response should help a caller understand whether a request was invalid, unauthorized, unavailable, conflicting with current state, or unsuccessful because of an internal failure. It must not expose sensitive implementation details.

## Error Categories

Use stable error codes to distinguish error categories. The following categories are recommendations; use the actual codes defined in the API contracts and shared libraries.

| Category | Meaning | Typical HTTP status |
|---|---|---|
| Validation | Request fields or business input are invalid | 400 |
| Authentication | Caller identity is missing or invalid | 401 |
| Authorization | Caller lacks permission for the operation | 403 |
| Not found | Requested resource does not exist or is not visible to the caller | 404 |
| Conflict | Requested transition conflicts with current state | 409 |
| Rate limited | Caller has exceeded an applicable request limit | 429 |
| Dependency unavailable | A required dependency cannot currently serve the request | 503 |
| Internal error | Unexpected server-side failure | 500 |

The table is guidance, not a replacement for endpoint-specific contracts. Do not disclose resource existence through error differences when doing so would violate a security boundary.

## Error Response Shape

Use a consistent schema in the API contract. A conceptual example is:

    {
      "code": "RESERVATION_CONFLICT",
      "message": "The requested capacity is no longer available.",
      "requestId": "example-request-id",
      "details": [
        {
          "field": "assetId",
          "code": "UNAVAILABLE",
          "message": "The asset cannot be reserved for the requested interval."
        }
      ]
    }

This example illustrates the information that may be useful; it does not assert that the repository currently returns this exact schema or these exact error codes.

The response should contain only fields supported by the published contract. Omit optional fields when they do not apply.

## Stable Error Codes

Error codes are part of the client-facing contract. They should be:

- Stable across deployments.
- Independent of internal exception class names.
- Specific enough to support client decisions.
- Documented with their meaning and expected recovery behavior.
- Reused consistently for the same semantic failure.

Do not expose raw exception messages as error codes. Internal exception messages may contain SQL, filesystem paths, service addresses, or other implementation details.

## Validation Errors

Validation errors should identify invalid fields where doing so is safe and useful.

For each field-level issue, define:

- The field or parameter.
- A stable validation code.
- A safe description.
- Whether the caller can correct and retry the request.

Avoid returning sensitive submitted values. A validation response should not echo credentials, tokens, payment information, or other protected data.

## Authentication and Authorization Errors

Authentication errors should not reveal secrets or internal identity-provider details.

Authorization errors should communicate that the action is not permitted without exposing information about protected resources beyond what the caller is authorized to know.

Server-side authorization remains mandatory even if the frontend hides unavailable actions.

## Conflict and Concurrency Errors

A conflict may occur when:

- Capacity has already been reserved.
- A reservation is no longer in a state that permits the requested transition.
- A cancellation races with allocation.
- A provider changes an asset while another operation is using it.
- An idempotency key is reused with a different request.
- An optimistic concurrency check detects a stale update.

The API should distinguish a correctable conflict from a permanent validation failure when the contract supports that distinction.

Clients should not retry a conflict blindly. They may need to refresh state, choose different capacity, or submit a new operation.

## Dependency and Timeout Errors

When a downstream dependency times out, the caller may not know whether the operation completed.

For reads, a bounded retry may be appropriate when safe. For writes, use the operation's idempotency and reconciliation semantics before retrying.

Do not translate every dependency failure into `404`, `400`, or a generic success response. Use status codes and error codes that accurately represent the failure.

## Internal Error Handling

Unexpected errors should be logged with appropriate diagnostic context and a request or trace identifier.

Client responses must not contain:

- Stack traces.
- SQL or database error details.
- Access tokens or secrets.
- Internal hostnames or private network addresses.
- Filesystem paths.
- Sensitive personal or business data.
- Raw downstream response bodies unless explicitly safe and contractually required.

The server-side log should also minimize sensitive data and follow the project's retention and access controls.

## Retry Guidance

Retry behavior should be explicit.

- Validation errors generally require a corrected request.
- Authentication failures require valid credentials or a renewed session.
- Authorization failures require an authorized caller or a permission change.
- Rate-limit responses should follow the documented retry policy and any supplied retry guidance.
- Conflicts usually require state refresh or a different business decision.
- Transient dependency errors may permit bounded retries.
- Ambiguous write outcomes require idempotency or reconciliation rather than an unconditional second write.

## Testing Requirements

Test at least:

- Invalid request payloads.
- Missing or invalid authentication.
- Insufficient authorization.
- Missing resources.
- Duplicate requests.
- Conflicting state transitions.
- Rate limiting.
- Dependency timeout and unavailable states.
- Unexpected exceptions.
- Error responses that must not reveal secrets or internal details.

Contract tests should verify response structure and stable codes where defined.

## Related Documents

- `docs/04-api/api-conventions.md`
- `docs/07-domain/concurrency-control.md`
- `docs/07-domain/cancellation.md`
- `docs/09-reliability/consistency-recovery.md`
- `docs/10-security/trust-boundaries.md`
- `docs/18-validation/api-service-traceability.md`