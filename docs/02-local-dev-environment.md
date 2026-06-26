# Local Dev Environment

## Docker prerequisites

- Install Docker Desktop and ensure at least 6 GB RAM is available for the full stack.
- Verify Docker:

```bash
docker version
docker compose version
```

## Local infrastructure

The local stack is defined in [docker-compose.yml](file:///d:/Study/springboot-microservice-master/docker/docker-compose.yml).

Services included:
- `mysql-db`
- `zookeeper`
- `kafka-broker`
- `rabbitmq-broker`
- `otel-collector`
- `tempo`
- `prometheus`
- `grafana`
- `elasticsearch`
- `logstash`
- `kibana`

Useful commands:

```bash
docker compose -f docker/docker-compose.yml up -d
docker compose -f docker/docker-compose.yml ps
docker compose -f docker/docker-compose.yml down
```

To ship application logs into ELK, run services with the `elk` profile in addition to any existing runtime profile.

For gateway-authenticated local flows, keep `GATEWAY_INTERNAL_SECRET` aligned between `api-gateway`, `account-service`, `transaction-service`, and `notification-service`. The default local value is `change-me-internal-gateway-secret`, but environment-specific overrides are recommended outside local development.

## Local Kubernetes note

The blueprint includes `kind` or `minikube`, but this repository is still primarily optimized for localhost plus Docker Compose. Kubernetes manifests and Helm charts are the next infrastructure milestone.
