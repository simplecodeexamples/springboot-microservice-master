package com.example.banking.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferDto(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        String status,
        Instant createdAt
) {
}

