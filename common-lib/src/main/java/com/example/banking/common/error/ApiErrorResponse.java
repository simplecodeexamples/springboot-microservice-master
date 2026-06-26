package com.example.banking.common.error;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        String code,
        String message,
        String correlationId,
        Instant timestamp,
        List<FieldViolation> fieldViolations
) {
    public record FieldViolation(String field, String message) {
    }
}

