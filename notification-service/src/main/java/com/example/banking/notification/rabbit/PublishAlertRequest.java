package com.example.banking.notification.rabbit;

import jakarta.validation.constraints.NotBlank;

/**
* Publishes the message to the configured broker so downstream consumers can react asynchronously.
*/

public record PublishAlertRequest(
        @NotBlank String type,
        @NotBlank String message
) {
}

