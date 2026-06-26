package com.example.banking.account.dto;

import java.math.BigDecimal;
import java.time.Instant;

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
