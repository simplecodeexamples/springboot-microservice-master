package com.example.banking.notification.controller;

import com.example.banking.notification.kafka.ReceivedTransferEvent;
import com.example.banking.notification.kafka.TransferEventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes REST endpoints for transfer events operations and translates HTTP calls into service or repository interactions.
 */

@RestController
@RequestMapping("/api/v1/notifications/events")
public class TransferEventsController {
    private final TransferEventStore transferEventStore;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public TransferEventsController(TransferEventStore transferEventStore) {
        this.transferEventStore = transferEventStore;
    }

    /**
    * Lists the available data so callers can inspect the current state.
    */

    @GetMapping
    public ResponseEntity<List<ReceivedTransferEvent>> list() {
        return ResponseEntity.ok(transferEventStore.snapshot());
    }
}

