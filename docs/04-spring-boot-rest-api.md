# Spring Boot REST API

## What is this?

Each service exposes **versioned REST endpoints** under `/api/v1`. Controllers validate input with Jakarta Bean Validation, return DTOs (records), and map errors through `@ControllerAdvice` handlers. OpenAPI/Swagger documents every endpoint when springdoc is on the classpath.

## Why it matters in interviews

- Explain controller → service → repository layering.
- Compare `@RestController` vs `@Controller` + `@ResponseBody`.
- Describe validation with `@Valid` and custom error responses.
- Walk through pagination with `Pageable` and `Page<T>`.
- Read Swagger UI and explain how it relates to the OpenAPI JSON spec.

## Where in this project

| Service | Controller | Base path |
|---------|------------|-----------|
| account | [AccountController.java](../account-service/src/main/java/com/example/banking/account/controller/AccountController.java) | `/api/v1/accounts` |
| account | [CustomerController.java](../account-service/src/main/java/com/example/banking/account/controller/CustomerController.java) | `/api/v1/customers` |
| account | [BranchController.java](../account-service/src/main/java/com/example/banking/account/controller/BranchController.java) | `/api/v1/branches` |
| transaction | [TransferController.java](../transaction-service/src/main/java/com/example/banking/transaction/controller/TransferController.java) | `/api/v1/transfers` |
| notification | [NotificationController.java](../notification-service/src/main/java/com/example/banking/notification/controller/NotificationController.java) | `/api/v1/notifications` |
| identity | [AuthController.java](../identity-service/src/main/java/com/example/banking/identity/controller/AuthController.java) | `/api/v1/auth` |

Error handling example: [GlobalExceptionHandler.java](../account-service/src/main/java/com/example/banking/account/exception/GlobalExceptionHandler.java)

## Walkthrough — create account then query

1. `POST /api/v1/branches` with `{"code":"HQ","name":"Headquarters"}`.
2. `POST /api/v1/customers` with `{"fullName":"Alex Smith","email":"alex@example.com"}`.
3. `POST /api/v1/accounts` with `{"customerId":1,"branchId":1,"initialBalance":1000.00}`.
4. `GET /api/v1/accounts/1` returns `AccountDto` with balance and version.
5. `GET /api/v1/accounts/1/summary` returns parallel-fetched account + branch summary.

Each step hits the controller, which delegates to a `@Service` method inside a transaction boundary.

## Controller patterns

Common annotations in this repo:

- `@RequestBody` — JSON request bodies (`CreateAccountRequest`, `CreateTransferRequest`)
- `@PathVariable` — resource id in path (`/accounts/{id}`)
- `@RequestParam` — filters and pagination (`customerId`, `status`, `page`, `size`)
- `ResponseEntity<T>` — explicit status codes where needed (e.g. `202 Accepted` for alerts)
- `@Valid` — triggers validation on request records

Pagination endpoints accept Spring Data `Pageable` (query params `page`, `size`, `sort`).

## Error handling

`GlobalExceptionHandler` maps domain exceptions to HTTP status:

- `AccountNotFoundException` → 404
- Validation failures → 400 with field details
- Optimistic lock conflicts → 409

Clients always receive a consistent JSON error shape from [ApiErrorResponse.java](../common-lib/src/main/java/com/example/banking/common/error/ApiErrorResponse.java).

## Reading Swagger UI

Each API service exposes Swagger when running:

| Service | URL |
|---------|-----|
| account-service | http://localhost:8081/swagger-ui.html |
| transaction-service | http://localhost:8082/swagger-ui.html |
| notification-service | http://localhost:8083/swagger-ui.html |
| identity-service | http://localhost:8084/swagger-ui.html |

### Steps

1. Start a service (Core Path: `mvn -pl account-service spring-boot:run -Dspring-boot.run.profiles=docker,standalone`).
2. Open Swagger UI in the browser.
3. Expand a tag (e.g. **Accounts**) and pick an operation.
4. Click **Try it out**, fill parameters/body, **Execute**.
5. Compare with raw OpenAPI JSON: `GET /v3/api-docs`.

### JWT in Swagger (Platform Path)

On services with a global bearer security scheme, click **Authorize** and enter:

```
Bearer <your-jwt-from-login>
```

Login itself uses `@SecurityRequirements` (empty) so Swagger does not require a token for `POST /api/v1/auth/login`.

See [19-swagger-and-api-docs.md](19-swagger-and-api-docs.md) for annotation patterns.

## Try it yourself

```bash
# Create account (after branch + customer)
curl -X POST http://localhost:8081/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{"customerId":1,"branchId":1,"initialBalance":500.00}'

# Page accounts by status
curl "http://localhost:8081/api/v1/accounts/page?status=ACTIVE&page=0&size=10&sort=balance,desc"

# OpenAPI spec
curl http://localhost:8081/v3/api-docs | jq '.info.title'
```

## Common mistakes

- Sending wrong content type — APIs expect `application/json`.
- Omitting required query params on paginated endpoints (`status`, `pageable`).
- Testing through gateway before understanding direct service ports on Core Path.
- Ignoring `@Version` on balance updates — concurrent PATCH can return 409.

## Related docs

- [05-data-jpa-and-queries.md](05-data-jpa-and-queries.md)
- [19-swagger-and-api-docs.md](19-swagger-and-api-docs.md)
- [07-backend-features-and-validations.md](07-backend-features-and-validations.md)
