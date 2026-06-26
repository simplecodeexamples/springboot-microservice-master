package com.example.banking.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Carries transfer data between the API boundary and internal layers without exposing entity classes directly.
 */

public record TransferDto(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        String status,
        Instant createdAt
) {
}

