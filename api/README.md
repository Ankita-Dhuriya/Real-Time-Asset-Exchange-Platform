# Readme

# Asset Exchange API Contracts

This directory contains the API contracts for the Asset Exchange platform.

The contracts are designed to provide a stable boundary between:

- Web/mobile clients
- Gateway
- Marketplace
- Identity
- Asset
- Reservation
- Allocation
- Pricing
- Admin tooling
- External integrations

## Structure

```text
api/
├── README.md
├── openapi/
│   ├── openapi.yaml
│   ├── auth.yaml
│   ├── assets.yaml
│   ├── availability.yaml
│   ├── marketplace.yaml
│   ├── reservations.yaml
│   ├── allocations.yaml
│   ├── pricing.yaml
│   └── admin.yaml
│
├── examples/
│   ├── asset-create.json
│   ├── reservation-create.json
│   ├── reservation-response.json
│   ├── allocation-response.json
│   └── price-quote.json
│
└── postman/
    └── real-time-asset-exchange.json