# Swagger and OpenAPI Annotations

## What is this?

Each API service exposes **Swagger UI** via springdoc-openapi. Controllers use `@Tag`, `@Operation`, `@ApiResponses`, and `@Parameter`; DTOs use `@Schema`. OpenAPI config adds **JWT bearer auth** and **server URLs** (direct port + gateway).

## Why it matters in interviews

- Difference between OpenAPI spec and Swagger UI.
- How `@Schema` on records improves generated docs.
- Global security scheme vs per-endpoint `@SecurityRequirements`.
- Contract-first vs code-first API design.

## Where in this project

| Service | OpenAPI config | Swagger UI |
|---------|----------------|--------------|
| account-service | [OpenApiConfig.java](../account-service/src/main/java/com/example/banking/account/config/OpenApiConfig.java) | http://localhost:8081/swagger-ui.html |
| transaction-service | [OpenApiConfig.java](../transaction-service/src/main/java/com/example/banking/transaction/config/OpenApiConfig.java) | http://localhost:8082/swagger-ui.html |
| notification-service | [OpenApiConfig.java](../notification-service/src/main/java/com/example/banking/notification/config/OpenApiConfig.java) | http://localhost:8083/swagger-ui.html |
| identity-service | [OpenApiConfig.java](../identity-service/src/main/java/com/example/banking/identity/config/OpenApiConfig.java) | http://localhost:8084/swagger-ui.html |

Example annotated controller: [AccountController.java](../account-service/src/main/java/com/example/banking/account/controller/AccountController.java)

## Annotation patterns used

### Controller class

```java
@Tag(name = "Accounts", description = "...")
@RestController
public class AccountController { ... }
```

### Endpoint method

```java
@Operation(summary = "Get account by id")
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Account found"),
    @ApiResponse(responseCode = "404", description = "Account not found", content = @Content)
})
```

### DTO field

```java
@Schema(description = "Account primary key", example = "1")
Long id
```

### Public login (no auth in docs)

```java
@SecurityRequirements  // empty — overrides global bearer requirement
@PostMapping("/login")
```

### OpenAPI config — JWT + servers

```java
.components(new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
    .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
.addServersItem(new Server().url("http://localhost:8081").description("Direct service"))
.addServersItem(new Server().url("http://localhost:8080").description("API Gateway"))
```

## Walkthrough — read Swagger UI

1. Start `account-service`.
2. Open http://localhost:8081/swagger-ui.html
3. Click **Authorize**, paste `Bearer <jwt>` (Platform Path with identity-service).
4. Expand **Accounts** → `GET /api/v1/accounts/{id}/summary`.
5. Compare with raw spec: http://localhost:8081/v3/api-docs

## Tests

Integration tests verify OpenAPI JSON is exposed:

- [AccountServiceDocsAndActuatorTest.java](../account-service/src/test/java/com/example/banking/account/docs/AccountServiceDocsAndActuatorTest.java)
- Similar tests in transaction, notification, identity modules.

## Try it yourself

```bash
curl http://localhost:8081/v3/api-docs | jq '.info.title'
```

## Common mistakes

- Annotating only controllers but not DTOs — request bodies show as empty objects.
- Global bearer requirement on `/login` — use `@SecurityRequirements` to exclude.
- Wrong server URL in `@Server` — match Core Path direct ports vs gateway.

## Related docs

- [04-spring-boot-rest-api.md](04-spring-boot-rest-api.md)
- [09-spring-security-and-jwt.md](09-spring-security-and-jwt.md)
