# 05 — Reactive Forms

## What is this?

**Reactive forms** are built in TypeScript with `FormBuilder` — ideal for validation and tests. This module mirrors backend `CreateTransferRequest` rules.

## Why it matters in interviews

- `FormGroup` vs `FormControl`.
- Built-in and custom validators.
- Cross-field validation (from ≠ to account).

## Where in this project

| File | Purpose |
|------|---------|
| [`transfer-form.component.ts`](../src/app/features/reactive-forms/transfer-form.component.ts) | Form UI |
| [`transfer.validators.ts`](../src/app/features/reactive-forms/validators/transfer.validators.ts) | Custom validators |
| Backend [`CreateTransferRequest.java`](../../../transaction-service/src/main/java/com/example/banking/transaction/dto/CreateTransferRequest.java) | Server rules |

## Walkthrough

Open `/reactive-forms`, submit invalid then valid transfer to transaction-service :8082.
