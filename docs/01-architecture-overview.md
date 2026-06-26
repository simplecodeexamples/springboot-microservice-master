# Architecture Overview

This repository is a Maven multi-module banking microservices workspace.

## Services

- `account-service`: account CRUD, pageable queries, JPQL joins, locking, caching.
- `transaction-service`: transfer orchestration, outbox pattern, Kafka producer, resilience.
- `notification-service`: Kafka consumer plus RabbitMQ publisher/listener flow.
- `identity-service`: JWT authentication endpoints and stateless Spring Security.
- `api-gateway`: Spring Cloud Gateway routes and correlation ID propagation.
- `config-service`: centralized configuration source for Spring Cloud Config.
- `discovery-service`: Eureka registry for service discovery.

## Key patterns

- Correlation IDs propagate from gateway to downstream services.
- Transaction events use the outbox pattern before Kafka publication.
- Account updates demonstrate optimistic and pessimistic locking.
- Observability is split into metrics and traces with Prometheus, Grafana, Tempo, and OpenTelemetry, plus centralized logs with ELK.

## Repository layout

- `common-lib`: shared constants and shared logging config.
- `docker`: local infrastructure for MySQL, Kafka, RabbitMQ, tracing, metrics, and ELK.
- `docs`: interview-prep notes aligned to the project blueprint.
