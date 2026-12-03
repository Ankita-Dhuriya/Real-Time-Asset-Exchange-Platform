
---

# `docs/04-api/pagination-filtering-sorting.md`

```markdown
# Pagination, Filtering, and Sorting

## Purpose

Collection APIs must avoid returning unbounded result sets.

Examples:

```text
GET /api/v1/assets
GET /api/v1/reservations
GET /api/v1/marketplace/search