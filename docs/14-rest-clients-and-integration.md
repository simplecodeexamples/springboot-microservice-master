# REST Clients and Integration

## Service-to-service HTTP

`transaction-service` calls `account-service` before saving a transfer.

Key file:
- [AccountServiceClient.java](file:///d:/Study/springboot-microservice-master/transaction-service/src/main/java/com/example/banking/transaction/client/AccountServiceClient.java)

## Resilience

The outbound call is protected with Resilience4j:
- retry
- circuit breaker

Configuration is in [transaction-service application.yml](file:///d:/Study/springboot-microservice-master/transaction-service/src/main/resources/application.yml).

## Integration mindset

This is the main example in the repo for discussing:
- synchronous validation before a business transaction
- tradeoffs between HTTP calls and event-driven handoff
- timeout and retry handling in microservices
