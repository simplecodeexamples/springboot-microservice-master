package com.example.banking.notification.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Supports the Kafka event flow by modeling or processing transfer events listener responsibilities.
 */

@Component
public class TransferEventsListener {
    private final TransferEventStore transferEventStore;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public TransferEventsListener(TransferEventStore transferEventStore) {
        this.transferEventStore = transferEventStore;
    }

    /**
    * Handles on message as part of the transfer events listener workflow.
    */

    @KafkaListener(topics = "${banking.kafka.topic.transfers}")
    public void onMessage(ConsumerRecord<String, String> record) {
        transferEventStore.add(new ReceivedTransferEvent(record.key(), record.value(), Instant.now()));
    }
}
