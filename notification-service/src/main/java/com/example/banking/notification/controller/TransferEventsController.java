package com.example.banking.notification.controller;

import com.example.banking.notification.kafka.ReceivedTransferEvent;
import com.example.banking.notification.kafka.TransferEventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications/events")
public class TransferEventsController {
    private final TransferEventStore transferEventStore;

    public TransferEventsController(TransferEventStore transferEventStore) {
        this.transferEventStore = transferEventStore;
    }

    @GetMapping
    public ResponseEntity<List<ReceivedTransferEvent>> list() {
        return ResponseEntity.ok(transferEventStore.snapshot());
    }
}

