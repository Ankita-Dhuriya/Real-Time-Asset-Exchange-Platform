# Readme

# Allocation Service

The Allocation Service converts confirmed reservations into actual
provider resource allocations.

It is responsible for:

- Matching reservations to provider resources
- Creating allocations
- Tracking allocation lifecycle
- Calling provider adapters
- Handling provider failures
- Reconciling allocation state
- Publishing allocation events
- Supporting multiple provider implementations

## Allocation lifecycle

```text
PENDING
   │
   ├── allocate successfully ──► ALLOCATED
   │
   ├── provider failure ───────► FAILED
   │
   └── cancellation ───────────► CANCELLED

ALLOCATED
   │
   └── work completed ─────────► COMPLETED