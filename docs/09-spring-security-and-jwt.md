# Spring Security and JWT

## Identity service

Authentication is implemented in `identity-service`.

Key files:
- [SecurityConfig.java](file:///d:/Study/springboot-microservice-master/identity-service/src/main/java/com/example/banking/identity/config/SecurityConfig.java)
- [JwtService.java](file:///d:/Study/springboot-microservice-master/identity-service/src/main/java/com/example/banking/identity/jwt/JwtService.java)
- [JwtAuthenticationFilter.java](file:///d:/Study/springboot-microservice-master/identity-service/src/main/java/com/example/banking/identity/jwt/JwtAuthenticationFilter.java)
- [AuthController.java](file:///d:/Study/springboot-microservice-master/identity-service/src/main/java/com/example/banking/identity/controller/AuthController.java)
- [AuthGlobalFilter.java](file:///d:/Study/springboot-microservice-master/api-gateway/src/main/java/com/example/banking/gateway/filter/AuthGlobalFilter.java)
- [RequestLoggingGlobalFilter.java](file:///d:/Study/springboot-microservice-master/api-gateway/src/main/java/com/example/banking/gateway/filter/RequestLoggingGlobalFilter.java)

## Exposed endpoints

- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`

## Security model

- Stateless JWT authentication
- Spring Security filter chain configuration
- Public access for auth and Swagger endpoints
- Protected `/me` endpoint backed by JWT parsing

## Gateway propagation

- `api-gateway` validates bearer tokens for protected account, transfer, and notification routes before forwarding requests downstream.
- The gateway removes any user-supplied internal auth headers before forwarding a request.
- For protected routes, the gateway adds:
  - `X-Authenticated-User`
  - `X-Authenticated-Roles`
  - `X-Gateway-Internal-Auth`
  - `X-Correlation-Id`
- Downstream servlet services only trust propagated identity when `X-Gateway-Internal-Auth` matches the shared `GATEWAY_INTERNAL_SECRET`.
- Requests that try to spoof internal auth headers directly against downstream services are rejected with `403`.

## Verification

- Run `mvn -pl api-gateway -am test` to execute both the gateway filter unit tests and the route-level integration tests that verify forwarded and scrubbed internal auth headers against in-process downstream test backends.
