package com.example.banking.transaction.config;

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
    void shouldGenerateCorrelationIdAndKeepAnonymousContextWhenGatewayHeadersAreMissing() throws Exception {
        CorrelationIdFilter filter = new CorrelationIdFilter(INTERNAL_GATEWAY_SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicReference<AuthenticatedRequestContext> contextRef = new AtomicReference<>();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            contextRef.set(AuthenticatedRequestContextHolder.getOrAnonymous());
            assertThat(MDC.get("authenticatedUser")).isNull();
            assertThat(MDC.get("authenticatedRoles")).isNull();
            assertThat(MDC.get("correlationId")).isNotBlank();
        });

        assertThat(response.getHeader(HttpHeadersExt.CORRELATION_ID)).isNotBlank();
        assertThat(contextRef.get()).isEqualTo(AuthenticatedRequestContext.anonymous());
        assertThat(AuthenticatedRequestContextHolder.get()).isEmpty();
        assertThat(MDC.get("correlationId")).isNull();
    }

    @Test
    void shouldRejectSpoofedAuthenticatedHeadersWithoutTrustedGatewaySecret() throws Exception {
        CorrelationIdFilter filter = new CorrelationIdFilter(INTERNAL_GATEWAY_SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader(HttpHeadersExt.AUTHENTICATED_USER, "mallory");
        request.addHeader(HttpHeadersExt.AUTHENTICATED_ROLES, "ROLE_ADMIN");

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            throw new AssertionError("Filter chain should not be invoked for spoofed internal auth headers");
        });

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("UNTRUSTED_INTERNAL_AUTH_HEADERS");
        assertThat(AuthenticatedRequestContextHolder.get()).isEmpty();
    }
}
