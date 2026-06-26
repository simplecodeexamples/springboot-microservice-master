package com.example.banking.gateway.filter;

import com.example.banking.common.HttpHeadersExt;
import com.example.banking.gateway.security.GatewayJwtPrincipal;
import com.example.banking.gateway.security.GatewayJwtService;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Applies cross-cutting request behavior such as correlation, authentication, logging, rate limiting, or trust enforcement before business logic runs.
 */

@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {
    private static final List<String> PUBLIC_PATH_PREFIXES = List.of(
            "/api/v1/auth",
            "/actuator",
            "/swagger-ui",
            "/v3/api-docs"
    );
    private static final List<String> PROTECTED_PATH_PREFIXES = List.of(
            "/api/v1/accounts",
            "/api/v1/transfers",
            "/api/v1/notifications"
    );

    private final GatewayJwtService gatewayJwtService;
    private final GatewayErrorResponseWriter errorResponseWriter;
    private final String internalGatewaySecret;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public AuthGlobalFilter(
            GatewayJwtService gatewayJwtService,
            GatewayErrorResponseWriter errorResponseWriter,
            @Value("${banking.gateway.internal-secret}") String internalGatewaySecret
    ) {
        this.gatewayJwtService = gatewayJwtService;
        this.errorResponseWriter = errorResponseWriter;
        this.internalGatewaySecret = internalGatewaySecret;
    }

    /**
    * Applies the cross-cutting request logic and decides whether processing should continue or stop with an error response.
    */

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate();
        requestBuilder.headers(headers -> {
            headers.remove(HttpHeadersExt.AUTHENTICATED_USER);
            headers.remove(HttpHeadersExt.AUTHENTICATED_ROLES);
            headers.remove(HttpHeadersExt.GATEWAY_INTERNAL_AUTH);
        });

        if (isPublicPath(path) || !isProtectedPath(path)) {
            return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
        }

        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return errorResponseWriter.write(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    "MISSING_BEARER_TOKEN",
                    "A Bearer token is required for this route"
            );
        }

        try {
            GatewayJwtPrincipal principal = gatewayJwtService.parse(authorization.substring(7));
            requestBuilder.headers(headers -> {
                headers.set(HttpHeadersExt.AUTHENTICATED_USER, principal.username());
                headers.set(HttpHeadersExt.AUTHENTICATED_ROLES, String.join(",", principal.roles()));
                headers.set(HttpHeadersExt.GATEWAY_INTERNAL_AUTH, internalGatewaySecret);
            });
            ServerHttpRequest request = requestBuilder.build();

            return chain.filter(exchange.mutate().request(request).build());
        } catch (JwtException | IllegalArgumentException ex) {
            return errorResponseWriter.write(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_BEARER_TOKEN",
                    "The supplied Bearer token is invalid or expired"
            );
        }
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATH_PREFIXES.stream().anyMatch(path::startsWith);
    }

    private boolean isProtectedPath(String path) {
        return PROTECTED_PATH_PREFIXES.stream().anyMatch(path::startsWith);
    }

    /**
    * Retrieves order and returns the result in the format expected by the caller.
    */

    @Override
    public int getOrder() {
        return 0;
    }
}
