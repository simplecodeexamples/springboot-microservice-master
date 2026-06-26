# Logging and AOP

## Centralized logging

The shared logging setup now lives in [logback-spring.xml](file:///d:/Study/springboot-microservice-master/common-lib/src/main/resources/logback-spring.xml).

Current behavior:
- human-readable console logs remain enabled
- structured JSON logs are sent over TCP to Logstash on port `5000`
- trace and span IDs are preserved through MDC-aware logging patterns

## ELK stack

The local logging pipeline is:
- Spring Boot services -> Logback TCP appender
- Logstash -> Elasticsearch
- Kibana -> search and visualize logs

Remote log shipping is enabled when a service starts with the `elk` Spring profile active.

Key files:
- [docker-compose.yml](file:///d:/Study/springboot-microservice-master/docker/docker-compose.yml)
- [logstash.conf](file:///d:/Study/springboot-microservice-master/docker/logstash/pipeline/logstash.conf)

## AOP note

The blueprint mentions explicit AOP examples for performance and audit logging. Those are not yet added as separate aspects, so this document currently focuses on the logging side that is already implemented.
