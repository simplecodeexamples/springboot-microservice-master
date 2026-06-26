package com.example.banking.identity.controller;

import com.example.banking.identity.dto.LoginRequest;
import com.example.banking.identity.dto.LoginResponse;
import com.example.banking.identity.dto.MeResponse;
import com.example.banking.identity.jwt.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes REST endpoints for auth operations and translates HTTP calls into service or repository interactions.
 */

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
    * Authenticates the supplied credentials and returns a token response when the user is valid.
    */

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        List<String> roles = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        String token = jwtService.issueToken(auth.getName(), roles);
        return ResponseEntity.ok(new LoginResponse(token, "Bearer"));
    }

    /**
    * Returns details about the currently authenticated user based on the active security context.
    */

    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        return ResponseEntity.ok(new MeResponse(authentication.getName(), roles));
    }
}

