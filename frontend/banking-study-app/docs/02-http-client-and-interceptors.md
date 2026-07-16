# 02 — HttpClient and Interceptors

## What is this?

**HttpClient** is Angular's wrapper around `fetch`/XHR for typed REST calls. An **interceptor** is middleware that runs on every outgoing request — here we attach the JWT `Authorization` header after login.

## Why it matters in interviews

- Difference between `HttpClient` and raw `fetch`.
- What interceptors are and when to use them (auth, correlation IDs, error mapping).
- How the same UI talks to direct services (Core Path) vs gateway (Platform Path).

## Where in this project

| File | Purpose |
|------|---------|
| [`src/app/core/interceptors/jwt.interceptor.ts`](../src/app/core/interceptors/jwt.interceptor.ts) | Adds `Bearer` token from localStorage |
| [`src/app/core/auth/token-storage.service.ts`](../src/app/core/auth/token-storage.service.ts) | Persists token |
| [`src/app/shared/services/account-api.service.ts`](../src/app/shared/services/account-api.service.ts) | GET/POST account APIs |
| [`src/app/features/http-basics/http-basics.component.ts`](../src/app/features/http-basics/http-basics.component.ts) | Live GET/POST demo |
| Backend: [`account-service/.../AccountController.java`](../../../account-service/src/main/java/com/example/banking/account/controller/AccountController.java) | REST endpoints |

## Walkthrough

1. User opens **HTTP Basics** → clicks "Fetch" for account id `1`.
2. `AccountApiService.getById()` calls `GET http://localhost:8081/api/v1/accounts/1`.
3. No token yet — interceptor passes request unchanged.
4. After login (Route Guards module), interceptor reads token and sets `Authorization: Bearer <jwt>`.

## Try it yourself

With account-service running on 8081:

```bash
# Same call the UI makes
curl http://localhost:8081/api/v1/accounts/1

curl -X POST http://localhost:8081/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{"customerId":1,"initialBalance":100.00}'
```

In the UI: navigate to `/http-basics` and run both panels.

## Common mistakes

- Storing JWT in memory only — refresh loses login; this tutorial uses `localStorage` for simplicity (mention httpOnly cookies in production interviews).
- Calling HttpClient directly from components — prefer injectable services (`AccountApiService`) for testability.

## Interview prompt

> "How does Angular attach JWT to every API call?"

Answer: functional interceptor registered in `provideHttpClient(withInterceptors([jwtInterceptor]))`, reads token from a service, clones request with `setHeaders`.
