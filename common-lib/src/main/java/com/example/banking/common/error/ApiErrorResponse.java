package com.example.banking.common.error;

import java.time.Instant;
import java.util.List;

/**
 * Represents immutable api error response data used by this module.
 */

public record ApiErrorResponse(
        String code,
        String message,
        String correlationId,
        Instant timestamp,
        List<FieldViolation> fieldViolations
) {
    /**
    * Handles field violation as part of the api error response workflow.
    */

    public record FieldViolation(String field, String message) {
    }
}

