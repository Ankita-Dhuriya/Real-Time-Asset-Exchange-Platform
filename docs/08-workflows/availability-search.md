# Availability Search


---

# `docs/08-workflows/availability-search.md`

```markdown
# Availability Search Workflow

## Purpose

This workflow allows customers to discover assets that appear suitable for a requested period and capacity.

---

## Important Distinction

Search answers:

> Which assets appear available?

Reservation answers:

> Can this request actually be committed?

Search is therefore not authoritative.

---

## Flow

```text
Customer
   |
   v
Gateway
   |
   v
Marketplace
   |
   +--> Redis
   |
   +--> OpenSearch
   |
   v
Search Results