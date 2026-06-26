package com.example.banking.gateway.filter;

import com.example.banking.common.HttpHeadersExt;
import com.example.banking.gateway.security.GatewayJwtService;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Applies cross-cutting request behavior such as correlation, authentication, logging, rate limiting, or trust enforcement before business logic runs.
 */

@Component
public class RequestLoggingGlobalFilter implements GlobalFilter, Ordered {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingGlobalFilter.class);
    private static final String X_FORWARDED_FOR = "X-Forwarded-For";

    private final GatewayJwtService gatewayJwtService;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public RequestLoggingGlobalFilter(GatewayJwtService gatewayJwtService) {
        this.gatewayJwtService = gatewayJwtService;
    }

    /**
    * Applies the cross-cutting request logic and decides whether processing should continue or stop with an error response.
    */

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startNanos = System.nanoTime();
        String method = exchange.getRequest().getMethod() != null
                ? exchange.getRequest().getMethod().name()
                : "UNKNOWN";
        String path = exchange.getRequest().getURI().getPath();

        return chain.filter(exchange)
                .doFinally(signalType -> logRequest(exchange, method, path, startNanos));
    }

    private void logRequest(ServerWebExchange exchange, String method, String path, long startNanos) {
        HttpStatusCode statusCode = exchange.getResponse().getStatusCode();
        String correlationId = Optional.ofNullable(exchange.getResponse().getHeaders().getFirst(HttpHeadersExt.CORRELATION_ID))
                .orElseGet(() -> exchange.getRequest().getHeaders().getFirst(HttpHeadersExt.CORRELATION_ID));
        String user = resolveUser(exchange);
        String client = resolveClient(exchange);
        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);

        log.info(
                "gateway_request method={} path={} status={} durationMs={} correlationId={} user={} client={}",
                method,
                path,
                statusCode != null ? statusCode.value() : 200,
                durationMs,
                correlationId != null ? correlationId : "n/a",
                user,
                client
        );
    }

    private String resolveUser(ServerWebExchange exchange) {
        String propagatedUser = exchange.getRequest().getHeaders().getFirst(HttpHeadersExt.AUTHENTICATED_USER);
        if (propagatedUser != null && !propagatedUser.isBlank()) {
            return propagatedUser;
        }

        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            try {
                return gatewayJwtService.parse(authorization.substring(7)).username();
            } catch (JwtException | IllegalArgumentException ex) {
                return "invalid-token";
            }
        }

        return "anonymous";
    }

    private String resolveClient(ServerWebExchange exchange) {
        String forwardedFor = exchange.getRequest().getHeaders().getFirst(X_FORWARDED_FOR);
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        if (exchange.getRequest().getRemoteAddress() != null) {
            return exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        }

        return "unknown";
    }

    /**
    * Retrieves order and returns the result in the format expected by the caller.
    */

    @Override
    public int getOrder() {
        return -1;
    }
}
