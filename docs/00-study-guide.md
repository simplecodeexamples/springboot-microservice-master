# Study Guide — Banking Microservices

This is the **entry point** for the repository. Pick a learning tier, start the matching infrastructure, and follow the linked docs and source files.

## Learning tiers

| Tier | What you run | What you learn |
|------|--------------|----------------|
| **Core** | Docker: MySQL + Kafka (+ RabbitMQ). 3 domain services on fixed ports | REST, JPA, transactions, locking, outbox, native Kafka |
| **Platform** | + identity, gateway, Eureka, Config | JWT, gateway filters, service discovery |
| **Advanced** | + full observability stack, K8s/Helm | ops, deployment, tracing |

---

## Core Path — 15-minute startup

### 1. Start core infrastructure

```bash
docker compose -f docker/docker-compose.core.yml up -d
```

This starts **only** MySQL, ZooKeeper, Kafka, and RabbitMQ — no ELK, Prometheus, or Tempo.

### 2. Start domain services (standalone profile)

Use `docker,standalone` so services connect to MySQL and skip Eureka/Config:

```bash
mvn -pl account-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone
mvn -pl transaction-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone
mvn -pl notification-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone
```

Ports: account `8081`, transaction `8082`, notification `8083`.

### 3. Smoke test

```bash
# Create branch + customer + account (see docs/05-data-jpa-and-queries.md)
curl -X POST http://localhost:8081/api/v1/branches -H "Content-Type: application/json" -d "{\"code\":\"HQ\",\"name\":\"Headquarters\"}"
curl -X POST http://localhost:8081/api/v1/customers -H "Content-Type: application/json" -d "{\"fullName\":\"Alex Smith\",\"email\":\"alex@example.com\"}"
curl -X POST http://localhost:8081/api/v1/accounts -H "Content-Type: application/json" -d "{\"customerId\":1,\"branchId\":1,\"initialBalance\":1000.00}"

# Transfer (outbox → Kafka → notification)
curl -X POST http://localhost:8082/api/v1/transfers -H "Content-Type: application/json" -d "{\"fromAccountId\":1,\"toAccountId\":1,\"amount\":10.00}"

# Check consumed events
curl http://localhost:8083/api/v1/notifications/events
```

Swagger UI: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)

---

## Platform Path

Add identity and gateway after Core Path is comfortable:

```bash
mvn -pl discovery-service spring-boot:run
mvn -pl config-service spring-boot:run
mvn -pl identity-service spring-boot:run -Dspring-boot.run.jvmArguments="-DJWT_SECRET=replace-with-a-32-char-dev-secret!!"
mvn -pl api-gateway spring-boot:run
```

Login via gateway: `POST http://localhost:8080/api/v1/auth/login`

See [09-spring-security-and-jwt.md](09-spring-security-and-jwt.md).

---

## Advanced Path

Full observability stack:

```bash
docker compose -f docker/docker-compose.yml up -d
```

Kubernetes and Helm: [17-kubernetes-and-helm.md](17-kubernetes-and-helm.md)

---

## Topic index

| # | Topic | Doc |
|---|-------|-----|
| 01 | Architecture | [01-architecture-overview.md](01-architecture-overview.md) |
| 02 | Local dev | [02-local-dev-environment.md](02-local-dev-environment.md) |
| 04 | REST API | [04-spring-boot-rest-api.md](04-spring-boot-rest-api.md) |
| 05 | JPA queries | [05-data-jpa-and-queries.md](05-data-jpa-and-queries.md) |
| 08 | Locking | [08-jpa-relationships-and-transactions.md](08-jpa-relationships-and-transactions.md) |
| 09 | JWT / Security | [09-spring-security-and-jwt.md](09-spring-security-and-jwt.md) |
| 10 | Logging / AOP | [10-logging-and-aop.md](10-logging-and-aop.md) |
| 11 | Caching / async | [11-caching-and-performance.md](11-caching-and-performance.md) |
| 12 | Profiles / 15-factor | [12-config-profiles-and-15-factors.md](12-config-profiles-and-15-factors.md) |
| 15 | Kafka / outbox | [15-kafka-event-driven.md](15-kafka-event-driven.md) |
| 16 | RabbitMQ | [16-rabbitmq-event-driven.md](16-rabbitmq-event-driven.md) |
| 19 | Swagger | [19-swagger-and-api-docs.md](19-swagger-and-api-docs.md) |
| 20 | Interview Q&A | [20-interview-question-bank.md](20-interview-question-bank.md) |

---

## Key source files (Core Path)

| Concept | File |
|---------|------|
| Account REST | [AccountController.java](../account-service/src/main/java/com/example/banking/account/controller/AccountController.java) |
| Transfer + outbox | [TransferService.java](../transaction-service/src/main/java/com/example/banking/transaction/service/TransferService.java) |
| Outbox publisher | [OutboxPublisher.java](../transaction-service/src/main/java/com/example/banking/transaction/outbox/OutboxPublisher.java) |
| Kafka consumer | [TransferEventsListener.java](../notification-service/src/main/java/com/example/banking/notification/kafka/TransferEventsListener.java) |
| Standalone profile | [application-standalone.yml](../account-service/src/main/resources/application-standalone.yml) |

---

## Interview prompts by tier

**Core:** What is the outbox pattern? Optimistic vs pessimistic locking? How does a JPQL join differ from a native query?

**Platform:** How does JWT flow through the gateway? Why trust internal auth headers only from the gateway?

**Advanced:** How would you deploy this to Kubernetes? What metrics would you alert on?

Full Q&A bank: [20-interview-question-bank.md](20-interview-question-bank.md)
