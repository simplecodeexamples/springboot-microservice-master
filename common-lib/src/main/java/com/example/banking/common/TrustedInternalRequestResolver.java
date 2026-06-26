package com.example.banking.common;

/**
 * Evaluates whether internal authentication headers are trustworthy and tells downstream filters whether to accept or reject the request.
 */

public final class TrustedInternalRequestResolver {
    private TrustedInternalRequestResolver() {
    }

    /**
    * Resolves the effective value or strategy needed for the current request processing step.
    */

    public static Resolution resolve(
            String expectedInternalSecret,
            String providedInternalSecret,
            String authenticatedUserHeader,
            String authenticatedRolesHeader
    ) {
        boolean hasInternalSecret = isPresent(providedInternalSecret);
        boolean hasAuthenticatedUser = isPresent(authenticatedUserHeader);
        boolean hasAuthenticatedRoles = isPresent(authenticatedRolesHeader);
        boolean hasAnyAuthenticatedHeaders = hasAuthenticatedUser || hasAuthenticatedRoles;

        if (!hasInternalSecret && !hasAnyAuthenticatedHeaders) {
            return Resolution.accepted(AuthenticatedRequestContext.anonymous());
        }

        if (!hasAnyAuthenticatedHeaders) {
            return Resolution.rejected(
                    "UNEXPECTED_INTERNAL_TRUST_HEADER",
                    "Gateway trust header cannot be used without propagated authenticated user headers"
            );
        }

        if (!hasAuthenticatedUser) {
            return Resolution.rejected(
                    "MALFORMED_INTERNAL_AUTH_HEADERS",
                    "Authenticated user header is required when propagated roles are present"
            );
        }

        if (!isPresent(expectedInternalSecret) || !expectedInternalSecret.equals(providedInternalSecret)) {
            return Resolution.rejected(
                    "UNTRUSTED_INTERNAL_AUTH_HEADERS",
                    "Propagated authenticated headers must originate from the trusted API gateway"
            );
        }

        return Resolution.accepted(AuthenticatedRequestContext.fromHeaders(
                authenticatedUserHeader,
                authenticatedRolesHeader
        ));
    }

    private static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

/**
 * Represents immutable resolution data used by this module.
 */

    /**
    * Handles resolution as part of the resolution workflow.
    */

    public record Resolution(
            AuthenticatedRequestContext context,
            boolean rejected,
            String rejectionCode,
            String rejectionMessage
    ) {
        /**
        * Handles accepted as part of the resolution workflow.
        */

        public static Resolution accepted(AuthenticatedRequestContext context) {
            return new Resolution(context, false, null, null);
        }

        /**
        * Handles rejected as part of the resolution workflow.
        */

        public static Resolution rejected(String rejectionCode, String rejectionMessage) {
            return new Resolution(AuthenticatedRequestContext.anonymous(), true, rejectionCode, rejectionMessage);
        }
    }
}
