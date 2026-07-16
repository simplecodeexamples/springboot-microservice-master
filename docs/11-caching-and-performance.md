# Caching, Async, and Virtual Threads

## What is this?

`account-service` caches branch lookups with **Caffeine**, exposes a **parallel summary API** using `CompletableFuture.thenCombine`, and runs async work on **virtual threads** when the `standalone` profile enables `spring.threads.virtual.enabled=true`.

## Why it matters in interviews

- Cache eviction vs TTL — when `@CacheEvict` runs on branch create.
- `CompletableFuture.supplyAsync` + `thenCombine` vs sequential calls.
- Virtual threads vs platform thread pools (Java 21).
- Transaction boundaries when calling `@Transactional` methods from async tasks.

## Where in this project

| Piece | File |
|-------|------|
| Branch cache | [BranchService.java](../account-service/src/main/java/com/example/banking/account/service/BranchService.java) |
| Cache config | [application.yml](../account-service/src/main/resources/application.yml) |
| Summary API | [AccountService.getAccountSummary](../account-service/src/main/java/com/example/banking/account/service/AccountService.java) |
| Virtual thread executor | [AsyncConfig.java](../account-service/src/main/java/com/example/banking/account/config/AsyncConfig.java) |
| Virtual threads profile | [application-standalone.yml](../account-service/src/main/resources/application-standalone.yml) |

## Caching walkthrough

1. First `GET /api/v1/branches/1` hits database, stores in `branchById` cache.
2. Second call returns cached value (no DB query).
3. `POST /api/v1/branches` evicts all branch cache entries via `@CacheEvict`.

## CompletableFuture summary walkthrough

`GET /api/v1/accounts/{id}/summary`:

1. Quick lookup of `branchId` for the account.
2. **Parallel** on virtual threads:
   - Fetch full `AccountDto`
   - Fetch `BranchDto` by branch id
3. `thenCombine` merges into `AccountSummaryDto`.

Demonstrates fan-out for interview discussion even when branch id depends on account.

## Try it yourself

```bash
curl http://localhost:8081/api/v1/accounts/1/summary
```

Run with `docker,standalone` profile and check logs for `service_timing` on parallel service calls.

## Common mistakes

- Caching mutable entities — this repo caches DTOs after mapping.
- Using `join()` on the servlet thread without need — acceptable for demo; production might use async MVC.
- Assuming virtual threads replace all thread pools — blocking I/O benefits most.

## Related docs

- [05-data-jpa-and-queries.md](05-data-jpa-and-queries.md)
- [12-config-profiles-and-15-factors.md](12-config-profiles-and-15-factors.md)
