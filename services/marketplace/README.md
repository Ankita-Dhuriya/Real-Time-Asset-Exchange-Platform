# Readme

# Marketplace Service

The Marketplace Service provides the discovery and search layer for the Asset Exchange platform.

It is responsible for:

- Asset search
- Provider filtering
- Asset type filtering
- Asset status filtering
- Text search
- Pagination
- Availability-aware search
- Search document indexing
- Event-driven search index updates
- Redis-ready caching infrastructure
- OpenSearch integration configuration

## Architecture

```text
                    ┌──────────────────────┐
                    │      Gateway         │
                    └──────────┬───────────┘
                               │
                               ▼
                    ┌──────────────────────┐
                    │  Marketplace Service │
                    ├──────────────────────┤
                    │ Search Controller    │
                    │ Search Service       │
                    │ Availability Search  │
                    └──────────┬───────────┘
                               │
                  ┌────────────┴────────────┐
                  ▼                         ▼
        ┌──────────────────┐      ┌──────────────────┐
        │   Search Index   │      │      Redis       │
        │    OpenSearch    │      │     Cache        │
        └──────────────────┘      └──────────────────┘
                  ▲
                  │
          Event-driven updates
                  │
        ┌─────────┴─────────┐
        │                   │
        ▼                   ▼
 AssetCreatedEvent   CapacityUpdatedEvent
        │                   │
        └─────────┬─────────┘
                  ▼
          Event Consumers