# Backend Features and Validations

## Validation

The services use Bean Validation annotations on request DTOs for input constraints.

Patterns already present in the codebase include:
- mandatory request fields
- numeric validation by type choice and business checks
- consistent exception responses through controller advice

## Exception handling

Current examples:
- [GlobalExceptionHandler.java](file:///d:/Study/springboot-microservice-master/account-service/src/main/java/com/example/banking/account/exception/GlobalExceptionHandler.java)

Handled scenarios include:
- resource not found
- optimistic lock conflict
- invalid request payloads

## Suggested expansion

The blueprint mentions contact APIs and JPA auditing. Those are not yet implemented and remain good next backlog items if you want the docs and code to stay perfectly aligned.
