package com.example.banking.identity.jwt;

import java.util.List;

/**
 * Supports JWT-based authentication by handling principal responsibilities inside the identity flow.
 */

public record JwtPrincipal(String username, List<String> roles) {
}

