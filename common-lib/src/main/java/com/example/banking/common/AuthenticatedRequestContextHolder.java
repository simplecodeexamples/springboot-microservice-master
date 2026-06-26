package com.example.banking.common;

import java.util.Optional;

public final class AuthenticatedRequestContextHolder {
    private static final ThreadLocal<AuthenticatedRequestContext> CONTEXT = new ThreadLocal<>();

    private AuthenticatedRequestContextHolder() {
    }

    public static void set(AuthenticatedRequestContext context) {
        CONTEXT.set(context);
    }

    public static Optional<AuthenticatedRequestContext> get() {
        return Optional.ofNullable(CONTEXT.get());
    }

    public static AuthenticatedRequestContext getOrAnonymous() {
        return get().orElseGet(AuthenticatedRequestContext::anonymous);
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
