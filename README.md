# springboot-microservice-master (Banking Microservices Workspace)

This repository is a Spring Boot microservices workspace used for Java backend interview prep. The study blueprint is in [banking-microservices-blueprint.md](file:///d:/Study/springboot-microservice-master/banking-microservices-blueprint.md).

## Docs

- [docs](file:///d:/Study/springboot-microservice-master/docs)

## Modules

- `discovery-service` (Eureka server) — `http://localhost:8761`
- `config-service` (Spring Cloud Config server, native backend) — `http://localhost:8888`
- `api-gateway` (Spring Cloud Gateway) — `http://localhost:8080`
- `account-service` — `http://localhost:8081`
- `transaction-service` — `http://localhost:8082`
- `notification-service` — `http://localhost:8083`
- `identity-service` — `http://localhost:8084`
- `common-lib` — shared DTOs/constants used by services

## Local infra (optional)

Start MySQL/Kafka/RabbitMQ:

```bash
docker compose -f docker/docker-compose.yml up -d
```

## Build

```bash
mvn -q -DskipTests=false test
```

## Run (localhost)

Run in this order (separate terminals):

```bash
mvn -pl discovery-service spring-boot:run
mvn -pl config-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

Then the domain services:

```bash
mvn -pl account-service spring-boot:run
mvn -pl transaction-service spring-boot:run
mvn -pl notification-service spring-boot:run
```

For `identity-service`, set a JWT secret (minimum 32 characters) and run:

```bash
setx JWT_SECRET "replace-with-a-32+char-dev-secret"
mvn -pl identity-service spring-boot:run
```

## Quick API checks

- Create account:
  - `POST http://localhost:8081/api/v1/accounts`
  - Body: `{"customerId":1,"initialBalance":100.00}`
- Create transfer:
  - `POST http://localhost:8082/api/v1/transfers`
  - Body: `{"fromAccountId":1,"toAccountId":1,"amount":1.00}`
- Login:
  - `POST http://localhost:8084/api/v1/auth/login`
  - Body: `{"username":"user","password":"password"}`
