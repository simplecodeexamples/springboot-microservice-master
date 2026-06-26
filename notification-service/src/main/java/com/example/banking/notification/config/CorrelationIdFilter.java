package com.example.banking.notification.config;

import com.example.banking.common.AuthenticatedRequestContext;
import com.example.banking.common.AuthenticatedRequestContextHolder;
import com.example.banking.common.HttpHeadersExt;
import com.example.banking.common.TrustedInternalRequestResolver;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Applies cross-cutting request behavior such as correlation, authentication, logging, rate limiting, or trust enforcement before business logic runs.
 */

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {
    private final String internalGatewaySecret;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public CorrelationIdFilter(@Value("${banking.gateway.internal-secret}") String internalGatewaySecret) {
        this.internalGatewaySecret = internalGatewaySecret;
    }

    /**
    * Applies the cross-cutting request logic and decides whether processing should continue or stop with an error response.
    */

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String correlationId = request.getHeader(HttpHeadersExt.CORRELATION_ID);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        TrustedInternalRequestResolver.Resolution resolution = TrustedInternalRequestResolver.resolve(
                internalGatewaySecret,
                request.getHeader(HttpHeadersExt.GATEWAY_INTERNAL_AUTH),
                request.getHeader(HttpHeadersExt.AUTHENTICATED_USER),
                request.getHeader(HttpHeadersExt.AUTHENTICATED_ROLES)
        );
        if (resolution.rejected()) {
            response.setHeader(HttpHeadersExt.CORRELATION_ID, correlationId);
            writeForbidden(response, resolution.rejectionCode(), resolution.rejectionMessage());
            return;
        }
        AuthenticatedRequestContext authenticatedContext = resolution.context();

        request.setAttribute(AuthenticatedRequestContext.REQUEST_ATTRIBUTE, authenticatedContext);
        response.setHeader(HttpHeadersExt.CORRELATION_ID, correlationId);
        MDC.put("correlationId", correlationId);
        if (authenticatedContext.isAuthenticated()) {
            MDC.put("authenticatedUser", authenticatedContext.username());
            MDC.put("authenticatedRoles", authenticatedContext.rolesAsCsv());
        }

        try {
            AuthenticatedRequestContextHolder.set(authenticatedContext);
            filterChain.doFilter(request, response);
        } finally {
            AuthenticatedRequestContextHolder.clear();
            MDC.remove("correlationId");
            MDC.remove("authenticatedUser");
            MDC.remove("authenticatedRoles");
        }
    }

    private void writeForbidden(HttpServletResponse response, String code, String message) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("""
                {"code":"%s","message":"%s"}
                """.formatted(code, escape(message)));
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
