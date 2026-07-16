# Java Backend Interview Prep Microservices – Project Blueprint

> **Start here:** [docs/00-study-guide.md](docs/00-study-guide.md) — tiered learning paths (Core → Platform → Advanced). Phase 1 default entry is the **Core Path** (3 domain services + slim Docker compose).

This markdown file defines a **complete study project** you can generate with Cursor: a Spring Boot–based microservices system running on **local Kubernetes**, backed by **MySQL**, with **API Gateway**, **Kafka & RabbitMQ event‑driven flows**, **15‑Factor practices**, and production‑grade observability, security, and performance.

The domain example used here is a **simple banking system**:
- `account-service`: manages customers, accounts, balances, complex queries.
- `transaction-service`: handles transfers, ledger entries, outbox to Kafka.
- `notification-service`: sends email/SMS/async notifications (Kafka & RabbitMQ).
- `identity-service`: authentication, JWT, users/roles, CSRF protections.
- `api-gateway`: routing, cross‑cutting concerns, security filters.
- `config-service`: centralized Spring Cloud Config for configuration & profiles.
- `discovery-service`: service registration & discovery using Eureka.
- `kafka-broker`, `rabbitmq-broker`, `mysql-db`: infrastructure containers.

Each section below explains *what to implement*, *where to put files*, and *key code snippets and comments you should write*. Use this as a **single source of truth** for creating the actual project structure and code.

## Repo Execution Plan (This Repository)

This repository is now structured as a **single Maven multi-module workspace** (root `pom.xml`) that incrementally implements this blueprint. The intent is to keep the blueprint here as the “study syllabus” while the codebase evolves module-by-module.

### Phase 0 — Baseline workspace (done)

- Create root `pom.xml` (packaging `pom`) and wire modules:
  - `common-lib`
  - `discovery-service` (Eureka server)
  - `config-service` (Spring Cloud Config server, native backend)
  - `api-gateway` (Spring Cloud Gateway)
  - `account-service` (REST + JPA)
  - `transaction-service` (REST + JPA + simple HTTP client to account-service)
  - `notification-service` (REST skeleton)
  - `identity-service` (Spring Security + JWT login/me endpoints)
- Add a local infra `docker/docker-compose.yml` for MySQL, Kafka, RabbitMQ.

### Phase 1 — Core Path (default entry)

**Core Path** — daily practice with minimal infra:

1. `docker compose -f docker/docker-compose.core.yml up -d`
2. Run with `docker,standalone` profiles:
   - `account-service` on `:8081`
   - `transaction-service` on `:8082`
   - `notification-service` on `:8083`

See [docs/00-study-guide.md](docs/00-study-guide.md).

### Phase 1b — Platform Path (full localhost)

Start services in this order:

1) `discovery-service` on `:8761`
2) `config-service` on `:8888`
3) `api-gateway` on `:8080`
4) Domain services: `account-service`, `transaction-service`, `notification-service`, `identity-service`

Minimum validation flow:

- Create an account in `account-service`
- Create a transfer in `transaction-service` (validates both accounts exist via HTTP)
- Login in `identity-service` and call `/api/v1/auth/me` using the returned token

### Phase 2 — Data + messaging (later)

- Move domain services from in-memory/H2 defaults to MySQL (via environment variables) and add Flyway/Liquibase.
- Add Kafka topics and implement an Outbox table in `transaction-service`.
- Add Kafka consumer in `notification-service` and RabbitMQ flows for selected events.

### Phase 3 — Production-grade concerns (later)

- Centralized logging with correlation IDs propagated gateway → services.
- Resilience4j (timeouts, retries, circuit breakers) on service-to-service calls.
- OpenAPI for all services, plus actuator hardening and metrics/traces.

### Phase 4 — Kubernetes + Helm (later)

- Add `k8s/` manifests and `helm/` charts after localhost flows are stable.

