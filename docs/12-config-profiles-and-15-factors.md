# Config, Profiles, and 15 Factors

## What is this?

Spring **profiles** switch behavior without code changes. The **`standalone`** profile disables Eureka and Config server for Core Path daily practice. **`@Profile` beans** demonstrate conditional wiring — one indicator for standalone, another when discovery is expected.

## Why it matters in interviews

- Explain `@Profile("standalone")` vs `@Profile("!standalone")`.
- Config via environment variables (12-factor).
- Optional config server import — services start without config-service on Core Path.
- Profile groups (`docker` → `mysql`).

## Where in this project

| Piece | File |
|-------|------|
| Standalone profile | [application-standalone.yml](../account-service/src/main/resources/application-standalone.yml) |
| Profile example beans | [StandaloneStartupModeIndicator.java](../account-service/src/main/java/com/example/banking/account/config/StandaloneStartupModeIndicator.java), [DiscoveryStartupModeIndicator.java](../account-service/src/main/java/com/example/banking/account/config/DiscoveryStartupModeIndicator.java) |
| Config server import | [application.yml](../api-gateway/src/main/resources/application.yml) |
| Core compose | [docker-compose.core.yml](../docker/docker-compose.core.yml) |

## Profile matrix

| Profile | Purpose |
|---------|---------|
| `standalone` | No Eureka/Config; fixed URLs; virtual threads (account) |
| `docker` | Group profile → activates `mysql` datasource |
| `mysql` | MySQL JDBC URLs for local Docker |
| `elk` | Remote log shipping to Logstash |

Run Core Path:

```bash
mvn -pl account-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone
```

## @Profile example

- `@Profile("standalone")` → [StandaloneStartupModeIndicator](../account-service/src/main/java/com/example/banking/account/config/StandaloneStartupModeIndicator.java) returns `"standalone"`.
- `@Profile("!standalone")` → [DiscoveryStartupModeIndicator](../account-service/src/main/java/com/example/banking/account/config/DiscoveryStartupModeIndicator.java) returns `"discovery"`.

Only one is active at a time — Spring creates the matching bean.

## 15-factor alignment

| Factor | How this repo demonstrates it |
|--------|--------------------------------|
| Config | Env vars: `JWT_SECRET`, `KAFKA_BOOTSTRAP_SERVERS`, DB URLs |
| Backing services | MySQL/Kafka/RabbitMQ as attachable Docker containers |
| Logs | stdout + optional ELK pipeline |
| Port binding | Each service on its own port |
| Dev/prod parity | Same jars; profiles + env differ |

## Try it yourself

```bash
# Standalone — no Eureka
mvn -pl transaction-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone

# Platform — with Eureka (start discovery first)
mvn -pl account-service spring-boot:run -Dspring-boot.run.profiles=docker
```

## Common mistakes

- Forgetting `docker` profile when MySQL is required — defaults to H2 in-memory.
- Mixing standalone gateway with Eureka-registered services — routes need fixed URIs in standalone.
- Hardcoding secrets in YAML — use env vars for `JWT_SECRET`.

## Related docs

- [00-study-guide.md](00-study-guide.md)
- [02-local-dev-environment.md](02-local-dev-environment.md)
