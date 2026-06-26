package com.example.banking.notification.kafka;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Supports the Kafka event flow by modeling or processing transfer event store responsibilities.
 */

@Component
public class TransferEventStore {
    private final List<ReceivedTransferEvent> events = new ArrayList<>();

    /**
    * Handles add as part of the transfer event store workflow.
    */

    public synchronized void add(ReceivedTransferEvent event) {
        events.add(event);
        if (events.size() > 200) {
            events.subList(0, events.size() - 200).clear();
        }
    }

    /**
    * Handles snapshot as part of the transfer event store workflow.
    */

    public synchronized List<ReceivedTransferEvent> snapshot() {
        return List.copyOf(events);
    }
}

