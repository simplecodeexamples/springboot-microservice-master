# Logging, Correlation IDs, and AOP

## What is this?

Every request gets a **correlation ID** propagated from the gateway (or generated locally) so logs across services share a trace key. **AOP** wraps `@Service` methods in `account-service` to log execution duration — a simple cross-cutting concern without modifying each service method.

## Why it matters in interviews

- Explain MDC and correlation ID propagation.
- Compare AOP `@Around` vs manual timing in every method.
- Describe structured logging vs plain text.
- When AOP is appropriate (cross-cutting) vs wrong (core business logic).

## Where in this project

| Piece | File |
|-------|------|
| Correlation filter (account) | [CorrelationIdFilter.java](../account-service/src/main/java/com/example/banking/account/config/CorrelationIdFilter.java) |
| Gateway correlation | [CorrelationIdGlobalFilter.java](../api-gateway/src/main/java/com/example/banking/gateway/config/CorrelationIdGlobalFilter.java) |
| Shared logback config | [logback-spring.xml](../common-lib/src/main/resources/logback-spring.xml) |
| AOP timing aspect | [ServiceMethodTimingAspect.java](../account-service/src/main/java/com/example/banking/account/aop/ServiceMethodTimingAspect.java) |

## Correlation ID flow

1. Client sends request (optional `X-Correlation-Id`).
2. Gateway generates or forwards ID, adds to downstream request.
3. Servlet filter puts ID in MDC — log pattern includes it.
4. Response echoes `X-Correlation-Id` for client debugging.

## AOP walkthrough

When any `@Service` method in `account-service` runs, `ServiceMethodTimingAspect` logs:

```
service_timing method=AccountService.getAccountById(..) durationMs=3
```

Pointcut: `within(@org.springframework.stereotype.Service *)` — all service beans in the module.

## ELK stack (Advanced)

With full Docker compose + `elk` profile, logs ship to Logstash → Elasticsearch → Kibana. See [02-local-dev-environment.md](02-local-dev-environment.md).

## Try it yourself

```bash
curl -H "X-Correlation-Id: demo-123" http://localhost:8081/api/v1/accounts/1
```

Watch account-service console for `service_timing` and correlation in log output.

## Common mistakes

- Forgetting to clear MDC after request — filters must clean up in `finally`.
- Logging PII (full account numbers, passwords) — this demo uses ids only.
- Over-broad AOP pointcuts that wrap repositories or controllers unintentionally.

## Related docs

- [13-observability-and-actuator.md](13-observability-and-actuator.md)
- [11-caching-and-performance.md](11-caching-and-performance.md)
