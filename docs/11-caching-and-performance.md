# Caching and Performance

## Caching

`account-service` uses Spring Cache with Caffeine for branch lookups.

Relevant files:
- [BranchService.java](file:///d:/Study/springboot-microservice-master/account-service/src/main/java/com/example/banking/account/service/BranchService.java)
- [application.yml](file:///d:/Study/springboot-microservice-master/account-service/src/main/resources/application.yml)

Current cache names:
- `branchById`
- `branchByCode`

## Query performance

The repository demonstrates:
- pageable lookups
- JPQL join queries
- entity graph based read optimization to avoid N+1 reads on details endpoints

## Future performance topics

The blueprint also calls out:
- native reporting queries
- `CompletableFuture`
- virtual threads

Those are still suitable next enhancements.
