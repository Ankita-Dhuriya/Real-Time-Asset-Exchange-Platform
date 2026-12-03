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

All API error responses must follow the canonical `ErrorResponse` contract with `code`, `message`, and `requestId` (plus optional `details` when applicable):

```json
{
  "code": "CAPACITY_UNAVAILABLE",
  "message": "The requested capacity is no longer available.",
  "requestId": "req-01J8XYZ987",
  "details": [
    {
      "field": "assetId",
      "code": "UNAVAILABLE",
      "message": "The asset cannot be reserved for the requested interval."
    }
  ]
}