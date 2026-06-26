package com.example.banking.notification.config;

import com.example.banking.common.AuthenticatedRequestContext;
import com.example.banking.common.AuthenticatedRequestContextHolder;
import com.example.banking.common.HttpHeadersExt;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdFilterTest {
    private static final String INTERNAL_GATEWAY_SECRET = "change-me-internal-gateway-secret";

    @Test
    void shouldTrimAndDeduplicateRolesFromGatewayHeaders() throws Exception {
        CorrelationIdFilter filter = new CorrelationIdFilter(INTERNAL_GATEWAY_SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader(HttpHeadersExt.AUTHENTICATED_USER, "bob");
        request.addHeader(HttpHeadersExt.AUTHENTICATED_ROLES, "ROLE_USER, ROLE_USER, ROLE_ADMIN, ");
        request.addHeader(HttpHeadersExt.GATEWAY_INTERNAL_AUTH, INTERNAL_GATEWAY_SECRET);

        AtomicReference<AuthenticatedRequestContext> contextRef = new AtomicReference<>();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                contextRef.set(AuthenticatedRequestContextHolder.getOrAnonymous())
        );

        assertThat(response.getHeader(HttpHeadersExt.CORRELATION_ID)).isNotBlank();
        assertThat(contextRef.get()).isEqualTo(new AuthenticatedRequestContext("bob", List.of("ROLE_USER", "ROLE_ADMIN")));
        assertThat(AuthenticatedRequestContextHolder.get()).isEmpty();
    }

    @Test
    void shouldRejectUnexpectedTrustedGatewayHeaderWithoutAuthenticatedUserHeaders() throws Exception {
        CorrelationIdFilter filter = new CorrelationIdFilter(INTERNAL_GATEWAY_SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader(HttpHeadersExt.GATEWAY_INTERNAL_AUTH, INTERNAL_GATEWAY_SECRET);

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            throw new AssertionError("Filter chain should not be invoked for malformed trusted gateway headers");
        });

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("UNEXPECTED_INTERNAL_TRUST_HEADER");
        assertThat(AuthenticatedRequestContextHolder.get()).isEmpty();
    }
}
