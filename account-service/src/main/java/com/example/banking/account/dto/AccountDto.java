package com.example.banking.account.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Carries account data between the API boundary and internal layers without exposing entity classes directly.
 */

public record AccountDto(
        Long id,
        Long customerId,
        Long branchId,
        BigDecimal balance,
        String status,
        Instant createdAt,
        Long version
) {
}
