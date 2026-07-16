# Angular Interview Knowledge Path

Tutorial-style Angular frontend for this banking microservices repo. Work through the modules in order — each maps to interview topics and links to source files.

## Modules (in order)

| # | Topic | Doc | Code |
|---|-------|-----|------|
| 1 | Project setup & standalone components | [01-angular-setup.md](./01-angular-setup.md) | `src/app/app.config.ts`, `src/app/app.routes.ts` |
| 2 | HttpClient & JWT interceptor | [02-http-client-and-interceptors.md](./02-http-client-and-interceptors.md) | `src/app/core/interceptors/jwt.interceptor.ts`, `features/http-basics/` |
| 3 | RxJS operators | [03-rxjs-for-interviews.md](./03-rxjs-for-interviews.md) | `features/rxjs-patterns/` |
| 4 | Routing, lazy loading, guards | [04-routing-and-guards.md](./04-routing-and-guards.md) | `features/route-guards/`, `core/auth/auth.guard.ts` |
| 5 | Reactive forms & validators | [05-reactive-forms.md](./05-reactive-forms.md) | `features/reactive-forms/` |
| 6 | Banking demo (Core Path) | [06-banking-demo-walkthrough.md](./06-banking-demo-walkthrough.md) | `features/banking-demo/` |

## Quick start

```bash
cd frontend/banking-study-app
npm install
npm start                 # Core Path env (ports 8081–8084)
npm run start:platform    # Gateway env (port 8080)
```

Open `http://localhost:4200`.

## Backend pairing

| Module | Backend service | Port (Core) |
|--------|-----------------|-------------|
| HTTP Basics / Banking Demo (accounts) | account-service | 8081 |
| Reactive Forms / Banking Demo (transfer) | transaction-service | 8082 |
| Route Guards (login) | identity-service | 8084 |
| Platform mode (all APIs) | api-gateway | 8080 |

See root [README.md](../../README.md) for Spring Boot startup.
