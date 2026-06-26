package com.example.banking.identity.dto;

import java.util.List;

/**
 * Carries me response data between the API boundary and internal layers without exposing entity classes directly.
 */

public record MeResponse(
        String username,
        List<String> roles
) {
}

