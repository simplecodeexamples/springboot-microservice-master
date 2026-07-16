# Architecture Overview

## What is this?

This repository is a **Maven multi-module banking microservices workspace** for Java backend interview prep. It demonstrates REST APIs, JPA, distributed transactions, event-driven messaging, JWT security, and optional platform services (Eureka, Config, Gateway).

You can study in **three tiers** — start with the Core Path (3 services + MySQL + Kafka) before adding platform and observability stacks. See [00-study-guide.md](00-study-guide.md).

## Why it matters in interviews

- Draw the service diagram from memory and explain each boundary.
- Trace a transfer request from REST → DB → outbox → Kafka → consumer.
- Explain why account and transaction services have **separate databases**.
- Compare Core vs Platform startup (fixed URLs vs service discovery).
- Name cross-cutting concerns: correlation ID, JWT, rate limiting, caching.

## Where in this project

| Service | Port | Responsibility |
|---------|------|------------------|
| account-service | 8081 | Accounts, customers, branches, JPA, locking, caching |
| transaction-service | 8082 | Transfers, outbox, native Kafka producer |
| notification-service | 8083 | Kafka consumer, RabbitMQ alerts |
| identity-service | 8084 | JWT login |
| api-gateway | 8080 | Routing, auth filters, rate limit |
| discovery-service | 8761 | Eureka registry (Platform tier) |
| config-service | 8888 | Centralized config (Platform tier) |

## Tier diagram

```mermaid
flowchart TB
  subgraph core [Core Path]
    MySQL[(MySQL)]
    Kafka[(Kafka)]
    Acct[account-service]
    Txn[transaction-service]
    Notif[notification-service]
    Acct --> MySQL
    Txn --> MySQL
    Txn --> Kafka
    Kafka --> Notif
  end

  subgraph platform [Platform Path]
    GW[api-gateway]
    Id[identity-service]
    Eur[eureka]
    GW --> Acct
    GW --> Txn
    GW --> Notif
    GW --> Id
  end
```

## Request flow (Core Path transfer)

1. Client `POST /api/v1/transfers` → `transaction-service`
2. Service validates accounts via HTTP → `account-service`
3. Transfer row + outbox row saved in one DB transaction
4. `OutboxPublisher` sends event to Kafka
5. `notification-service` poll loop consumes event
6. Client `GET /api/v1/notifications/events` inspects result

## Repository layout

- [common-lib](../common-lib/) — shared headers, error DTOs, logging config
- [docker](../docker/) — `docker-compose.core.yml` (minimal) and `docker-compose.yml` (full)
- [docs](.) — topic guides with walkthroughs
- [k8s](../k8s/) / [helm](../helm/) — Advanced deployment

## Try it yourself

Follow the 15-minute Core Path in [00-study-guide.md](00-study-guide.md).

## Common mistakes

- Starting all 7 JVM processes before learning REST/JPA — use Core Path first.
- Calling services through the gateway before understanding direct ports.
- Assuming shared database — each service owns its schema (account DB vs transaction DB).

## Related docs

- [02-local-dev-environment.md](02-local-dev-environment.md)
- [15-kafka-event-driven.md](15-kafka-event-driven.md)
- [09-spring-security-and-jwt.md](09-spring-security-and-jwt.md)
