# AWS Deployment Notes

## Local vs cloud

This repository is still optimized for local execution, but the blueprint maps cleanly to AWS services.

## Common target mapping

- MySQL -> Amazon RDS
- containerized services -> EKS or ECS
- centralized logs -> Amazon OpenSearch or self-managed Elastic stack
- metrics and traces -> Amazon Managed Prometheus, Grafana, or an OpenTelemetry pipeline

## Migration considerations

Important changes when moving from local to AWS:
- replace localhost environment variables with managed service endpoints
- move secrets to AWS Secrets Manager or Parameter Store
- tune JVM memory and autoscaling for container limits
- externalize persistent data and avoid container-local state
