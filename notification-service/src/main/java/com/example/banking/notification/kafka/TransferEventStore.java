package com.example.banking.notification.kafka;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TransferEventStore {
    private final List<ReceivedTransferEvent> events = new ArrayList<>();

    public synchronized void add(ReceivedTransferEvent event) {
        events.add(event);
        if (events.size() > 200) {
            events.subList(0, events.size() - 200).clear();
        }
    }

    public synchronized List<ReceivedTransferEvent> snapshot() {
        return List.copyOf(events);
    }
}

