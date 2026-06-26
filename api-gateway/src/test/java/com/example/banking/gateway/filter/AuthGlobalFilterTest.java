package com.example.banking.gateway.filter;

import com.example.banking.common.HttpHeadersExt;
import com.example.banking.gateway.security.GatewayJwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AuthGlobalFilterTest {
    private static final String SECRET = "change-me-please-change-me-please";
    private static final String ISSUER = "banking-identity-service";
    private static final String INTERNAL_GATEWAY_SECRET = "change-me-internal-gateway-secret";

    private final GatewayJwtService gatewayJwtService = new GatewayJwtService(SECRET, ISSUER);
    private final AuthGlobalFilter authGlobalFilter =
            new AuthGlobalFilter(gatewayJwtService, new GatewayErrorResponseWriter(), INTERNAL_GATEWAY_SECRET);

    @Test
    void shouldRejectProtectedRouteWithoutBearerToken() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/accounts/123").build()
        );

        authGlobalFilter.filter(exchange, ignored -> Mono.empty()).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getBodyAsString().block()).contains("MISSING_BEARER_TOKEN");
    }

    @Test
    void shouldRejectProtectedRouteWithInvalidBearerToken() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/accounts/123")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                        .build()
        );

        authGlobalFilter.filter(exchange, ignored -> Mono.empty()).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getBodyAsString().block()).contains("INVALID_BEARER_TOKEN");
    }

    @Test
    void shouldPropagateAuthenticatedUserHeadersForValidBearerToken() {
        String token = issueToken("alice", List.of("ROLE_USER", "ROLE_ADMIN"));
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();
        GatewayFilterChain chain = exchange -> {
            forwardedExchange.set(exchange);
            return Mono.empty();
        };
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/accounts/123")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build()
        );

        authGlobalFilter.filter(exchange, chain).block();

        assertThat(forwardedExchange.get()).isNotNull();
        assertThat(forwardedExchange.get().getRequest().getHeaders().getFirst(HttpHeadersExt.AUTHENTICATED_USER))
                .isEqualTo("alice");
        assertThat(forwardedExchange.get().getRequest().getHeaders().getFirst(HttpHeadersExt.AUTHENTICATED_ROLES))
                .isEqualTo("ROLE_USER,ROLE_ADMIN");
        assertThat(forwardedExchange.get().getRequest().getHeaders().getFirst(HttpHeadersExt.GATEWAY_INTERNAL_AUTH))
                .isEqualTo(INTERNAL_GATEWAY_SECRET);
    }

    @Test
    void shouldStripSpoofedInternalHeadersBeforeForwardingProtectedRoute() {
        String token = issueToken("alice", List.of("ROLE_USER"));
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();
        GatewayFilterChain chain = exchange -> {
            forwardedExchange.set(exchange);
            return Mono.empty();
        };
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/accounts/123")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header(HttpHeadersExt.AUTHENTICATED_USER, "mallory")
                        .header(HttpHeadersExt.AUTHENTICATED_ROLES, "ROLE_ADMIN")
                        .header(HttpHeadersExt.GATEWAY_INTERNAL_AUTH, "bad-secret")
                        .build()
        );

        authGlobalFilter.filter(exchange, chain).block();

        assertThat(forwardedExchange.get()).isNotNull();
        assertThat(forwardedExchange.get().getRequest().getHeaders().get(HttpHeadersExt.AUTHENTICATED_USER))
                .containsExactly("alice");
        assertThat(forwardedExchange.get().getRequest().getHeaders().get(HttpHeadersExt.AUTHENTICATED_ROLES))
                .containsExactly("ROLE_USER");
        assertThat(forwardedExchange.get().getRequest().getHeaders().get(HttpHeadersExt.GATEWAY_INTERNAL_AUTH))
                .containsExactly(INTERNAL_GATEWAY_SECRET);
    }

    @Test
    void shouldStripSpoofedInternalHeadersFromPublicRoute() {
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();
        GatewayFilterChain chain = exchange -> {
            forwardedExchange.set(exchange);
            return Mono.empty();
        };
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/auth/login")
                        .header(HttpHeadersExt.AUTHENTICATED_USER, "mallory")
                        .header(HttpHeadersExt.AUTHENTICATED_ROLES, "ROLE_ADMIN")
                        .header(HttpHeadersExt.GATEWAY_INTERNAL_AUTH, "bad-secret")
                        .build()
        );

        authGlobalFilter.filter(exchange, chain).block();

        assertThat(forwardedExchange.get()).isNotNull();
        assertThat(forwardedExchange.get().getRequest().getHeaders().containsKey(HttpHeadersExt.AUTHENTICATED_USER)).isFalse();
        assertThat(forwardedExchange.get().getRequest().getHeaders().containsKey(HttpHeadersExt.AUTHENTICATED_ROLES)).isFalse();
        assertThat(forwardedExchange.get().getRequest().getHeaders().containsKey(HttpHeadersExt.GATEWAY_INTERNAL_AUTH)).isFalse();
    }

    private String issueToken(String username, List<String> roles) {
        SecretKey secretKey = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .issuer(ISSUER)
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(now.plusSeconds(3600)))
                .claim("roles", roles)
                .signWith(secretKey)
                .compact();
    }
}
