# Pricing Flow


---

# `docs/08-workflows/pricing-flow.md`

```markdown
# Pricing Workflow

## Purpose

Pricing calculates a point-in-time quote for a reservation request.

---

## Flow

```text
Client
   |
   v
Gateway
   |
   v
Pricing Service
   |
   +--> Validate input
   |
   +--> Load pricing context
   |
   +--> Base Price Rule
   |
   +--> Demand Rule
   |
   +--> Time Rule
   |
   +--> Provider Rule
   |
   v
Final Price
   |
   v
Price Quote
