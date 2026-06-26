package com.example.banking.gateway;

import com.example.banking.common.HttpHeadersExt;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.cloud.gateway.discovery.locator.enabled=false",
                "spring.cloud.discovery.enabled=false",
                "eureka.client.enabled=false",
                "spring.cloud.config.enabled=false",
                "banking.gateway.rate-limit.enabled=false",
                "JWT_SECRET=change-me-please-change-me-please",
                "JWT_ISSUER=banking-identity-service",
                "GATEWAY_INTERNAL_SECRET=change-me-internal-gateway-secret"
        }
)
@AutoConfigureWebTestClient
class GatewayRoutingIntegrationTest {
    private static final String JWT_SECRET = "change-me-please-change-me-please";
    private static final String JWT_ISSUER = "banking-identity-service";
    private static final String INTERNAL_GATEWAY_SECRET = "change-me-internal-gateway-secret";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static HttpServer accountBackend;
    private static HttpServer identityBackend;
    private static volatile Map<String, Object> lastAccountRequest;
    private static volatile Map<String, Object> lastIdentityRequest;

    @Autowired
    private WebTestClient webTestClient;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        startBackendsIfNeeded();
        registry.add("banking.gateway.routes.account-uri", () -> "http://localhost:" + accountBackend.getAddress().getPort());
        registry.add("banking.gateway.routes.identity-uri", () -> "http://localhost:" + identityBackend.getAddress().getPort());
        registry.add("banking.gateway.routes.transaction-uri", () -> "http://localhost:" + accountBackend.getAddress().getPort());
        registry.add("banking.gateway.routes.notification-uri", () -> "http://localhost:" + accountBackend.getAddress().getPort());
    }

    @BeforeEach
    void resetCapturedRequests() {
        lastAccountRequest = null;
        lastIdentityRequest = null;
    }

    @AfterAll
    static void stopBackends() {
        if (accountBackend != null) {
            accountBackend.stop(0);
        }
        if (identityBackend != null) {
            identityBackend.stop(0);
        }
    }

    @Test
    void shouldForwardTrustedAuthHeadersToProtectedAccountRoute() {
        String token = issueToken("alice", List.of("ROLE_USER", "ROLE_ADMIN"));

        webTestClient.get()
                .uri("/api/v1/accounts/42")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeadersExt.AUTHENTICATED_USER, "mallory")
                .header(HttpHeadersExt.AUTHENTICATED_ROLES, "ROLE_HACKER")
                .header(HttpHeadersExt.GATEWAY_INTERNAL_AUTH, "bad-secret")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.path").isEqualTo("/api/v1/accounts/42");

        assertThat(lastAccountRequest).isNotNull();
        assertThat(lastAccountRequest.get("authenticatedUser")).isEqualTo("alice");
        assertThat(lastAccountRequest.get("authenticatedRoles")).isEqualTo("ROLE_USER,ROLE_ADMIN");
        assertThat(lastAccountRequest.get("gatewayInternalAuth")).isEqualTo(INTERNAL_GATEWAY_SECRET);
        assertThat(lastAccountRequest.get("authorization")).isEqualTo("Bearer " + token);
    }

    @Test
    void shouldStripInternalAuthHeadersFromPublicIdentityRoute() {
        webTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"username\":\"user\",\"password\":\"password\"}")
                .header(HttpHeadersExt.AUTHENTICATED_USER, "mallory")
                .header(HttpHeadersExt.AUTHENTICATED_ROLES, "ROLE_HACKER")
                .header(HttpHeadersExt.GATEWAY_INTERNAL_AUTH, "bad-secret")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.path").isEqualTo("/api/v1/auth/login");

        assertThat(lastIdentityRequest).isNotNull();
        assertThat(lastIdentityRequest.get("authenticatedUser")).isNull();
        assertThat(lastIdentityRequest.get("authenticatedRoles")).isNull();
        assertThat(lastIdentityRequest.get("gatewayInternalAuth")).isNull();
    }

    @Test
    void shouldRejectProtectedRouteWithoutBearerTokenBeforeRouting() {
        webTestClient.get()
                .uri("/api/v1/accounts/42")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("MISSING_BEARER_TOKEN");

        assertThat(lastAccountRequest).isNull();
    }

    private static synchronized void startBackendsIfNeeded() {
        if (accountBackend != null && identityBackend != null) {
            return;
        }

        try {
            accountBackend = HttpServer.create(new InetSocketAddress(0), 0);
            accountBackend.createContext("/", exchange -> {
                lastAccountRequest = captureRequest(exchange);
                writeJson(exchange, lastAccountRequest);
            });
            accountBackend.start();

            identityBackend = HttpServer.create(new InetSocketAddress(0), 0);
            identityBackend.createContext("/", exchange -> {
                lastIdentityRequest = captureRequest(exchange);
                writeJson(exchange, lastIdentityRequest);
            });
            identityBackend.start();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to start gateway integration test backends", ex);
        }
    }

    private static Map<String, Object> captureRequest(HttpExchange exchange) throws IOException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("method", exchange.getRequestMethod());
        payload.put("path", exchange.getRequestURI().getPath());
        payload.put("authenticatedUser", exchange.getRequestHeaders().getFirst(HttpHeadersExt.AUTHENTICATED_USER));
        payload.put("authenticatedRoles", exchange.getRequestHeaders().getFirst(HttpHeadersExt.AUTHENTICATED_ROLES));
        payload.put("gatewayInternalAuth", exchange.getRequestHeaders().getFirst(HttpHeadersExt.GATEWAY_INTERNAL_AUTH));
        payload.put("authorization", exchange.getRequestHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        payload.put("correlationId", exchange.getRequestHeaders().getFirst(HttpHeadersExt.CORRELATION_ID));
        payload.put("body", new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        return payload;
    }

    private static void writeJson(HttpExchange exchange, Map<String, Object> payload) throws IOException {
        byte[] body = OBJECT_MAPPER.writeValueAsBytes(payload);
        exchange.getResponseHeaders().set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    private static String issueToken(String username, List<String> roles) {
        SecretKey secretKey = Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .issuer(JWT_ISSUER)
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(now.plusSeconds(3600)))
                .claim("roles", roles)
                .signWith(secretKey)
                .compact();
    }
}
