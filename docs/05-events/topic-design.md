# Topic Design

# Event Topic Design

## Purpose

Define principles for naming, organizing, securing, and operating event topics used by the Real-Time Asset Exchange platform.

Topics should represent clear event streams with known producers, consumers, schemas, retention needs, ordering assumptions, and recovery requirements.

The actual broker topic names and configuration must be verified against deployment files and application configuration before they are treated as implemented.

## Topic Design Principles

1. Group events by business domain and lifecycle where that improves ownership and operations.
2. Use consistent, documented topic naming.
3. Keep event schemas explicit and versioned according to the project's compatibility policy.
4. Choose partition keys based on ordering requirements.
5. Set retention according to recovery, replay, and data-governance needs.
6. Define topic ownership and consumer responsibilities.
7. Apply least-privilege producer and consumer permissions.
8. Avoid using a topic as an unstructured dumping ground for unrelated messages.
9. Do not create a separate topic for every event type unless the operational and semantic benefits justify it.

## Event Families

The repository's event structure includes the following conceptual families:

| Family | Representative event types | Typical purpose |
|---|---|---|
| Asset | Asset created, asset updated | Communicate asset lifecycle changes |
| Capacity | Capacity updated | Update capacity-dependent views |
| Reservation | Reservation created, confirmed, cancelled, expired | Communicate reservation transitions |
| Allocation | Allocation created, allocation completed | Communicate allocation progress |
| Payment | Payment status changed | Placeholder integration; not evidence of a real payment flow |
| Forecasting | Demand forecast generated, anomaly detected | Communicate analytical outputs |

These are event families from the project structure. The final topic layout must be based on the actual producer and consumer configuration.

## Naming Convention

Adopt one consistent naming scheme across environments. A scheme may include an application or domain prefix, event family, and environment-specific deployment mapping.

For example, a logical event family may be called `reservation-events` in documentation while the deployed topic uses an environment prefix.

The exact names should be centralized in configuration or deployment artifacts rather than duplicated as unrelated string literals throughout the codebase.

Topic names should:

- Be readable and stable.
- Avoid personal or secret information.
- Avoid unnecessary environment ambiguity.
- Follow the broker's naming restrictions.
- Have documented ownership.

## Event Envelopes

Where the event contract defines a shared envelope, document its common fields and semantics.

Potential fields include:

- Event ID.
- Event type.
- Schema version.
- Occurrence time.
- Aggregate identifier.
- Correlation identifier.
- Causation identifier.
- Event payload.

Only fields that exist in the schema should be treated as guaranteed. Different event families may have different payload requirements.

Business event payloads should communicate facts that consumers need without unnecessarily exposing unrelated internal database structures.

## Producers and Consumers

Every topic or logical stream should document:

- Producing service.
- Consuming services.
- Event types published.
- Partition key.
- Ordering requirements.
- Delivery assumptions.
- Schema compatibility policy.
- Retention policy.
- Retry and dead-letter behavior.
- Monitoring and alert ownership.

A topic should not be introduced without a defined producer and a clear reason for its consumers to receive the event.

Consumers should ignore or safely handle event types they do not support according to the documented contract. They must not silently misinterpret an unknown event.

## Retention and Replay

Retention should be long enough for the intended recovery and replay requirements, subject to storage cost and data-governance obligations.

Decisions should account for:

- Normal processing delay.
- Maximum expected outage.
- Consumer recovery time.
- Replay window.
- Message volume.
- Payload size.
- Privacy and retention constraints.

Broker retention is not a substitute for an authoritative business database or a formal audit-retention policy.

If a consumer must rebuild its state from events, document the full source of history and the limitations of the retained event stream.

## Partitioning

Select partition keys according to the entity whose events must be ordered. Common candidates include asset, reservation, or allocation identifiers.

The partition count should support required throughput without creating unnecessary operational overhead. Validate key skew and consumer parallelism through load testing.

See `docs/05-events/partitioning-strategy.md`.

## Security

Apply least privilege to producer and consumer identities.

Controls should cover:

- Which services may publish to a topic.
- Which services may consume from a topic.
- Environment isolation.
- Transport security where supported.
- Secret storage and rotation.
- Access to retained and dead-letter messages.
- Sensitive fields in payloads and logs.

Do not place credentials or bearer tokens in event payloads.

## Schema Evolution

Schema changes must consider all active producers and consumers.

Prefer compatible changes when possible. Breaking changes require a migration or versioning plan that identifies rollout order, compatibility windows, and retirement criteria for older schemas.

Validate schema changes in automated tests or a schema-validation process where the repository supports it.

## Operational Monitoring

Monitor, where supported:

- Publish failures.
- Consumer lag.
- Processing errors.
- Retry and dead-letter volume.
- Topic storage growth.
- Partition skew.
- Message processing latency.
- Authentication and authorization failures.

Alerts should identify an actionable operational problem rather than trigger on every transient error.

## Review Checklist

Before adding or changing a topic, confirm:

- Business purpose is clear.
- Producer and consumers are identified.
- Schema and version policy are documented.
- Key and ordering requirements are explicit.
- Retention is justified.
- Retry, dead-letter, and replay behavior are defined.
- Access permissions are scoped appropriately.
- Monitoring and recovery procedures exist.
- The topic matches the architecture and service ownership model.

## Related Documents

- `docs/05-events/delivery-semantics.md`
- `docs/05-events/event-failure-handling.md`
- `docs/05-events/partitioning-strategy.md`
- `docs/05-events/replay-strategy.md`
- `docs/06-data/data-ownership.md`
- `docs/10-security/trust-boundaries.md`
- `docs/18-validation/event-service-traceability.md`