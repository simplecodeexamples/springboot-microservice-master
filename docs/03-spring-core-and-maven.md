# Spring Core and Maven

## Build structure

The root [pom.xml](file:///d:/Study/springboot-microservice-master/pom.xml) is a parent aggregator with Spring Boot and Spring Cloud dependency management.

Important ideas:
- One parent POM manages versions for all microservices.
- Each service is an independent Spring Boot module.
- `common-lib` is installed once and reused across services.

## Dependency injection

This codebase consistently uses constructor injection in services and controllers.

Examples:
- [AccountService.java](file:///d:/Study/springboot-microservice-master/account-service/src/main/java/com/example/banking/account/service/AccountService.java)
- [TransferService.java](file:///d:/Study/springboot-microservice-master/transaction-service/src/main/java/com/example/banking/transaction/service/TransferService.java)

Why constructor injection is preferred:
- Dependencies are explicit.
- Classes are easier to test.
- Required collaborators are immutable.

## Bean management

Common Spring annotations used across the repo:
- `@Configuration`
- `@Bean`
- `@Service`
- `@Repository`
- `@RestController`
