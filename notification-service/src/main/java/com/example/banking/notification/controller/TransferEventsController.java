package com.example.banking.notification.controller;

import com.example.banking.notification.kafka.ReceivedTransferEvent;
import com.example.banking.notification.kafka.TransferEventStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications/events")
@Tag(name = "Transfer Events", description = "Kafka transfer events consumed by notification-service")
public class TransferEventsController {
    private final TransferEventStore transferEventStore;

    public TransferEventsController(TransferEventStore transferEventStore) {
        this.transferEventStore = transferEventStore;
    }

    @GetMapping
    @Operation(summary = "List consumed transfer events", description = "In-memory store of events received from Kafka.")
    @ApiResponse(responseCode = "200", description = "Events returned")
    public ResponseEntity<List<ReceivedTransferEvent>> list() {
        return ResponseEntity.ok(transferEventStore.snapshot());
    }
}
