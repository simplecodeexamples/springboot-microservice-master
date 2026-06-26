package com.example.banking.gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class GatewayJwtService {
    private final SecretKey secretKey;
    private final String issuer;

    public GatewayJwtService(
            @Value("${banking.jwt.secret}") String secret,
            @Value("${banking.jwt.issuer}") String issuer
    ) {
        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException("JWT secret must be at least 32 bytes for HS256");
        }
        this.secretKey = Keys.hmacShaKeyFor(secretBytes);
        this.issuer = issuer;
    }

    public GatewayJwtPrincipal parse(String token) {
        var claims = Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Object roles = claims.get("roles");
        List<String> roleList = roles instanceof List<?> list
                ? list.stream().map(Object::toString).toList()
                : List.of();

        return new GatewayJwtPrincipal(claims.getSubject(), roleList);
    }
}
