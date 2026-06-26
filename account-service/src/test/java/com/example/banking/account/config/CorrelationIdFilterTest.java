package com.example.banking.account.config;

import com.example.banking.common.AuthenticatedRequestContext;
import com.example.banking.common.AuthenticatedRequestContextHolder;
import com.example.banking.common.HttpHeadersExt;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdFilterTest {
    private static final String INTERNAL_GATEWAY_SECRET = "change-me-internal-gateway-secret";

    @Test
    void shouldPopulateAuthenticatedRequestContextAndMdcFromGatewayHeaders() throws Exception {
        CorrelationIdFilter filter = new CorrelationIdFilter(INTERNAL_GATEWAY_SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader(HttpHeadersExt.CORRELATION_ID, "corr-123");
        request.addHeader(HttpHeadersExt.AUTHENTICATED_USER, "alice");
        request.addHeader(HttpHeadersExt.AUTHENTICATED_ROLES, "ROLE_USER,ROLE_ADMIN");
        request.addHeader(HttpHeadersExt.GATEWAY_INTERNAL_AUTH, INTERNAL_GATEWAY_SECRET);

        AtomicReference<AuthenticatedRequestContext> contextRef = new AtomicReference<>();
        AtomicReference<Object> requestAttributeRef = new AtomicReference<>();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            contextRef.set(AuthenticatedRequestContextHolder.getOrAnonymous());
            requestAttributeRef.set(((MockHttpServletRequest) servletRequest)
                    .getAttribute(AuthenticatedRequestContext.REQUEST_ATTRIBUTE));

            assertThat(MDC.get("correlationId")).isEqualTo("corr-123");
            assertThat(MDC.get("authenticatedUser")).isEqualTo("alice");
            assertThat(MDC.get("authenticatedRoles")).isEqualTo("ROLE_USER,ROLE_ADMIN");
        });

        assertThat(response.getHeader(HttpHeadersExt.CORRELATION_ID)).isEqualTo("corr-123");
        assertThat(contextRef.get()).isEqualTo(new AuthenticatedRequestContext("alice", java.util.List.of("ROLE_USER", "ROLE_ADMIN")));
        assertThat(requestAttributeRef.get()).isEqualTo(new AuthenticatedRequestContext("alice", java.util.List.of("ROLE_USER", "ROLE_ADMIN")));
        assertThat(AuthenticatedRequestContextHolder.get()).isEmpty();
        assertThat(MDC.get("correlationId")).isNull();
        assertThat(MDC.get("authenticatedUser")).isNull();
        assertThat(MDC.get("authenticatedRoles")).isNull();
    }
}
