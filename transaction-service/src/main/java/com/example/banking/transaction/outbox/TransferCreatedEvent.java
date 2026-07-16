package com.example.banking.transaction.outbox;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferCreatedEvent(
        Long transferId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        Instant createdAt
) {
}

