package com.example.banking.account.exception;

import com.example.banking.common.HttpHeadersExt;
import com.example.banking.common.error.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

/**
 * Converts exceptions into stable HTTP responses so callers receive predictable error payloads.
 */

@ControllerAdvice
public class GlobalExceptionHandler {
    /**
    * Handles handle account not found as part of the global exception handler workflow.
    */

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleAccountNotFound(AccountNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ApiErrorResponse(
                        "ACCOUNT_NOT_FOUND",
                        ex.getMessage(),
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

    /**
    * Handles handle response status as part of the global exception handler workflow.
    */

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return ResponseEntity.status(status).body(
                new ApiErrorResponse(
                        "REQUEST_FAILED",
                        ex.getReason(),
                        request.getHeader(HttpHeadersExt.CORRELATION_ID),
                        Instant.now(),
                        List.of()
                )
        );
    }

    /**
    * Handles handle optimistic lock as part of the global exception handler workflow.
    */

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleOptimisticLock(ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new ApiErrorResponse(
                        "OPTIMISTIC_LOCK_CONFLICT",
                        "Concurrent modification detected. Please retry.",
                        request.getHeader(HttpHeadersExt.CORRELATION_ID),
                        Instant.now(),
                        List.of()
                )
        );
    }

    /**
    * Handles handle pessimistic lock as part of the global exception handler workflow.
    */

    @ExceptionHandler({PessimisticLockingFailureException.class, CannotAcquireLockException.class})
    public ResponseEntity<ApiErrorResponse> handlePessimisticLock(Exception ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new ApiErrorResponse(
                        "PESSIMISTIC_LOCK_CONFLICT",
                        "Resource is currently locked. Please retry.",
                        request.getHeader(HttpHeadersExt.CORRELATION_ID),
                        Instant.now(),
                        List.of()
                )
        );
    }

    private ApiErrorResponse.FieldViolation toViolation(FieldError fieldError) {
        return new ApiErrorResponse.FieldViolation(fieldError.getField(), fieldError.getDefaultMessage());
    }
}
