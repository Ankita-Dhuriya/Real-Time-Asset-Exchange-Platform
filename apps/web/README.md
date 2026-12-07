# Readme

# Real-Time Asset Exchange — Web Application

The web application is the primary user interface for the Real-Time Asset Exchange platform.

It is implemented using:

- React
- TypeScript
- Vite
- React Router
- Zustand

The application is designed around a typed, API-driven frontend architecture.

---

## Responsibilities

The web application provides user-facing workflows for:

- authentication;
- asset discovery;
- asset availability;
- reservation management;
- allocation visibility;
- pricing visibility;
- operational status;
- platform dashboards.

The frontend does not own transactional business rules.

Critical business decisions remain authoritative in backend services.

---

## Architecture

```text
Browser
   │
   ▼
React Application
   │
   ├── Routes
   │
   ├── Pages
   │
   ├── Components
   │
   ├── Hooks
   │
   ├── Stores
   │
   ├── API Clients
   │
   └── Domain Types
   │
   ▼
Gateway API
   │
   ├── Identity
   ├── Marketplace
   ├── Asset
   ├── Reservation
   ├── Allocation
   └── Pricing