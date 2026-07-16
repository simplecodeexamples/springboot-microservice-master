# Interview Question Bank

Questions mapped to code you can open and walk through in interviews.

## Architecture

**Q: Name the services and their ports on Core Path.**  
A: account 8081, transaction 8082, notification 8083 — see [00-study-guide.md](00-study-guide.md).

**Q: Why separate databases per service?**  
A: Independent deployment and schema evolution — account DB vs transaction DB in Flyway migrations.

**Q: Draw a transfer flow end-to-end.**  
A: [15-kafka-event-driven.md](15-kafka-event-driven.md) sequence diagram.

## JPA & Data

**Q: Explain the high-value accounts query.**  
A: [AccountRepository.findHighValueAccounts](../account-service/src/main/java/com/example/banking/account/repository/AccountRepository.java) — [05-data-jpa-and-queries.md](05-data-jpa-and-queries.md).

**Q: Optimistic vs pessimistic locking?**  
A: [08-jpa-relationships-and-transactions.md](08-jpa-relationships-and-transactions.md), endpoints in [AccountController.java](../account-service/src/main/java/com/example/banking/account/controller/AccountController.java).

## Kafka & Events

**Q: What is the transactional outbox pattern?**  
A: Write outbox row in same TX as transfer; [OutboxPublisher.java](../transaction-service/src/main/java/com/example/banking/transaction/outbox/OutboxPublisher.java) publishes async.

**Q: Why native Kafka client instead of Spring Kafka?**  
A: [15-kafka-event-driven.md](15-kafka-event-driven.md) — explicit poll/commit/lifecycle.

**Q: How do you prevent duplicate producer messages?**  
A: `enable.idempotence=true` in [KafkaProducerConfig.java](../transaction-service/src/main/java/com/example/banking/transaction/config/KafkaProducerConfig.java).

## Security

**Q: How does JWT reach account-service?**  
A: Gateway [AuthGlobalFilter.java](../api-gateway/src/main/java/com/example/banking/gateway/filter/AuthGlobalFilter.java) → internal headers → [TrustedInternalRequestResolver.java](../common-lib/src/main/java/com/example/banking/common/TrustedInternalRequestResolver.java).

**Q: Why reject direct calls with fake user headers?**  
A: [09-spring-security-and-jwt.md](09-spring-security-and-jwt.md).

## Performance & Concurrency

**Q: Where is caching used?**  
A: [BranchService.java](../account-service/src/main/java/com/example/banking/account/service/BranchService.java) — [11-caching-and-performance.md](11-caching-and-performance.md).

**Q: Show CompletableFuture parallel fetch.**  
A: `GET /api/v1/accounts/{id}/summary` in [AccountService.java](../account-service/src/main/java/com/example/banking/account/service/AccountService.java).

**Q: Virtual threads in this project?**  
A: `spring.threads.virtual.enabled=true` in standalone profile + [AsyncConfig.java](../account-service/src/main/java/com/example/banking/account/config/AsyncConfig.java).

## Cross-cutting

**Q: How is AOP used?**  
A: [ServiceMethodTimingAspect.java](../account-service/src/main/java/com/example/banking/account/aop/ServiceMethodTimingAspect.java).

**Q: Explain correlation ID propagation.**  
A: [10-logging-and-aop.md](10-logging-and-aop.md).

## Config & Ops

**Q: What does the standalone profile disable?**  
A: Eureka + Config — [application-standalone.yml](../account-service/src/main/resources/application-standalone.yml).

**Q: Core vs full Docker compose?**  
A: [02-local-dev-environment.md](02-local-dev-environment.md).

## API Docs

**Q: How is JWT documented in OpenAPI?**  
A: [OpenApiConfig.java](../account-service/src/main/java/com/example/banking/account/config/OpenApiConfig.java) — [19-swagger-and-api-docs.md](19-swagger-and-api-docs.md).

## Resilience

**Q: How does transaction-service call account-service safely?**  
A: Resilience4j retry/circuit breaker in [application.yml](../transaction-service/src/main/resources/application.yml), client in [AccountServiceClient.java](../transaction-service/src/main/java/com/example/banking/transaction/client/AccountServiceClient.java).

## RabbitMQ

**Q: Demo alert flow?**  
A: [16-rabbitmq-event-driven.md](16-rabbitmq-event-driven.md), [AlertsController.java](../notification-service/src/main/java/com/example/banking/notification/controller/AlertsController.java).

---

Use [00-study-guide.md](00-study-guide.md) to pick a tier, then practice answering with the linked file open.
