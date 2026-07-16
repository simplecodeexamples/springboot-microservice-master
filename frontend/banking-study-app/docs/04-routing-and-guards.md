# 04 — Routing and Guards

## What is this?

**Routing** maps URLs to components. **Lazy loading** downloads feature code on demand. A **route guard** (`canActivate`) blocks routes until the user is authenticated.

## Why it matters in interviews

- Explain lazy loading and bundle splitting.
- Implement `CanActivateFn` (functional guard).
- Describe login redirect with `returnUrl` query param.

## Where in this project

| File | Purpose |
|------|---------|
| [`src/app/app.routes.ts`](../src/app/app.routes.ts) | Lazy `loadChildren` |
| [`src/app/core/auth/auth.guard.ts`](../src/app/core/auth/auth.guard.ts) | Redirects to login |
| [`src/app/features/route-guards/login.component.ts`](../src/app/features/route-guards/login.component.ts) | Login form |
| [`src/app/features/route-guards/protected.component.ts`](../src/app/features/route-guards/protected.component.ts) | Guarded `/auth/me` call |

## Walkthrough

1. Visit `/route-guards/protected` without token → redirected to login.
2. Login with `user` / `password`.
3. JWT stored; interceptor adds header; protected page loads profile.

## Try it yourself

```bash
curl -X POST http://localhost:8084/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\":\"user\",\"password\":\"password\"}"
```
