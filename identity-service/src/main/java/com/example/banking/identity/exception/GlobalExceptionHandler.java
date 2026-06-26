package com.example.banking.identity.exception;

import com.example.banking.common.HttpHeadersExt;
import com.example.banking.common.error.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.List;

/**
 * Converts exceptions into stable HTTP responses so callers receive predictable error payloads.
 */

@ControllerAdvice
public class GlobalExceptionHandler {
    /**
    * Handles handle bad credentials as part of the global exception handler workflow.
    */

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                new ApiErrorResponse(
                        "BAD_CREDENTIALS",
                        "Invalid username or password",
                        request.getHeader(HttpHeadersExt.CORRELATION_ID),
                        Instant.now(),
                        List.of()
                )
        );
    }

    /**
    * Handles handle validation as part of the global exception handler workflow.
    */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ApiErrorResponse.FieldViolation> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toViolation)
                .toList();

        return ResponseEntity.badRequest().body(
                new ApiErrorResponse(
                        "VALIDATION_ERROR",
                        "Request validation failed",
                        request.getHeader(HttpHeadersExt.CORRELATION_ID),
                        Instant.now(),
                        violations
                )
        );
    }

    private ApiErrorResponse.FieldViolation toViolation(FieldError fieldError) {
        return new ApiErrorResponse.FieldViolation(fieldError.getField(), fieldError.getDefaultMessage());
    }
}

