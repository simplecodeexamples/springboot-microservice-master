package com.example.banking.gateway.security;

import java.util.List;

public record GatewayJwtPrincipal(String username, List<String> roles) {
}
