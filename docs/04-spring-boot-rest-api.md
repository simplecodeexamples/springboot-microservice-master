# Spring Boot REST API

## API style

The project uses versioned REST endpoints under `/api/v1`.

Examples:
- `GET /api/v1/accounts/{id}`
- `GET /api/v1/accounts/page`
- `POST /api/v1/transfers`
- `POST /api/v1/auth/login`

## Controller patterns

Representative controllers:
- [AccountController.java](file:///d:/Study/springboot-microservice-master/account-service/src/main/java/com/example/banking/account/controller/AccountController.java)
- [TransferController.java](file:///d:/Study/springboot-microservice-master/transaction-service/src/main/java/com/example/banking/transaction/controller/TransferController.java)
- [AuthController.java](file:///d:/Study/springboot-microservice-master/identity-service/src/main/java/com/example/banking/identity/controller/AuthController.java)

Common request handling patterns:
- `@RequestBody` for create and update operations
- `@PathVariable` for resource lookup
- `@RequestParam` for paging and filtering
- `ResponseEntity` where explicit HTTP status control is useful

## Error handling

`account-service` includes centralized exception mapping in [GlobalExceptionHandler.java](file:///d:/Study/springboot-microservice-master/account-service/src/main/java/com/example/banking/account/exception/GlobalExceptionHandler.java).
