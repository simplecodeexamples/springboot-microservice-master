# Kafka Event-Driven Architecture (Native Clients)

## What is this?

Kafka is a **message broker** — think of it as a durable inbox between services. When `transaction-service` completes a transfer, it writes an event to an **outbox table** in the same database transaction, then a background job publishes that event to Kafka. `notification-service` reads the event with a **native Kafka consumer** (not Spring Kafka) and stores it for inspection.

This pattern keeps your database and message broker **eventually consistent** without losing events if Kafka is temporarily down.

## Why it matters in interviews

- Explain the **transactional outbox** pattern and why you don't publish to Kafka inside the same `@Transactional` method as the business write.
- Compare **Spring Kafka** (`KafkaTemplate`, `@KafkaListener`) vs **native `kafka-clients`** — control, learning, fewer abstractions.
- Describe **idempotent producers** (`enable.idempotence=true`, `acks=all`).
- Walk through **manual offset commit** vs auto-commit on the consumer side.
- Discuss poison messages and at-least-once delivery semantics.

## Where in this project

| Piece | File |
|-------|------|
| Outbox write | [OutboxService.java](../transaction-service/src/main/java/com/example/banking/transaction/service/TransferService.java) |
| Outbox poll + publish | [OutboxPublisher.java](../transaction-service/src/main/java/com/example/banking/transaction/outbox/OutboxPublisher.java) |
| Native producer config | [KafkaProducerConfig.java](../transaction-service/src/main/java/com/example/banking/transaction/config/KafkaProducerConfig.java) |
| Producer shutdown | [KafkaProducerLifecycle.java](../transaction-service/src/main/java/com/example/banking/transaction/kafka/KafkaProducerLifecycle.java) |
| Native consumer config | [KafkaConsumerConfig.java](../notification-service/src/main/java/com/example/banking/notification/config/KafkaConsumerConfig.java) |
| Poll loop consumer | [TransferEventsListener.java](../notification-service/src/main/java/com/example/banking/notification/kafka/TransferEventsListener.java) |
| Inspect events | [TransferEventsController.java](../notification-service/src/main/java/com/example/banking/notification/controller/TransferEventsController.java) |

## End-to-end sequence

```mermaid
sequenceDiagram
    participant Client
    participant Txn as transaction-service
    participant DB as MySQL (tx DB)
    participant Outbox as OutboxPublisher
    participant Kafka
    participant Notif as notification-service

    Client->>Txn: POST /api/v1/transfers
    Txn->>DB: INSERT transfer + outbox row (same TX)
    Txn-->>Client: 200 TransferDto
    loop every 1s
        Outbox->>DB: SELECT unprocessed outbox rows
        Outbox->>Kafka: producer.send(key, payload)
        Outbox->>DB: mark processed_at
    end
    Notif->>Kafka: consumer.poll()
    Notif->>Notif: store in TransferEventStore
    Notif->>Kafka: commitSync()
    Client->>Notif: GET /api/v1/notifications/events
```

## Producer config explained

From [KafkaProducerConfig.java](../transaction-service/src/main/java/com/example/banking/transaction/config/KafkaProducerConfig.java):

| Property | Value | Why |
|----------|-------|-----|
| `acks` | `all` | Wait for all in-sync replicas before acknowledging |
| `enable.idempotence` | `true` | Broker deduplicates retries from the same producer |
| `retries` | `MAX_VALUE` | Keep retrying transient failures (safe with idempotence) |
| `max.in.flight.requests.per.connection` | `5` | Max unacked batches per connection |

The publisher calls `producer.send(...).get()` — synchronous send per outbox row so failures stop the batch and the row stays unprocessed.

## Consumer config explained

From [KafkaConsumerConfig.java](../notification-service/src/main/java/com/example/banking/notification/config/KafkaConsumerConfig.java):

| Property | Value | Why |
|----------|-------|-----|
| `group.id` | `notification-service` | Consumer group for load balancing |
| `auto.offset.reset` | `earliest` | Read from beginning on first join |
| `enable.auto.commit` | `false` | Manual `commitSync()` after successful processing |

[TransferEventsListener.java](../notification-service/src/main/java/com/example/banking/notification/kafka/TransferEventsListener.java) runs a poll loop on a **virtual thread**, processes records, then commits offsets. Poison messages are logged and stored with `processingError=true`.

## Why native client vs Spring Kafka?

**Spring Kafka** wraps producers/consumers with `KafkaTemplate` and `@KafkaListener` — great for productivity.

**Native `kafka-clients`** makes you configure serializers, polling, commits, and lifecycle explicitly. In interviews you can point to exact lines in this repo and explain trade-offs: more boilerplate, full control, no hidden listener container threads.

Runtime uses native clients; tests still use `spring-kafka-test` `@EmbeddedKafka` in **test scope only**.

## Walkthrough — one transfer

1. Start core Docker: `docker compose -f docker/docker-compose.core.yml up -d`
2. Run `transaction-service` and `notification-service` with `docker,standalone` profiles.
3. `POST /api/v1/transfers` with valid account ids.
4. `OutboxPublisher` picks up the outbox row within ~1 second.
5. `GET http://localhost:8083/api/v1/notifications/events` shows the consumed payload.

## Try it yourself

```bash
# After creating accounts (see docs/05-data-jpa-and-queries.md)
curl -X POST http://localhost:8082/api/v1/transfers \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId":1,"toAccountId":1,"amount":25.00}'

curl http://localhost:8083/api/v1/notifications/events
```

## Common mistakes

- **Publishing inside the transfer transaction** — if Kafka is down, the whole transfer rolls back. Outbox decouples the two.
- **Auto-commit before processing** — you can lose messages on crash. This repo uses `commitSync()` after storing events.
- **Forgetting producer close** — [KafkaProducerLifecycle.java](../transaction-service/src/main/java/com/example/banking/transaction/kafka/KafkaProducerLifecycle.java) closes the producer on shutdown.

## Related docs

- [00-study-guide.md](00-study-guide.md) — Core Path startup
- [16-rabbitmq-event-driven.md](16-rabbitmq-event-driven.md) — RabbitMQ alert demo
