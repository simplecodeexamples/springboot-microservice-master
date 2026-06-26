package com.example.banking.notification.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class TransferEventsListener {
    private final TransferEventStore transferEventStore;

    public TransferEventsListener(TransferEventStore transferEventStore) {
        this.transferEventStore = transferEventStore;
    }

    @KafkaListener(topics = "${banking.kafka.topic.transfers}")
    public void onMessage(ConsumerRecord<String, String> record) {
        transferEventStore.add(new ReceivedTransferEvent(record.key(), record.value(), Instant.now()));
    }
}
