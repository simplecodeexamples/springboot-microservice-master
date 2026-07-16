package com.example.banking.notification.kafka;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Transfer event received from Kafka")
public record ReceivedTransferEvent(
        @Schema(description = "Kafka message key (transfer id)", example = "1") String key,
        @Schema(description = "JSON payload") String payload,
        @Schema(description = "When the event was received") Instant receivedAt,
        @Schema(description = "True if processing failed", example = "false") boolean processingError,
        @Schema(description = "Error message when processing failed") String errorMessage
) {
}