> Suggested repo layout (top level)
>
> ```text
> banking-microservices/
>   README.md
>   docs/
>     01-architecture-overview.md
>     02-local-dev-environment.md
>     03-spring-core-and-maven.md
>     04-spring-boot-rest-api.md
>     05-data-jpa-and-queries.md
>     06-databases-with-docker.md
>     07-backend-features-and-validations.md
>     08-jpa-relationships-and-transactions.md
>     09-spring-security-and-jwt.md
>     10-logging-and-aop.md
>     11-caching-and-performance.md
>     12-config-profiles-and-15-factors.md
>     13-observability-and-actuator.md
>     14-rest-clients-and-integration.md
>     15-kafka-event-driven.md
>     16-rabbitmq-event-driven.md
>     17-kubernetes-and-helm.md
>     18-aws-deployment-notes.md
>   common-lib/
>   account-service/
>   transaction-service/
>   notification-service/
>   identity-service/
>   api-gateway/
>   config-service/
>   discovery-service/
>   k8s/
>   helm/
>   docker/
> ```

Below is **one master .md** you can adapt or split into multiple files.

---

## 1. Architecture & Microservices Overview

Create `docs/01-architecture-overview.md` to document the overall system.

### 1.1 High-level architecture

Explain the choice of **banking domain** and each microservice:
- `account-service`: CRUD on customers & accounts, balance queries, complex SQL/JPA queries, optimistic/pessimistic locking for balance updates.
- `transaction-service`: money transfer, ledger records, outbox pattern publisher to Kafka topic `transactions`.
- `notification-service`: consumes Kafka events, sends emails/SMS; additionally demonstrate RabbitMQ for event‑driven notifications.
- `identity-service`: login, registration, JWT issuance, user/role management.
- `api-gateway`: edge service; routing, rate limiting demo, logging, CORS, security filters.
- `config-service`, `discovery-service`: Spring Cloud Config & Eureka for configuration & discovery.

Document core patterns:
- **15‑Factor / 12‑Factor** adaptations (config, backing services, logs, disposability, etc.).
- **Saga** for money transfer: transaction-service orchestrates debit/credit operations across microservices using Kafka.
- **Outbox** pattern: transaction-service writes `outbox_events` table then reliable Kafka publish.

### 1.2 Technology stack summary

Document all stacks explicitly:
- Java 21 (or latest LTS) with **virtual threads** support.
- Spring Boot 3.x, Spring Web, Spring Data JPA, Spring Security, Spring Validation.
- Spring Kafka (not Spring Cloud Kafka) for Kafka integration.
- RabbitMQ with Spring AMQP for message queues.
- MySQL (via Docker) with HikariCP connection pooling.
- Kubernetes (kind or minikube) for local cluster.
- Helm for packaging microservices.
- Istio for service mesh & mTLS demo.
- OpenAPI/Swagger, Actuator, Micrometer, OpenTelemetry.

---

## 2. Local Dev Environment – Docker & Kubernetes

Create `docs/02-local-dev-environment.md` and explain step‑by‑step.

### 2.1 Install Docker

Document installation for local machine (Windows/WSL2, macOS, Linux):
- Link to Docker Desktop installation page.
- Explain verifying installation:

```bash
# Verify Docker installation
docker version

# Test with hello-world
docker run hello-world
```

Add comments describing what each command does and typical errors (e.g., permission issues on Linux).

### 2.2 Install local Kubernetes (kind or minikube)

Prefer **kind** (Kubernetes in Docker) for simplicity.

```bash
# Install kind on Linux/macOS using Go or binary
# Docs: https://kind.sigs.k8s.io

# Create a local cluster
kind create cluster --name banking-cluster

# Check nodes
kubectl get nodes
```

Explain `kubectl` installation and basic commands:

```bash
# Check cluster info
kubectl cluster-info

# List namespaces
kubectl get ns

# Apply manifests
kubectl apply -f k8s/account-service.yaml

# View pods
kubectl get pods -n banking

# Describe a pod
kubectl describe pod <pod-name> -n banking

# View logs
kubectl logs <pod-name> -n banking
```

Mention minikube alternative and port‑forwarding:

```bash
minikube start
kubectl get pods -A
kubectl port-forward svc/api-gateway 8080:8080 -n banking
```

### 2.3 Docker Compose for local development

Create `docker/docker-compose.yml` with services:
- `mysql-db`
- `kafka-broker`, `kafka-zookeeper` (or KRaft mode)
- `rabbitmq-broker`

Explain key commands:

```bash
# Start all infra services
docker-compose up -d

# View services
docker-compose ps

# Stop services
docker-compose down
```

