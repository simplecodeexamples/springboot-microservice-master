package com.example.banking.transaction.outbox;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Implements part of the outbox pattern for reliably publishing transfer created event work after database changes.
 */

public record TransferCreatedEvent(
        Long transferId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        Instant createdAt
) {
}

