# springboot-microservice-master (Banking Microservices Workspace)

Spring Boot microservices workspace for Java backend interview prep. Start with the **[Study Guide](docs/00-study-guide.md)** for tiered learning paths.

## Quick start — Core Path (recommended)

Minimal infra + 3 domain services, no Eureka or Config server.

### 1. Core Docker stack

```bash
docker compose -f docker/docker-compose.core.yml up -d
```

Starts MySQL, ZooKeeper, Kafka, and RabbitMQ only.

### 2. Run services (profiles: `docker,standalone`)

In separate terminals:

```bash
mvn -pl account-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone
mvn -pl transaction-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone
mvn -pl notification-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone
```

| Service | Port | Swagger |
|---------|------|---------|
| account-service | 8081 | http://localhost:8081/swagger-ui.html |
| transaction-service | 8082 | http://localhost:8082/swagger-ui.html |
| notification-service | 8083 | http://localhost:8083/swagger-ui.html |

### 3. Smoke test

```bash
curl -X POST http://localhost:8082/api/v1/transfers -H "Content-Type: application/json" -d "{\"fromAccountId\":1,\"toAccountId\":1,\"amount\":1.00}"
curl http://localhost:8083/api/v1/notifications/events
```

---

## Platform Path

Add service discovery, config, identity, and gateway when ready:

```bash
mvn -pl discovery-service spring-boot:run          # :8761
mvn -pl config-service spring-boot:run             # :8888
mvn -pl identity-service spring-boot:run           # :8084 (set JWT_SECRET)
mvn -pl api-gateway spring-boot:run                # :8080
```

Domain services can run without `standalone` to register with Eureka.

---

## Advanced Path

Full observability stack (ELK, Prometheus, Grafana, Tempo):

```bash
docker compose -f docker/docker-compose.yml up -d
```

See [docs/02-local-dev-environment.md](docs/02-local-dev-environment.md) and [docs/17-kubernetes-and-helm.md](docs/17-kubernetes-and-helm.md).

---

## Docs

- [docs/00-study-guide.md](docs/00-study-guide.md) — master index and learning tiers
- [docs](docs/) — topic guides with walkthroughs and interview prompts
- [banking-microservices-blueprint.md](banking-microservices-blueprint.md) — full syllabus

## Modules

- `account-service` — accounts, customers, branches, JPA, caching
- `transaction-service` — transfers, outbox, native Kafka producer
- `notification-service` — Kafka consumer, RabbitMQ alerts
- `identity-service` — JWT login
- `api-gateway` — routing, auth, rate limiting
- `config-service` / `discovery-service` — Platform tier
- `common-lib` — shared utilities

## Angular Study App

Tutorial-style frontend at `frontend/banking-study-app/` — standalone components, lazy routes, and modules for HTTP, RxJS, reactive forms, route guards, and a minimal banking demo wired to the Core Path backend.

### Run the app

```bash
cd frontend/banking-study-app
npm install
npm start                 # Core Path env (ports 8081–8084)
npm run start:platform    # Gateway env (port 8080)
```

Open `http://localhost:4200`. Knowledge path docs: [frontend/banking-study-app/docs/README.md](frontend/banking-study-app/docs/README.md).

Build verification:

```bash
cd frontend/banking-study-app
npm run build
```

| Module | Backend | Port (Core) |
|--------|---------|-------------|
| HTTP Basics / Banking Demo (accounts) | account-service | 8081 |
| Reactive Forms / Banking Demo (transfer) | transaction-service | 8082 |
| Route Guards (login) | identity-service | 8084 |
| Platform mode (all APIs) | api-gateway | 8080 |

---

## Build & test

```bash
mvn -q test
```