Add comments on environment variables (`MYSQL_ROOT_PASSWORD`, `KAFKA_ADVERTISED_LISTENERS`, etc.).

---

## 3. Spring Core, Maven & Bean Management

Create `docs/03-spring-core-and-maven.md`.

### 3.1 Maven & dependency management

Show a minimal `pom.xml` for `account-service` and comment every important section:
- `parent` Spring Boot starter parent.
- `dependencies` for `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `mysql-connector-j`, `lombok`.
- `build` with `spring-boot-maven-plugin`.

Explain why Maven is needed: transitive dependencies, dependency management, build lifecycle.

### 3.2 IoC, DI, Beans & ApplicationContext

Create examples with:

```java
@Configuration
public class CoreConfig {

    // Factory-style bean creation with @Bean.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

Comment each annotation and how the bean is managed by the **ApplicationContext**.

Explain constructor vs setter vs field injection, and recommend **constructor injection**.
Show examples of:

```java
@Service
public class AccountService {

    private final AccountRepository accountRepository;

    // Constructor injection is preferred: easy to test, clear dependencies.
    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
}
```

### 3.3 Bean scopes & lifecycle hooks

Demonstrate:
- `@Scope("singleton")` vs `@Scope("prototype")`.
- `@PostConstruct` and `@PreDestroy` methods.

Explain common error: `NoUniqueBeanDefinitionException`, and how to use `@Primary` and `@Qualifier`.

---

## 4. Spring Boot REST API Development

Create `docs/04-spring-boot-rest-api.md`.

### 4.1 Basic REST Controller

In `account-service`, create:

```java
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Example: Get account by ID using @PathVariable.
    @GetMapping("/{id}")
    public ResponseEntity<AccountDto> getAccountById(@PathVariable Long id) {
        AccountDto dto = accountService.getAccountById(id);
        return ResponseEntity.ok(dto);
    }
}
```

Comment:
- Why `@RestController` combines `@Controller` + `@ResponseBody`.
- How `ResponseEntity` helps set status codes and headers.

### 4.2 Request handling, headers, params & versioning

Demonstrate:
- `@RequestBody` for POST/PUT.
- `@RequestHeader` for correlation IDs.
- `@RequestParam` for pagination (`page`, `size`).
- API versioning: `/api/v1` vs `/api/v2`, or header‑based versioning.

Explain HTTP fundamentals: status codes, idempotency, safe vs unsafe methods.

---

## 5. Spring Boot Essentials – DevTools, H2, Logging

Create `docs/04-spring-boot-rest-api.md` or separate `05-spring-boot-essentials.md`.

### 5.1 DevTools, package structure & profiles

Document recommended package layout:

```text
account-service/
  src/main/java/com/example/account/
    config/
    controller/
    dto/
    entity/
    exception/
    repository/
    service/
    security/
```

Explain DevTools usage for fast reloads and why **clear package separation** aids maintainability.

### 5.2 H2 for quick experiments

Show how to configure in `application-dev.yml`:

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:accountdb
    driver-class-name: org.h2.Driver
    username: sa
    password: ''
  h2:
    console:
      enabled: true
```

Explain H2 vs MySQL, and when to use each.

### 5.3 Logging basics

Introduce `logback-spring.xml` and basic logging levels:
- `TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`.

Explain correlation ID logging using MDC and filters.

---

## 6. Spring Data JPA, DTOs & Complex Queries

Create `docs/05-data-jpa-and-queries.md`.

### 6.1 Entities & repositories

In `account-service`, create `Account`, `Customer`, `Branch` entities.

Explain:
- Use of `@Entity`, `@Table`, `@Id`, `@GeneratedValue`.
- Lombok annotations: `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`.

Create repositories:

```java
public interface AccountRepository extends JpaRepository<Account, Long> {

    // Derived query: find by status.
    List<Account> findByStatus(AccountStatus status);

