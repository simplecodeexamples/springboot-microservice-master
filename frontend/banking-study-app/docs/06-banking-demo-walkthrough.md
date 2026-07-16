# 06 — Banking Demo Walkthrough

## What is this?

Minimal Core Path UI: list accounts, create transfer — wired to account-service (:8081) and transaction-service (:8082).

## Walkthrough

1. Start Docker Core infra + account/transaction services (standalone profile).
2. `cd frontend/banking-study-app && npm start`
3. Create accounts via `/http-basics` if needed.
4. Open `/banking-demo` — list by customerId, submit transfer.

## Files

- [`banking-demo.component.ts`](../src/app/features/banking-demo/banking-demo.component.ts)
- [`account-list.component.ts`](../src/app/features/banking-demo/account-list.component.ts)
- [`create-transfer.component.ts`](../src/app/features/banking-demo/create-transfer.component.ts)

## Platform mode

`ng serve --configuration=platform` routes all APIs through gateway :8080.
