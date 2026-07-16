# Spring Security and JWT

## What is this?

Authentication uses **stateless JWT**: `identity-service` validates username/password and issues a token. The **API gateway** validates the token on protected routes and forwards trusted identity headers to downstream services. Domain services only trust identity when the gateway's internal secret matches.

## Why it matters in interviews

- Explain stateless vs session-based auth.
- Trace login → JWT → gateway filter → downstream headers.
- Why downstream services must **reject** spoofed `X-Authenticated-User` headers.
- Describe CSRF implications for stateless APIs (typically disabled for pure REST).

## Where in this project

| Piece | File |
|-------|------|
| Login / me | [AuthController.java](../identity-service/src/main/java/com/example/banking/identity/controller/AuthController.java) |
| JWT issue/parse | [JwtService.java](../identity-service/src/main/java/com/example/banking/identity/jwt/JwtService.java) |
| Security filter chain | [SecurityConfig.java](../identity-service/src/main/java/com/example/banking/identity/config/SecurityConfig.java) |
| Gateway auth | [AuthGlobalFilter.java](../api-gateway/src/main/java/com/example/banking/gateway/filter/AuthGlobalFilter.java) |
| Trusted headers | [TrustedInternalRequestResolver.java](../common-lib/src/main/java/com/example/banking/common/TrustedInternalRequestResolver.java) |

## Walkthrough — login to protected call

1. `POST http://localhost:8084/api/v1/auth/login` with `{"username":"user","password":"password"}` (set `JWT_SECRET` ≥ 32 chars).
2. Response: `{"accessToken":"eyJ...","tokenType":"Bearer"}`.
3. Via gateway: `GET http://localhost:8080/api/v1/auth/me` with header `Authorization: Bearer eyJ...`.
4. Gateway validates JWT, strips client-supplied internal headers, adds:
   - `X-Authenticated-User`
   - `X-Authenticated-Roles`
   - `X-Gateway-Internal-Auth`
   - `X-Correlation-Id`
5. Downstream service reads identity via [AuthenticatedRequestContextHolder.java](../common-lib/src/main/java/com/example/banking/common/AuthenticatedRequestContextHolder.java).

## Core Path note

On Core Path you can hit services **directly** without JWT (no gateway). Platform Path adds gateway-enforced auth.

## Try it yourself

```bash
# Login (identity-service direct)
curl -X POST http://localhost:8084/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"password"}'

# Use token
curl http://localhost:8084/api/v1/auth/me \
  -H "Authorization: Bearer <token>"
```

## Common mistakes

- JWT secret too short — identity-service rejects startup.
- Calling account-service directly with fake `X-Authenticated-User` — rejected unless internal secret matches.
- Storing JWT in logs — treat tokens as secrets.

## Related docs

- [04-spring-boot-rest-api.md](04-spring-boot-rest-api.md)
- [19-swagger-and-api-docs.md](19-swagger-and-api-docs.md)
