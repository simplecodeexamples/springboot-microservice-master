package com.example.banking.gateway.filter;

import com.example.banking.common.HttpHeadersExt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Applies cross-cutting request behavior such as correlation, authentication, logging, rate limiting, or trust enforcement before business logic runs.
 */

@Component
public class RateLimitingGlobalFilter implements GlobalFilter, Ordered {
    private static final String X_FORWARDED_FOR = "X-Forwarded-For";
    private static final List<String> RATE_LIMITED_PATH_PREFIXES = List.of(
            "/api/v1/accounts",
            "/api/v1/transfers",
            "/api/v1/notifications"
    );

    private final boolean enabled;
    private final int requestsPerWindow;
    private final long windowSeconds;
    private final GatewayErrorResponseWriter errorResponseWriter;
    private final ConcurrentHashMap<String, RateWindow> rateWindows = new ConcurrentHashMap<>();

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public RateLimitingGlobalFilter(
            @Value("${banking.gateway.rate-limit.enabled:true}") boolean enabled,
            @Value("${banking.gateway.rate-limit.requests-per-window:20}") int requestsPerWindow,
            @Value("${banking.gateway.rate-limit.window-seconds:60}") long windowSeconds,
            GatewayErrorResponseWriter errorResponseWriter
    ) {
        this.enabled = enabled;
        this.requestsPerWindow = requestsPerWindow;
        this.windowSeconds = windowSeconds;
        this.errorResponseWriter = errorResponseWriter;
    }

    /**
    * Applies the cross-cutting request logic and decides whether processing should continue or stop with an error response.
    */

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (!enabled || RATE_LIMITED_PATH_PREFIXES.stream().noneMatch(path::startsWith)) {
            return chain.filter(exchange);
        }

        String key = resolveRateLimitKey(exchange);
        long window = Instant.now().getEpochSecond() / windowSeconds;
        RateWindow rateWindow = rateWindows.compute(key, (ignored, existing) -> {
            if (existing == null || existing.window() != window) {
                return new RateWindow(window, 1);
            }
            existing.increment();
            return existing;
        });

        if (rateWindow.count() > requestsPerWindow) {
            exchange.getResponse().getHeaders().set("X-Rate-Limit-Limit", String.valueOf(requestsPerWindow));
            exchange.getResponse().getHeaders().set("X-Rate-Limit-Window-Seconds", String.valueOf(windowSeconds));
            return errorResponseWriter.write(
                    exchange,
                    HttpStatus.TOO_MANY_REQUESTS,
                    "RATE_LIMIT_EXCEEDED",
                    "Too many requests for the current rate-limit window"
            );
        }

        exchange.getResponse().getHeaders().set("X-Rate-Limit-Limit", String.valueOf(requestsPerWindow));
        exchange.getResponse().getHeaders().set("X-Rate-Limit-Window-Seconds", String.valueOf(windowSeconds));
        return chain.filter(exchange);
    }

    private String resolveRateLimitKey(ServerWebExchange exchange) {
        String user = exchange.getRequest().getHeaders().getFirst(HttpHeadersExt.AUTHENTICATED_USER);
        if (user != null && !user.isBlank()) {
            return "user:" + user;
        }

        String forwardedFor = exchange.getRequest().getHeaders().getFirst(X_FORWARDED_FOR);
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return "ip:" + forwardedFor.split(",")[0].trim();
        }

        if (exchange.getRequest().getRemoteAddress() != null) {
            return "ip:" + exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        }

        return "ip:unknown";
    }

    /**
    * Retrieves order and returns the result in the format expected by the caller.
    */

    @Override
    public int getOrder() {
        return 10;
    }

    private static final class RateWindow {
        private final long window;
        private int count;

        private RateWindow(long window, int count) {
            this.window = window;
            this.count = count;
        }

        private long window() {
            return window;
        }

        private int count() {
            return count;
        }

        private void increment() {
            count++;
        }
    }
}
