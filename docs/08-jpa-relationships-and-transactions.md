# JPA Relationships and Optimistic Locking (@Version)

`account-service` includes an optimistic locking example using `@Version`.

## Where it is implemented

- Entity field:
  - [Account.java](file:///d:/Study/springboot-microservice-master/account-service/src/main/java/com/example/banking/account/entity/Account.java)
- Schema migration:
  - [V3__optimistic_locking.sql](file:///d:/Study/springboot-microservice-master/account-service/src/main/resources/db/migration/V3__optimistic_locking.sql)

## How to trigger optimistic locking

Run two concurrent updates against the same account:

- `PATCH /api/v1/accounts/{id}/balance` with body `{"delta": 1.00}`

If two requests update the same row concurrently, one of them can fail with an optimistic lock exception because the `version` column changed between read and write.