    // Complex query: balances above threshold in a specific branch.
    @Query("SELECT a FROM Account a JOIN a.branch b WHERE b.code = :branchCode AND a.balance > :minBalance")
    List<Account> findHighValueAccounts(@Param("branchCode") String branchCode,
                                       @Param("minBalance") BigDecimal minBalance);
}
```

Comment the query to explain JOINs and conditions.

### 6.2 DTO pattern & mapping

Explain why DTOs matter (API boundary, stability), and show manual mapping or MapStruct.

### 6.3 CORS handling

Show global CORS config in `api-gateway` and per‑controller CORS setup.

---

## 7. Databases with Docker & MySQL

Create `docs/06-databases-with-docker.md`.

### 7.1 MySQL via Docker

Provide `docker-compose` snippet:

```yaml
services:
  mysql-db:
    image: mysql:8.0
    container_name: mysql-db
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: banking
      MYSQL_USER: banking_user
      MYSQL_PASSWORD: banking_pass
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
volumes:
  mysql-data:
```

Explain each env variable and the persistent volume.

### 7.2 HikariCP configuration

In `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/banking
    username: banking_user
    password: banking_pass
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      idle-timeout: 600000
      connection-timeout: 30000
      max-lifetime: 1800000
```

Comment how these affect connection pooling and performance.

### 7.3 Schema generation & Hibernate

Explain `spring.jpa.hibernate.ddl-auto` options (`validate`, `update`, `create`, `none`) and recommended settings for dev vs prod.

---

## 8. Backend Features – Contact API, Validations, Exceptions

Create `docs/07-backend-features-and-validations.md`.

### 8.1 Contact API

In `account-service`, design a `ContactRequest` entity with validation annotations:

```java
public class ContactRequestDto {

    @NotBlank(message = "Customer name is mandatory")
    private String customerName;

    @Email(message = "Please provide a valid email")
    private String email;

    @NotBlank
    @Size(min = 10, max = 10)
    private String phone;

    @NotBlank
    private String message;
}
```

Explain `@Valid` in controller methods.

### 8.2 Global exception handling

Create `@ControllerAdvice` class and explain:
- Handling `MethodArgumentNotValidException`.
- Handling `EntityNotFoundException`, `BusinessException`.
- Returning consistent error responses.

### 8.3 JPA auditing

Show `@EnableJpaAuditing` and `@CreatedDate`, `@LastModifiedDate`.

---

## 9. JPA Relationships, Transactions & Locking

Create `docs/08-jpa-relationships-and-transactions.md`.

### 9.1 Relationship modelling

Use banking domain for:
- `Customer` 1..* `Account` (OneToMany & ManyToOne).
- `Account` 1..* `Transaction`.
- `Branch` 1..* `Account`.

Explain `mappedBy`, owning side, cascade types (`ALL`, `PERSIST`, `MERGE`, `REMOVE`, `DETACH`, `REFRESH`).

### 9.2 Fetch strategies and N+1 problem

Demonstrate:
- `LAZY` vs `EAGER`.
- Named Entity Graphs or join fetch.
- Batch fetching strategies to avoid N+1.

### 9.3 Transactions with @Transactional

Show methods for transfer:

```java
@Service
public class TransferService {

    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        // Load accounts with proper locking.
    }
}
```

Explain propagation, isolation levels, rollback rules.

### 9.4 Optimistic locking

Use `@Version` field in `Account` and explain:
- How concurrent updates cause `OptimisticLockException`.
- How to handle retry logic.

### 9.5 Pessimistic locking & reentrant lock

Use JPA pessimistic locks:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Account> findByIdForUpdate(Long id);
```

Explain when to use pessimistic lock.

Also show use of `ReentrantLock` in a service for in‑memory synchronization and comment about pros/cons vs DB-level locks.

---

## 10. Spring Security & Authentication Flows

Create `docs/09-spring-security-and-jwt.md`.

### 10.1 Spring Security defaults

In `identity-service`, show:
- Starter auto-config default login form.
- How to disable form login and use stateless JWT-based security.

### 10.2 Custom SecurityConfig

