# RabbitMQ Event Driven Flow

## Notification use case

`notification-service` includes a RabbitMQ publisher and listener flow for notification-style events.

Relevant files:
- [RabbitMqConfig.java](file:///d:/Study/springboot-microservice-master/notification-service/src/main/java/com/example/banking/notification/rabbit/RabbitMqConfig.java)
- [AlertPublisher.java](file:///d:/Study/springboot-microservice-master/notification-service/src/main/java/com/example/banking/notification/rabbit/AlertPublisher.java)
- [AlertListener.java](file:///d:/Study/springboot-microservice-master/notification-service/src/main/java/com/example/banking/notification/rabbit/AlertListener.java)

## Local access

RabbitMQ ports from Docker Compose:
- AMQP: `5672`
- Management UI: `15672`

## Discussion points

This part of the repo is useful for explaining:
- exchange, queue, and binding roles
- publisher vs consumer responsibilities
- why RabbitMQ is often chosen for task-like delivery while Kafka is used for event streaming
