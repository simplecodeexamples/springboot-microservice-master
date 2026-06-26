# Data JPA, Pageable, and JPQL Queries

This repository implements pageable + JPQL examples in `account-service`.

## Pageable endpoints

- Page accounts by status:
  - `GET /api/v1/accounts/page?status=ACTIVE&page=0&size=10&sort=balance,desc`
  - Implementation: [AccountController.java](file:///d:/Study/springboot-microservice-master/account-service/src/main/java/com/example/banking/account/controller/AccountController.java)
  - Repository: [AccountRepository.java](file:///d:/Study/springboot-microservice-master/account-service/src/main/java/com/example/banking/account/repository/AccountRepository.java)

## JPQL join queries

- Create required reference data:
  - Create branch: `POST /api/v1/branches` body `{"code":"HQ","name":"Headquarters"}`
  - Create customer: `POST /api/v1/customers` body `{"fullName":"Alex Smith","email":"alex@example.com"}`
  - Create account (link both): `POST /api/v1/accounts` body `{"customerId":<id>,"branchId":<id>,"initialBalance":1500.00}`

- High value accounts per branch code (JOIN):
  - `GET /api/v1/accounts/high-value?branchCode=HQ&minBalance=1000&page=0&size=20`
  - JPQL: `AccountRepository.findHighValueAccounts(...)`

- Search accounts by customer name (JOIN + LIKE):
  - `GET /api/v1/accounts/by-customer-name?name=alex&page=0&size=20`
  - JPQL: `AccountRepository.searchByCustomerName(...)`

## Schema

The entities exist for join queries:
- `Account` has read-only relations to `Customer` and `Branch` using foreign key columns.
- Flyway migrations:
  - [V1__init.sql](file:///d:/Study/springboot-microservice-master/account-service/src/main/resources/db/migration/V1__init.sql)
  - [V2__customers_branches.sql](file:///d:/Study/springboot-microservice-master/account-service/src/main/resources/db/migration/V2__customers_branches.sql)