Explain `SecurityFilterChain` and `HttpSecurity` DSL:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );
        return http.build();
    }
}
```

Explain CORS setup and internal security flow.

### 10.3 JWT generation & validation

Show:
- JWT utility class for generating tokens.
- Filter that reads `Authorization: Bearer <token>` header.

Discuss hashing vs encryption vs encoding; use `BCryptPasswordEncoder`.

### 10.4 Database authentication & CSRF

Create `User`, `Role` entities and show `UserDetailsService` implementation.
Explain CSRF basics and when to keep it enabled (e.g., browser forms) vs disabled for pure APIs.

---

## 11. Logging, Logback & AOP

Create `docs/10-logging-and-aop.md`.

### 11.1 Logback configuration

Explain `logback-spring.xml`:
- Console appender.
- File appender.
- Rolling policy.

Discuss structured logging with JSON for production.

### 11.2 AOP for cross-cutting concerns

Create aspects:
- Performance logging `@Around` on service methods.
- Centralized exception handler aspect using `@AfterThrowing`.
- Audit logging for sensitive operations (e.g., login, transfer).

Explain pointcuts and join points clearly with comments.

---

## 12. Advanced Queries, Sorting, Pagination & Transactions

Create `docs/11-caching-and-performance.md` or separate file.

### 12.1 JPQL & Native queries

Show:
- Named queries for complex reporting, e.g., monthly transaction summaries.
- Native queries with pagination.

### 12.2 Sorting & pagination

Demonstrate Spring Data `Pageable` and `Sort` in controller and repository.

### 12.3 Transaction pitfalls

Explain typical pitfalls:
- Lazy initialization outside transaction.
- Using `@Transactional` on private methods.
- Transaction boundaries across microservices.

---

## 13. Spring Cache & Performance Optimization

Create `docs/11-caching-and-performance.md`.

### 13.1 Cache annotations

Use `@Cacheable`, `@CachePut`, `@CacheEvict` on reference data lookups (e.g., branches, configuration table).

### 13.2 Caffeine integration

Configure Caffeine cache with TTL-based caching.

Explain impact on performance and trade‑offs.

### 13.3 CompletableFuture & virtual threads

Show use of `CompletableFuture` with `thenCombine` for concurrent calls:

```java
CompletableFuture<AccountDetails> accountFuture = accountService.getDetailsAsync(accountId);
CompletableFuture<List<TransactionDto>> txFuture = transactionService.getRecentTransactionsAsync(accountId);

CompletableFuture<CombinedView> combined = accountFuture.thenCombine(txFuture,
    (account, txs) -> new CombinedView(account, txs));
```

Explain virtual threads (Project Loom) with Spring Boot:
- Configure `TaskExecutor` to use virtual threads.
- Benefits for IO‑bound microservices.

---

## 14. Configuration, Profiles & 15-Factor Methodology

Create `docs/12-config-profiles-and-15-factors.md`.

### 14.1 Spring Cloud Config

Explain `config-service`:
- Externalized configuration in Git repo.
- `bootstrap.yml` vs `application.yml`.

### 14.2 Profiles & conditional beans

Use profiles: `dev`, `qa`, `prod`.
Show `@Profile` and `@ConditionalOnProperty` for environment-specific beans (e.g., mock notification sender in dev).

### 14.3 15-Factor mapping

Map each factor to implementation:
- Codebase, dependencies, config, backing services, build/release/run, processes, port binding, concurrency, disposability, dev/prod parity, logs, admin processes, telemetry, security, resiliency.

---

## 15. Observability, Actuator & OpenTelemetry

Create `docs/13-observability-and-actuator.md`.

### 15.1 Spring Boot Actuator

Enable endpoints: `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus`.
Explain how to secure actuator endpoints.

### 15.2 Micrometer & OpenTelemetry

Integrate Micrometer for metrics and OpenTelemetry for tracing.
Show exporter configuration (e.g., OTLP exporter).

### 15.3 Logging & tracing correlation

Explain trace IDs, span IDs, log correlation.

---

## 16. Consuming REST APIs

Create `docs/14-rest-clients-and-integration.md`.

### 16.1 RestClient / WebClient

Demonstrate `transaction-service` calling `account-service` via HTTP:
- Use Spring `RestClient` or `WebClient`.
- Handle timeouts, retries, circuit breaker (Resilience4j).

Explain service grouping strategies and interface segregation.

---

## 17. Event-Driven Microservices with Kafka

Create `docs/15-kafka-event-driven.md`.

### 17.1 Kafka basics & CLI

Explain topics, partitions, offsets, consumer groups.
Document CLI commands:

```bash
# List topics
kafka-topics.sh --bootstrap-server localhost:9092 --list

