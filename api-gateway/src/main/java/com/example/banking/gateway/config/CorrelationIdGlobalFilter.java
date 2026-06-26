package com.example.banking.gateway.config;

import com.example.banking.common.HttpHeadersExt;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Applies cross-cutting request behavior such as correlation, authentication, logging, rate limiting, or trust enforcement before business logic runs.
 */

@Component
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {
    /**
    * Applies the cross-cutting request logic and decides whether processing should continue or stop with an error response.
    */

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String correlationId = exchange.getRequest().getHeaders().getFirst(HttpHeadersExt.CORRELATION_ID);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(HttpHeadersExt.CORRELATION_ID, correlationId)
                .build();

        exchange.getResponse().getHeaders().set(HttpHeadersExt.CORRELATION_ID, correlationId);

        return chain.filter(exchange.mutate().request(request).build());
    }

    /**
    * Retrieves order and returns the result in the format expected by the caller.
    */

    @Override
    public int getOrder() {
        return -2;
    }
}

