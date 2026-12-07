# Readme

# Reliability Documentation

## Purpose

This directory defines how the Real-Time Asset Exchange maintains correctness and availability when components fail, requests are retried, messages are duplicated, providers become unavailable, or concurrent operations target the same resources.

---

## Reliability Scope

Reliability covers:

- retries
- idempotency
- concurrency control
- timeouts
- circuit breaking
- graceful degradation
- Kafka failure
- database failure
- provider failure
- reconciliation
- disaster recovery
- reliability testing

---

## Reliability Architecture

```text
                    Internet
                       |
                       v
                  ┌─────────┐
                  │ Gateway │
                  └────┬────┘
                       |
            ┌──────────┼──────────┐
            v          v          v
       Marketplace Reservation  Pricing
                       |
                       v
                  PostgreSQL
                       |
                    Outbox
                       |
                       v
                     Kafka
                       |
             ┌─────────┼─────────┐
             v         v         v
        Allocation Notification Forecasting
             |
             v
        Provider APIs
