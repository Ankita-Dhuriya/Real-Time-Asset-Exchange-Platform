# Adr 008 Event Delivery Semantics


---

# 9. `docs/adrs/ADR-008-event-delivery-semantics.md`

```markdown
# ADR-008: At-Least-Once Event Delivery

## Status

Accepted

## Date

2026-09-28

## Context

Distributed event delivery can encounter:

- Producer retries
- Consumer crashes
- Network interruptions
- Broker failures
- Consumer rebalancing

Guaranteeing exactly-once business effects across all external systems would introduce significant complexity.

## Decision

Use at-least-once event delivery.

Consumers must therefore be designed to tolerate duplicate events.

## Event Processing Model

```text
Producer
   |
   v
Kafka
   |
   v
Consumer
   |
   +--> Process
   |
   +--> Persist idempotency / business state
   |
   v
Acknowledge