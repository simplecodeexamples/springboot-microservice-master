# JPA Relationships, Transactions, and Locking

## What is this?

Banking balances must stay correct under concurrent updates. This repo shows **optimistic locking** (`@Version`) and **pessimistic locking** (`SELECT … FOR UPDATE`) on account balance changes, plus read-only `@Transactional` on query methods.

## Why it matters in interviews

- When to use optimistic vs pessimistic locking.
- What happens when two threads update the same `@Version` row.
- Explain `readOnly=true` on query transactions.
- Describe lost updates without any locking strategy.

## Where in this project

- Entity: [Account.java](../account-service/src/main/java/com/example/banking/account/entity/Account.java) — `@Version` field
- Migration: [V3__optimistic_locking.sql](../account-service/src/main/resources/db/migration/V3__optimistic_locking.sql)
- Optimistic endpoint: `PATCH /api/v1/accounts/{id}/balance`
- Pessimistic endpoint: `PATCH /api/v1/accounts/{id}/balance/pessimistic`
- Repository: [AccountRepository.java](../account-service/src/main/java/com/example/banking/account/repository/AccountRepository.java) — `findByIdForUpdate`

## Optimistic locking walkthrough

1. Thread A reads account id=1, version=0, balance=100.
2. Thread B reads account id=1, version=0, balance=100.
3. Thread A adds 10 → saves → version becomes 1, balance=110.
4. Thread B adds 5 → save fails with **OptimisticLockException** because version is no longer 0.

Use when conflicts are **rare** — most banking reads, occasional contested writes.

## Pessimistic locking walkthrough

1. Thread A calls `findByIdForUpdate` — row locked in DB.
2. Thread B tries same update — **blocks** until A commits.
3. Thread A commits → B proceeds with fresh data.

Use when you **must serialize** updates (high contention on one account).

## Try it yourself

```bash
# Optimistic (default)
curl -X PATCH http://localhost:8081/api/v1/accounts/1/balance \
  -H "Content-Type: application/json" \
  -d '{"delta": 10.00}'

# Pessimistic
curl -X PATCH http://localhost:8081/api/v1/accounts/1/balance/pessimistic \
  -H "Content-Type: application/json" \
  -d '{"delta": 10.00}'
```

Fire two concurrent PATCH requests with a tool like `ab` or Postman runner to observe conflict behavior.

## Common mistakes

- Using pessimistic locks everywhere — hurts throughput.
- Omitting `@Version` on entities that need optimistic control.
- Long-running transactions while holding pessimistic locks — causes deadlocks.

## Related docs

- [05-data-jpa-and-queries.md](05-data-jpa-and-queries.md)
- [07-backend-features-and-validations.md](07-backend-features-and-validations.md)
