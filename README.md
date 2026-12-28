# ledgerline

A backend payments engine built with Java and Spring Boot to practice safe, reliable money handling (idempotency, double-entry bookkeeping, concurrency control, and handling bank timeouts).

**All money movement is simulated. No real payments.**

## Project Structure (Monorepo Layout)

This project uses a **monorepo**, which simply means all parts of Ledgerline live inside one Git repository instead of separate repositories.

> **Note:** This is the planned layout. The folders below will be created step by step in upcoming checkpoints.

```text
ledgerline/
├── common/                # Shared library (Money, ErrorResponse, correlation ID constants)
├── services/
│   ├── payments-api/      # Public API that merchants call (port 8080)
│   ├── ledger-service/    # Keeps the double-entry money records (port 8081)
│   └── bank-simulator/    # Fake bank that can succeed, be slow, fail, or hang (port 8082)
├── frontend/              # Simple React + Vite web UI (login, payments, timeline)
├── infra/                 # Infrastructure files (e.g., Docker Compose, database setup)
└── docs/
    └── adr/               # Short notes explaining important design decisions (ADRs)
```

### What each folder does
- **`common/`** — Pure Java shared library (no Spring web code) holding the Money value type, standard ErrorResponse shape, and correlation ID constants shared across services.
- **`services/payments-api/`** — The main entry point for merchants. It handles API keys, creates payments, prevents duplicate charges (idempotency), tracks payment status changes, and talks to the ledger and the fake bank.
- **`services/ledger-service/`** — The "accounting book" of the system. It stores accounts, journal entries, and balances using double-entry bookkeeping. Only `payments-api` is allowed to call it.
- **`services/bank-simulator/`** — A fake bank service used for testing and demos. We can make it succeed normally, respond slowly, return an error, or accept a request and hang.
- **`frontend/`** — A small React app built with Vite containing four pages: login, payments list, create payment, and payment timeline.
- **`infra/`** — Setup files needed to run the project locally (such as Docker Compose configuration for the databases).
- **`docs/adr/`** — **Architecture Decision Records (ADRs)**: short, simple markdown files that write down *why* we chose one approach over another.
