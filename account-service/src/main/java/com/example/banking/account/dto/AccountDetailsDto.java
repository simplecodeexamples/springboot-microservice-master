package com.example.banking.account.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Carries account details data between the API boundary and internal layers without exposing entity classes directly.
 */

public record AccountDetailsDto(
        Long id,
        Long customerId,
        String customerName,
        String customerEmail,
        Long branchId,
        String branchCode,
        String branchName,
        BigDecimal balance,
        String status,
        Instant createdAt,
        Long version
) {
}
