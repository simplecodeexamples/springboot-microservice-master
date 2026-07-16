# Data JPA, Pageable, and JPQL Queries

## What is this?

`account-service` demonstrates **Spring Data JPA** with pageable queries, JPQL joins, and entity graphs. You create customers and branches, link them to accounts, then query with filters, pagination, and joins — patterns common in banking CRUD and reporting APIs.

## Why it matters in interviews

- Explain `Pageable` vs `List` return types.
- Read JPQL and describe the SQL it generates.
- Discuss N+1 problems and how entity graphs help.
- Compare `@Query` JPQL vs derived query method names.

## Where in this project

- Controller: [AccountController.java](../account-service/src/main/java/com/example/banking/account/controller/AccountController.java)
- Repository: [AccountRepository.java](../account-service/src/main/java/com/example/banking/account/repository/AccountRepository.java)
- Entities: [Account.java](../account-service/src/main/java/com/example/banking/account/entity/Account.java), [Customer.java](../account-service/src/main/java/com/example/banking/account/entity/Customer.java), [Branch.java](../account-service/src/main/java/com/example/banking/account/entity/Branch.java)
- Migrations: [V1__init.sql](../account-service/src/main/resources/db/migration/V1__init.sql), [V2__customers_branches.sql](../account-service/src/main/resources/db/migration/V2__customers_branches.sql)

## JPQL queries in plain English

| Method | Plain English |
|--------|---------------|
| `findByStatus` | All accounts with a given status, paginated |
| `findHighValueAccounts` | Accounts in a branch (by code) with balance ≥ minimum |
| `searchByCustomerName` | Accounts whose customer's name contains a search string (case-insensitive) |
| `findDetailedById` | One account with customer + branch loaded (entity graph) |
| `findDetailedByStatus` | Page of accounts with customer + branch for a status |

### High-value accounts JPQL (concept)

> Select accounts joined to their branch where branch code matches and balance is at least X, return a page.

This is a **JOIN** — you filter on branch attributes while returning account rows.

### Search by customer name JPQL (concept)

> Select accounts joined to customer where customer full name contains `:name` (LIKE), paginated.

## Walkthrough — setup data then query

1. `POST /api/v1/branches` → `{"code":"HQ","name":"Headquarters"}`
2. `POST /api/v1/customers` → `{"fullName":"Alex Smith","email":"alex@example.com"}`
3. `POST /api/v1/accounts` → `{"customerId":1,"branchId":1,"initialBalance":1500.00}`
4. `GET /api/v1/accounts/high-value?branchCode=HQ&minBalance=1000&page=0&size=20`
5. `GET /api/v1/accounts/by-customer-name?name=alex&page=0&size=20`

## Try it yourself

```bash
curl "http://localhost:8081/api/v1/accounts/page?status=ACTIVE&page=0&size=10&sort=balance,desc"
curl "http://localhost:8081/api/v1/accounts/high-value?branchCode=HQ&minBalance=1000&page=0&size=20"
```

Swagger: http://localhost:8081/swagger-ui.html

## Common mistakes

- Forgetting to create branch/customer before account — foreign keys fail validation.
- Using `open-in-view: true` in production — this repo sets `open-in-view: false` to avoid lazy-load surprises in JSON serialization.
- Passing huge page sizes — use reasonable `size` and sort explicitly.

## Related docs

- [08-jpa-relationships-and-transactions.md](08-jpa-relationships-and-transactions.md)
- [11-caching-and-performance.md](11-caching-and-performance.md)
