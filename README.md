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

## Stack & Version Baseline

- **Java 25** & **Spring Boot 4.2.0**: Bumped intentionally from Spring Boot `4.0.x` (whose free OSS support ends on 31 December 2026) to `4.2.0` (supported through 31 December 2027). Uses Spring Boot 4 starter conventions (`spring-boot-starter-webmvc`, `spring-boot-starter-flyway`, `spring-boot-starter-aspectj`, and `*-test` starters).
- **No Lombok**: Uses Java 25 `record`s for DTOs and value objects, and explicit hand-written JPA entities to avoid `@Data`/lazy-loading traps and compiler coupling (formal ADR to follow).
- **Supporting libraries (pinned in root `pom.xml`)**:
  - `resilience4j` `2.4.0` (first release with `resilience4j-spring-boot4`)
  - `springdoc-openapi-starter-webmvc-ui` `3.2.1` (Spring Boot 4.2 compatible)
  - `bucket4j` `8.23.0` (`bucket4j_jdk17-core` / `bucket4j_jdk17-lettuce`)
  - `jqwik` `1.9.3` (pinned before 1.10+; JUnit Platform discovery to be verified when added)
  - `wiremock-standalone` `3.13.2`
