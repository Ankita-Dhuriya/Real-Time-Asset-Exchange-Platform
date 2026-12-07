# Database Schema


---

## `docs/06-data/database-schema.md`

```markdown
# Database Schema

## Logical Relationship

```text
users
  |
  +---- reservations
  |
  +---- providers
             |
             +---- assets
                     |
                     +---- capacity
                     |
                     +---- availability
                     |
                     +---- price_rules
                     |
                     +---- reservations
                              |
                              +---- allocations