# Databases with Docker

## MySQL in local development

MySQL runs from [docker-compose.yml](file:///d:/Study/springboot-microservice-master/docker/docker-compose.yml) as `mysql-db`.

Default local credentials:
- database: `banking`
- username: `banking_user`
- password: `banking_pass`
- root password: `root`

## Service configuration

Database properties are externalized through environment variables.

Examples:
- [account-service application.yml](file:///d:/Study/springboot-microservice-master/account-service/src/main/resources/application.yml)
- [transaction-service application.yml](file:///d:/Study/springboot-microservice-master/transaction-service/src/main/resources/application.yml)

## Flyway

This repo uses Flyway migrations with separate schema history tables per service to avoid conflicts in the shared local database.

Examples:
- `flyway_schema_history_account`
- `flyway_schema_history_transaction`

## H2 fallback

For lightweight local tests, services still default to in-memory H2 unless Docker profile properties are supplied.
