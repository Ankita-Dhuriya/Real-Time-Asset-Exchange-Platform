# Adr 007 Idempotency

# ADR-007: Idempotency for Retried Operations

## Status

Accepted

## Date

2026-09-28

## Context

Distributed systems frequently encounter:

- Client retries
- Network timeouts
- Gateway retries
- Duplicate messages
- Consumer restarts
- Provider retry operations

A retry of a reservation or allocation command must not create a second business operation.

## Decision

Use explicit idempotency keys for operations where duplicate execution could produce an incorrect business result.

The public API supports:

`Idempotency-Key`

The idempotency record should associate:

- Key
- Request identity
- Operation
- Request hash where applicable
- Response
- Status
- Creation timestamp
- Expiration/retention

## Reservation Example

```text
Client
  |
  | POST reservation
  | Idempotency-Key: abc123
  v
Reservation Service
  |
  +--> Existing key?
         |
      +--+--+
      |     |
     Yes    No
      |     |
 Return   Execute
 Existing   |
 Response   v
         Store result