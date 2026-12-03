# Ledgerline

A payments engine in Java & Spring Boot: idempotent payments API, double-entry ledger, saga-based transfers, signed webhooks, and reconciliation.

**All money movement is simulated — no real payments or real funds are processed.**

## Monorepo Layout

```text
ledgerline/
├── services/
│   ├── payments-api/      # Port 8080 — Public REST API for merchants, idempotency, saga orchestrator, outbox & webhooks
│   ├── ledger-service/    # Port 8081 — Internal double-entry ledger, holds, balances & concurrency invariants
│   └── bank-simulator/    # Port 8082 — Simulated external bank (latency/failures/callbacks & settlement CSVs)
├── tools/
│   ├── reconciler/        # Streaming sort-merge reconciliation engine (CLI + scheduled job)
│   └── chaos/             # Toxiproxy failure-injection scenario runner & steady-state invariant checker
├── frontend/              # React + Vite dashboard (payments, live saga visualizer, ledger explorer, webhooks, reconciliation)
├── infra/                 # Docker Compose, Prometheus/Grafana configs, Toxiproxy config & deployment scripts
└── docs/
    └── adr/               # Architecture Decision Records (ADRs) documenting key design trade-offs
```

> Note: A shared `common/` Maven module (for immutable `Money` value types, error models, and correlation-ID constants with no Spring web dependencies) will also sit alongside the services under the multi-module Maven build.
