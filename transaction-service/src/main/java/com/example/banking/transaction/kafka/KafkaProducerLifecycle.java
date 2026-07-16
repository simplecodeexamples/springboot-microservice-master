package com.example.banking.transaction.kafka;

import jakarta.annotation.PreDestroy;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.springframework.stereotype.Component;

@Component
public class KafkaProducerLifecycle {
    private final KafkaProducer<String, String> producer;

    public KafkaProducerLifecycle(KafkaProducer<String, String> producer) {
        this.producer = producer;
    }

    @PreDestroy
    void closeProducer() {
        producer.close();
    }
}