# Create topic
kafka-topics.sh --bootstrap-server localhost:9092 --create \
  --topic transactions --partitions 3 --replication-factor 1

# Console producer
kafka-console-producer.sh --bootstrap-server localhost:9092 --topic transactions

# Console consumer
kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic transactions --from-beginning
```

### 17.2 Spring Kafka (not Spring Cloud Kafka)

In `transaction-service`:
- Configure `KafkaTemplate` for producers.
- Configure `@KafkaListener` for consumers (if needed).

Explain idempotent producers & transactions:
- `enable.idempotence=true`.
- Transactional producer config and saga pattern.

### 17.3 Outbox pattern

Document outbox table:
- `outbox_events(id, aggregate_type, aggregate_id, payload, event_type, created_at, processed)`.

Explain how transaction-service:
- Writes ledger entry + outbox row in one DB transaction.
- Separate process/worker publishes from outbox to Kafka reliably.

### 17.4 Saga pattern

Explain Sagas for money transfer:
- Debit event → credit event → completion/failure events.
- Compensation logic for failures.

### 17.5 Error handling & integration tests

Explain DLQ, retries, back‑off.
Add notes on integration testing for Kafka producer & consumer using embedded Kafka.

---

## 18. Event-Driven Microservices with RabbitMQ

Create `docs/16-rabbitmq-event-driven.md`.

### 18.1 RabbitMQ basics & management UI

Explain exchanges, queues, bindings, routing keys.
Show how to access RabbitMQ management UI.

### 18.2 Spring AMQP configuration

Demonstrate:
- `@RabbitListener` for consumers.
- `RabbitTemplate` for publishers.

Use RabbitMQ for notification-service for certain events (e.g., low balance alerts).

---

## 19. Kubernetes, Helm, Service Discovery & Gateway

Create `docs/17-kubernetes-and-helm.md`.

### 19.1 Basic K8s manifests

Provide structure:
- `k8s/namespace.yaml` for `banking` namespace.
- Deployment & Service for each microservice.

Explain important commands:

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/account-service.yaml
kubectl get deployments -n banking
kubectl get svc -n banking
```

### 19.2 ConfigMaps & Secrets

Explain externalizing configuration using K8s ConfigMaps and Secrets.

### 19.3 Helm deep dive

Create `helm/account-service/Chart.yaml` and `values.yaml`.
Explain Helm templates and release lifecycle.

### 19.4 Server-side service discovery & load balancing

Explain how Kubernetes Services (`ClusterIP`, `NodePort`, `LoadBalancer`) provide discovery & load balancing.

### 19.5 Kubernetes Ingress, Istio & mTLS

Explain:
- Ingress resources for exposing api-gateway.
- Istio service mesh installation.
- Enabling mTLS between services.

Provide example `VirtualService`, `DestinationRule` descriptions.

### 19.6 Resilience & scaling

Explain HPA (Horizontal Pod Autoscaler) and readiness/liveness probes.

---

## 20. AWS Deployment Notes

Create `docs/18-aws-deployment-notes.md`.

Explain:
- AWS RDS for MySQL.
- Elastic Beanstalk or EKS for deployment.
- Config differences for cloud vs local.

---

## 21. API Gateway, Routing & Cross-Cutting Concerns

In `api-gateway` module, document:
- Route mapping to individual microservices.
- Cross-cutting concerns: auth filter, logging filter, rate limiter demo.
- CORS, global exception mapping.

Explain how gateway centralizes security and routing decisions.

---

## 22. Microservices Security, Resilience & Observability

Summarize:
- Resilience4j for circuit breakers, retries, bulkheads.
- Centralized logging, metrics, traces.
- Security best practices (JWT, RBAC, CSRF, secure headers).

---

## 23. How to Use This Project for Interview Prep

- For each `.md` file, generate code snippets and run them locally.
- Practice explaining: why a pattern is used, trade‑offs, alternatives.
- Implement and debug scenarios: concurrent transfers, locking conflicts, Kafka failures, K8s scaling.

This blueprint is intentionally **dense and heavily commented** so you can turn it into a full working project with Cursor and use it as your **single source of truth** for Java backend & microservices interviews.
