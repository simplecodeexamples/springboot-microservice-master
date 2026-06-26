package com.example.banking.identity.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

/**
 * Contains the main business workflow for jwt operations and coordinates persistence, messaging, and validation steps.
 */

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final String issuer;
    private final long ttlSeconds;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public JwtService(
            @Value("${banking.jwt.secret}") String secret,
            @Value("${banking.jwt.issuer}") String issuer,
            @Value("${banking.jwt.ttl-seconds}") long ttlSeconds
    ) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT secret is required (set JWT_SECRET)");
        }
        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException("JWT secret must be at least 32 bytes for HS256");
        }
        this.secretKey = Keys.hmacShaKeyFor(secretBytes);
        this.issuer = issuer;
        this.ttlSeconds = ttlSeconds;
    }

    /**
    * Builds and returns a signed token that encodes the authenticated user identity and roles.
    */

    public String issueToken(String username, List<String> roles) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .issuer(issuer)
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(now.plusSeconds(ttlSeconds)))
                .claim("roles", roles)
                .signWith(secretKey)
                .compact();
    }

    /**
    * Parses the supplied value into the structured domain representation used by the application.
    */

    public JwtPrincipal parse(String token) {
        var claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Object roles = claims.get("roles");
        List<String> roleList = roles instanceof List<?> list
                ? list.stream().map(Object::toString).toList()
                : List.of();

        return new JwtPrincipal(claims.getSubject(), roleList);
    }
}

