# Adr 005 Opensearch


---

# 6. `docs/adrs/ADR-005-opensearch.md`

```markdown
# ADR-005: OpenSearch for Marketplace Search

## Status

Accepted

## Date

2026-09-28

## Context

Marketplace discovery requires capabilities that are better suited to a search engine than a transactional relational database.

Examples include:

- Text search
- Filtering
- Sorting
- Provider filtering
- Asset type filtering
- Search relevance
- Availability-oriented discovery
- High-volume read workloads

The search index is derived from authoritative domain data.

## Decision

Use OpenSearch as the marketplace search and discovery engine.

The Marketplace Service maintains an `AssetSearchDocument` representation optimized for search.

## Data Flow

```text
Asset Service
     |
     v
Asset Event
     |
     v
Kafka
     |
     v
Marketplace Consumer
     |
     v
OpenSearch