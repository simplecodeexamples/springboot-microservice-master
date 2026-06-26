package com.example.banking.identity.config;

import com.example.banking.common.HttpHeadersExt;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Applies cross-cutting request behavior such as correlation, authentication, logging, rate limiting, or trust enforcement before business logic runs.
 */

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {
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
        response.setHeader(HttpHeadersExt.CORRELATION_ID, correlationId);
        filterChain.doFilter(request, response);
    }
}

