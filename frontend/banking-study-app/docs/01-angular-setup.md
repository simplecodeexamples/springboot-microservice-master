# 01 — Angular Setup

## What is this?

This folder is a **tutorial Angular app**, not a production banking UI. It uses **Angular 19** with **standalone components** (no NgModules) and **lazy-loaded routes** so each feature teaches one interview concept.

## Why it matters in interviews

- Explain the difference between standalone components and NgModules.
- Describe how `bootstrapApplication` replaces `platformBrowserDynamic().bootstrapModule`.
- Point to where routes are lazy-loaded and why that helps bundle size.

## Where in this project

| File | Purpose |
|------|---------|
| [`src/main.ts`](../src/main.ts) | Bootstraps the app with `bootstrapApplication` |
| [`src/app/app.config.ts`](../src/app/app.config.ts) | Registers router, HttpClient, interceptors |
| [`src/app/app.routes.ts`](../src/app/app.routes.ts) | Top-level routes + `loadChildren` lazy imports |
| [`src/environments/environment.core.ts`](../src/environments/environment.core.ts) | Direct service ports 8081–8084 |
| [`src/environments/environment.platform.ts`](../src/environments/environment.platform.ts) | All APIs via gateway :8080 |

## Walkthrough

1. `main.ts` calls `bootstrapApplication(AppComponent, appConfig)`.
2. `appConfig` provides the router and HTTP client (with JWT interceptor).
3. Visiting `/http-basics` triggers lazy load of `features/http-basics/http-basics.routes.ts`.
4. The header badge shows `env: core` or `env: platform` from the active environment file.

## Try it yourself

```bash
cd frontend/banking-study-app
npm install
npm start                    # uses environment.core.ts
ng serve --configuration=platform   # uses environment.platform.ts
```

## Common mistakes

- Forgetting to add `provideHttpClient()` in `app.config.ts` — every feature module needs it once at root.
- Putting feature logic in `app.component` instead of lazy feature folders — harder to explain lazy loading in interviews.

## Interview prompt

> "How would you structure a medium Angular app for code splitting?"

Answer sketch: feature folders, lazy `loadChildren`, shared `core/` for singletons (auth, interceptors), `shared/` for dumb components and DTO models.
