# Kafka Producer Idempotence

`transaction-service` configures the Kafka producer to use idempotent delivery.

## Configuration

- [transaction-service application.yml](file:///d:/Study/springboot-microservice-master/transaction-service/src/main/resources/application.yml)

Key settings:

- `enable.idempotence: true`
- `acks: all`
- `retries: 2147483647`
- `max.in.flight.requests.per.connection: 5`

This reduces the chance of duplicate records when the producer retries after transient failures.

