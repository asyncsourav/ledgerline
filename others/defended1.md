# Ledgerline — DEFEND IT Notes (Topic 1)

Topic: **Repo, Monorepo Layout & Dependencies** (Level 1 — Slice 0 / Setup)
Personal study notes (ignored by Git). Written to be **understood, not memorized** — each main answer takes about **1 to 1.5 minutes** to speak out loud in normal, natural English.

## Quick Links
- [1. Project Structure (3 Services in a Monorepo)](#1-defend-it-project-structure)
- [2. Database Per Service](#2-defend-it-database-per-service)
- [3. Dependency Choices (vs QuickTix)](#3-defend-it-dependency-choices)
- [4. Scope Honesty (Simulated vs Real)](#4-defend-it-scope-honesty)

---

## 1. DEFEND IT: Project Structure

**Questions covered:**
- Why three services and a monorepo?
- What would you lose by merging them into one app?
- What would you gain by splitting further?

### Core Idea (remember this one line)
> Separate services give us **real network failures** at runtime; one Git repo keeps **development simple**.

### How to Explain It (~1.5 min)
- **Why 3 separate services (runtime):**
  - Ledgerline is split by **failure and ownership boundaries**, not just to say "microservices":
    1. **`payments-api` (port 8080):** The public front door for merchants. Handles API keys, rate limiting, idempotency, and coordinates the transfer saga.
    2. **`ledger-service` (port 8081):** The private accounting vault. Owns double-entry books, holds, and balances. Merchants never talk to it directly.
    3. **`bank-simulator` (port 8082):** Pretends to be an external bank over HTTP. I can make it slow, fail, drop responses, or send duplicate callbacks.
  - Because they run in **separate processes and communicate over HTTP**, calls can actually time out, fail halfway, or arrive twice. That forces me to solve real distributed-systems problems (saga, retries, recovery) instead of hiding them.
- **Why 1 repo / monorepo (development):**
  - All three services sit in one repository with a shared **`common`** module (for `Money`, error format, and correlation IDs).
  - If I change a shared contract, I update caller and receiver together in **one pull request** — no version mismatch between repos.
  - One Docker Compose file and one CI pipeline build and run everything together.

### Follow-ups (short & crisp)

- **What would you lose by merging all 3 into one app?**
  - If everything lived in one Spring Boot app with one Postgres DB, I could slap `@Transactional` on a single method and let Postgres roll everything back.
  - That would **artificially hide the hardest payment problems**: no real network timeouts, no "bank accepted but response dropped" case, no saga compensation, and nothing realistic for Toxiproxy to break.

- **What would you gain (and lose) by splitting further (e.g., separate webhook or reconciliation services)?**
  - **Gain:** Independent scaling and isolation — a spike in slow webhook retries wouldn't compete with payment creation for threads or memory (right now I handle that with bulkheads/separate thread pools inside `payments-api`).
  - **Loss:** Extra deployment, monitoring, and debugging overhead without adding new architectural depth for a student project. (Also, `reconciler` and `chaos` are already planned as separate CLI tools in `tools/`.)

### Quick Reminder
- Never say *"microservices are better than monoliths."*
- Say *"QuickTix fit a monolith because it had one domain; Ledgerline splits into three services specifically for independent failure and consistency boundaries."*

---

## 2. DEFEND IT: Database Per Service

**Questions covered:**
- Why separate databases?
- How do services share data without sharing tables?

### Core Idea (remember this one line)
> Separate databases guarantee **no service can bypass another service's rules** with a quick SQL query.

### How to Explain It (~1 min)
- **Strict ownership of data:**
  - `payments-api` has **`payments_db`** (port `5432`) — owns merchants, API keys, payments, idempotency records, sagas, outbox events, and webhooks.
  - `ledger-service` has **`ledger_db`** (port `5433`) — owns accounts, journal entries, postings, holds, and balances.
  - *(Note: `bank-simulator` is still a skeleton in Level 1; it gets its own store in Level 2 when I implement bank transfers and callbacks.)*
- **Why not share one Postgres DB?**
  - If both services shared one database, a bug or shortcut in `payments-api` could run `UPDATE account_balances` directly and **skip double-entry checks, overdraft checks, and append-only triggers**.
  - Separate databases force every balance change to go through `ledger-service`'s API and database constraints.
- **How services share data instead (no shared tables, no shared JPA entities):**
  - **Synchronously (REST APIs):** `payments-api` calls `ledger-service` over HTTP with correlation IDs (`X-Request-Id`, `X-Saga-Id`) and idempotency keys (e.g., place a hold, capture a hold, release a hold).
  - **Asynchronously (Transactional Outbox):** State changes write an outbox event in the same transaction; a relay later publishes events (e.g., `payment.succeeded`) to trigger webhooks without blocking or coupling tables.

### Quick Reminder
- Never put `@Entity` classes inside the `common` module — `common` is a pure Java JAR with no web or database code.

---

## 3. DEFEND IT: Dependency Choices

**Questions covered:**
- Which dependencies are new compared with QuickTix and why was each needed?

### Core Idea (remember this one line)
> I kept the QuickTix core (Spring Boot, Postgres, Redis, Bucket4j, Security, OpenAPI, WebSockets, Testcontainers) — bumped to **Java 25 + Spring Boot 4.2.0** — and added **6 targeted tools** that a payments engine specifically needs.

### How to Explain It (~1.5–2 min)
- **Why Spring Boot 4.2.0 (and Java 25)?**
  - Spring Boot `4.0.x` stops getting free OSS support on December 31, 2026; `4.2.0` is supported through December 31, 2027.
  - Versions are managed centrally in the root `pom.xml` using `<dependencyManagement>` (not `<dependencies>`), so `common` stays a lightweight plain Java JAR with no Tomcat or JPA.
- **The 6 new additions compared with QuickTix:**
  1. **Flyway** (`spring-boot-starter-flyway` + `flyway-database-postgresql`):
     - Versioned SQL migrations instead of Hibernate `ddl-auto=update`. Financial tables need PostgreSQL triggers (append-only ledger, deferred balance check) that Hibernate can't manage. With `ddl-auto=validate`, the app refuses to start if entities drift from SQL.
  2. **Resilience4j `2.4.0`** (`resilience4j-spring-boot4` + AspectJ):
     - Gives circuit breakers, retries, and bulkheads around calls to `ledger-service`, `bank-simulator`, and slow webhook receivers so one failing dependency doesn't freeze all threads.
  3. **Micrometer + Prometheus** (with Spring Boot Actuator):
     - Actuator exposes `/actuator/health` and metrics; the Prometheus registry exposes `/actuator/prometheus` so I can later graph saga outcomes, latency, outbox lag, and invariant checks.
  4. **jqwik `1.9.3`** (property-based testing):
     - Instead of only checking 2–3 hand-picked examples, jqwik generates hundreds/thousands of random operation sequences to test rules that must *always* hold (like "total debits always equal total credits") and shrinks any failure down to the smallest reproducing case.
  5. **Awaitility & WireMock `3.13.2`** (test scope):
     - **Awaitility** replaces flaky `Thread.sleep()` when testing async background workers (outbox, webhooks, recovery).
     - **WireMock** starts a real local HTTP server in tests to fake flaky merchant webhook endpoints (500s, timeouts) and verify HMAC headers — Mockito only mocks Java methods in memory.
  6. **Toxiproxy `2.13.0`** (in Docker Compose):
     - A TCP proxy sitting between services and dependencies (DB, Redis, ledger, bank) so I can inject real network latency, timeouts, and dropped connections during chaos testing.
- **Quick bonus note — why no Lombok?**
  - Java 25 `record`s already cover immutable DTOs and value objects (`Money`, `ApiErrorResponse`). Hand-written JPA entities avoid classic Lombok `@Data` + Hibernate bugs (lazy-loading triggers, broken `equals`/`hashCode` on persist) and stay clean on Java 25.

### Quick Reminder
- Only mention a library if you can state its **one-line "why"** cleanly.
- If asked why `flyway-database-postgresql` is also listed: newer Flyway splits database dialects out of `flyway-core` into separate plugins — it's NOT a second database.

---

## 4. DEFEND IT: Scope Honesty

**Questions covered:**
- What is simulated in Ledgerline and what is real?

### Core Idea (remember this one line)
> The **money and bank** are simulated; the **distributed-systems and correctness engineering** is 100% real.

### How to Explain It (~1 min)
- **What is simulated (out of scope on purpose):**
  - Real bank accounts, card networks, UPI/PSP integrations, real money, KYC/AML, PCI-DSS compliance, multi-currency FX conversion, and chargebacks.
  - Real banking rails require legal licenses and security certifications that are out of scope for a student project.
  - Instead, `bank-simulator` deliberately misbehaves (slow responses, failures, dropped replies, duplicate callbacks, messy settlement CSVs) so it doesn't make tests artificially easy.
- **What is completely real:**
  - Concurrent **insert-first idempotency keys** (preventing double charges under retries).
  - A **double-entry, append-only ledger** enforced by PostgreSQL triggers, row locking, and deadlock prevention.
  - An **orchestrated transfer saga** with compensation, unknown-outcome resolution, and crash recovery.
  - **Transactional outbox** using `FOR UPDATE SKIP LOCKED` and **HMAC-signed webhooks** with retries/backoff/jitter.
  - **Streaming sort-merge reconciliation**, **jqwik property-based invariant tests**, and **Toxiproxy chaos injection**.

### Follow-up (short & crisp)
- **What would be needed to run this with real money?**
  - A licensed acquiring bank/PSP integration, PCI-DSS compliance (never touching raw card numbers — tokenization), KYC/AML checks, chargeback/dispute workflows, multi-region disaster recovery, stricter secrets/key management, and full distributed tracing.

### Quick Reminder
- Don't overclaim (*"it's a Stripe clone"*) and don't undersell (*"it's just a fake toy app"*). State the exact line calmly and confidently.
