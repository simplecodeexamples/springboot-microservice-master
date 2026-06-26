package com.example.banking.common;

import java.util.Arrays;
import java.util.List;

/**
 * Represents the authenticated caller details propagated from the gateway so downstream services can read a consistent user and role model.
 */

public record AuthenticatedRequestContext(String username, List<String> roles) {
    public static final String REQUEST_ATTRIBUTE = AuthenticatedRequestContext.class.getName();
    private static final String ANONYMOUS_USER = "anonymous";

    public AuthenticatedRequestContext {
        roles = roles == null ? List.of() : List.copyOf(roles);
    }

    /**
    * Handles anonymous as part of the authenticated request context workflow.
    */

    public static AuthenticatedRequestContext anonymous() {
        return new AuthenticatedRequestContext(ANONYMOUS_USER, List.of());
    }

    /**
    * Handles from headers as part of the authenticated request context workflow.
    */

    public static AuthenticatedRequestContext fromHeaders(String usernameHeader, String rolesHeader) {
        if (usernameHeader == null || usernameHeader.isBlank()) {
            return anonymous();
        }

        List<String> parsedRoles = rolesHeader == null || rolesHeader.isBlank()
                ? List.of()
                : Arrays.stream(rolesHeader.split(","))
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .distinct()
                .toList();

        return new AuthenticatedRequestContext(usernameHeader.trim(), parsedRoles);
    }

    /**
    * Handles is authenticated as part of the authenticated request context workflow.
    */

    public boolean isAuthenticated() {
        return !ANONYMOUS_USER.equals(username);
    }

    /**
    * Handles roles as csv as part of the authenticated request context workflow.
    */

    public String rolesAsCsv() {
        return String.join(",", roles);
    }
}
