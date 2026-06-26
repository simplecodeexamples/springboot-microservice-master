package com.example.banking.common;

import java.util.Optional;

/**
 * Keeps the authenticated request context in thread-local storage so service-layer code can read caller data without depending on servlet types.
 */

public final class AuthenticatedRequestContextHolder {
    private static final ThreadLocal<AuthenticatedRequestContext> CONTEXT = new ThreadLocal<>();

    private AuthenticatedRequestContextHolder() {
    }

    /**
     * Updates  on the current object so later processing can use the new value.
     */

    public static void set(AuthenticatedRequestContext context) {
        CONTEXT.set(context);
    }

    /**
     * Retrieves  and returns the result in the API or service format expected by the caller.
     */

    public static Optional<AuthenticatedRequestContext> get() {
        return Optional.ofNullable(CONTEXT.get());
    }

    /**
     * Retrieves or anonymous and returns the result in the API or service format expected by the caller.
     */

    public static AuthenticatedRequestContext getOrAnonymous() {
        return get().orElseGet(AuthenticatedRequestContext::anonymous);
    }

    /**
     * Clears stored contextual state so data from one request does not leak into the next one.
     */

    public static void clear() {
        CONTEXT.remove();
    }
}
