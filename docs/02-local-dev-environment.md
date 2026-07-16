# Local Dev Environment

## Docker prerequisites

- Install Docker Desktop and ensure at least 4 GB RAM for the **Core** stack, 6 GB+ for the **full** stack.
- Verify Docker:

```bash
docker version
docker compose version
```

## Core infrastructure (daily practice)

The slim stack is defined in [docker-compose.core.yml](../docker/docker-compose.core.yml).

Services included:
- `mysql-db`
- `zookeeper`
- `kafka-broker`
- `rabbitmq-broker`

```bash
docker compose -f docker/docker-compose.core.yml up -d
docker compose -f docker/docker-compose.core.yml ps
docker compose -f docker/docker-compose.core.yml down
```

Pair with the `docker,standalone` Spring profiles so services use MySQL and skip Eureka/Config. See [00-study-guide.md](00-study-guide.md).

## Full infrastructure (Advanced path)

The complete stack adds observability and logging in [docker-compose.yml](../docker/docker-compose.yml).

Additional services:
- `otel-collector`, `tempo`
- `prometheus`, `grafana`
- `elasticsearch`, `logstash`, `kibana`

```bash
docker compose -f docker/docker-compose.yml up -d
docker compose -f docker/docker-compose.yml ps
docker compose -f docker/docker-compose.yml down
```

To ship application logs into ELK, run services with the `elk` Spring profile in addition to any existing runtime profile.

## Gateway secret alignment

For gateway-authenticated local flows, keep `GATEWAY_INTERNAL_SECRET` aligned between `api-gateway`, `account-service`, `transaction-service`, and `notification-service`. The default local value is `change-me-internal-gateway-secret`.

## Local Kubernetes note

Kubernetes manifests and Helm charts are available for the Advanced tier. See [17-kubernetes-and-helm.md](17-kubernetes-and-helm.md).
