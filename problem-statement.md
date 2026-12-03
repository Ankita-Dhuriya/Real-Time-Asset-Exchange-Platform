
---

# `docs/00-overview/problem-statement.md`

```markdown
# Problem Statement

## Background

Many organizations operate physical or digital resources that are
distributed across providers, locations, time windows, and capacity pools.

Customers often need to determine:

- what resources are available
- when they are available
- how much capacity remains
- how much the request will cost
- which provider can fulfill it
- whether the reservation is actually confirmed

Traditional systems often separate these concerns across disconnected
applications.

## Core Problem

The platform needs to coordinate:

```text
Discovery
    +
Availability
    +
Capacity
    +
Pricing
    +
Reservation
    +
Allocation