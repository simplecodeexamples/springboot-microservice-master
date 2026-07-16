# 03 — RxJS for Interviews

## What is this?

**RxJS** models async data as **Observables**. Angular uses them for HTTP, forms, and routing. This module demos three operators interviewers love: `switchMap`, `catchError`, `shareReplay`.

## Why it matters in interviews

- **Cold vs hot** observables — HttpClient returns cold (each subscriber triggers a new request unless shared).
- **switchMap** — cancels outdated work (typeahead search).
- **catchError** — recover or show fallback without breaking the stream.
- **shareReplay** — cache last value for multiple subscribers.

## Where in this project

| File | Operator |
|------|----------|
| [`src/app/features/rxjs-patterns/rxjs-patterns.component.ts`](../src/app/features/rxjs-patterns/rxjs-patterns.component.ts) | All three demos |

## Walkthrough

1. Open `/rxjs-patterns`.
2. Type account ids quickly — `switchMap` keeps only the latest HTTP call.
3. Invalid id — `catchError` shows banner.
4. Reload shared stream — `shareReplay` caches for subscribers.

## Interview prompt

> "How do you avoid search race conditions?"

Answer: `debounceTime` + `distinctUntilChanged` + `switchMap`.
