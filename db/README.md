# Readme

# Database

This directory contains the relational database schema, migrations, seed data, and production-oriented SQL queries for the Real-Time Asset Exchange platform.

The target production database is PostgreSQL.

---

## 1. Database Architecture

```text
                       ┌─────────────────────┐
                       │   API Gateway       │
                       └──────────┬──────────┘
                                  │
          ┌───────────────────────┼────────────────────────┐
          │                       │                        │
          ▼                       ▼                        ▼
     Identity Service       Asset Service          Reservation Service
          │                       │                        │
          └───────────────────────┼────────────────────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │   PostgreSQL    │
                         │   Primary DB    │
                         └────────┬────────┘
                                  │
                    ┌─────────────┼─────────────┐
                    ▼             ▼             ▼
                Read Replica   Analytics     Event/Outbox