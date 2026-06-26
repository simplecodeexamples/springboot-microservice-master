package com.example.banking.gateway.filter;

import com.example.banking.common.HttpHeadersExt;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitingGlobalFilterTest {

    @Test
    void shouldReturnTooManyRequestsWhenWindowLimitIsExceeded() {
        RateLimitingGlobalFilter filter = new RateLimitingGlobalFilter(
                true,
                1,
                60,
                new GatewayErrorResponseWriter()
        );
        AtomicInteger invocationCount = new AtomicInteger();
        GatewayFilterChain chain = exchange -> {
            invocationCount.incrementAndGet();
            return Mono.empty();
        };

        MockServerWebExchange firstExchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/accounts/123")
                        .header(HttpHeadersExt.AUTHENTICATED_USER, "alice")
                        .build()
        );
        filter.filter(firstExchange, chain).block();

        MockServerWebExchange secondExchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/accounts/123")
                        .header(HttpHeadersExt.AUTHENTICATED_USER, "alice")
                        .build()
        );
        filter.filter(secondExchange, chain).block();

        assertThat(invocationCount.get()).isEqualTo(1);
        assertThat(firstExchange.getResponse().getHeaders().getFirst("X-Rate-Limit-Limit")).isEqualTo("1");
        assertThat(secondExchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(secondExchange.getResponse().getBodyAsString().block()).contains("RATE_LIMIT_EXCEEDED");
    }
}
