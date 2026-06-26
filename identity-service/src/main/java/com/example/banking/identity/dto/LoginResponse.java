package com.example.banking.identity.dto;

/**
 * Carries login response data between the API boundary and internal layers without exposing entity classes directly.
 */

public record LoginResponse(
        String accessToken,
        String tokenType
) {
}

