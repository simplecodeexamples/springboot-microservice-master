# Config, Profiles, and 15 Factors

## Spring Cloud Config

Services import configuration from `config-service` using optional config server import.

Example:
- [api-gateway application.yml](file:///d:/Study/springboot-microservice-master/api-gateway/src/main/resources/application.yml)

## Profiles

Current examples:
- `docker` profile group for MySQL-backed execution in `account-service` and `transaction-service`
- environment variables for ports, DB URLs, Kafka bootstrap servers, and JWT secrets

## 15-factor alignment

This repository already demonstrates several 15-factor ideas:
- config through environment variables
- backing services treated as attached resources
- logs streamed to the aggregator rather than managed as local artifacts
- port binding per service
- parity between local containers and production-like concerns such as metrics, traces, and centralized logging
