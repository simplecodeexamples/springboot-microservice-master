package com.example.banking.gateway.security;

import java.util.List;

/**
 * Represents immutable gateway jwt principal data used by this module.
 */

public record GatewayJwtPrincipal(String username, List<String> roles) {
}
