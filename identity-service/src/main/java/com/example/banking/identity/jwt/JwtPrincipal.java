package com.example.banking.identity.jwt;

import java.util.List;

public record JwtPrincipal(String username, List<String> roles) {
}

