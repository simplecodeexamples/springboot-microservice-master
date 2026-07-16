package com.example.banking.transaction.outbox;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Component
public class OutboxPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final KafkaProducer<String, String> kafkaProducer;
    private final String topic;

    public OutboxPublisher(
            OutboxEventRepository outboxEventRepository,
            KafkaProducer<String, String> kafkaProducer,
            @Value("${banking.kafka.topic.transfers}") String topic
    ) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaProducer = kafkaProducer;
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${banking.outbox.poll-delay-ms:1000}")
    @Transactional
    public void publishBatch() {
        List<OutboxEvent> events = outboxEventRepository.findUnprocessed(PageRequest.of(0, 50));
        for (OutboxEvent event : events) {
            if (tryPublish(event)) {
                event.setProcessedAt(Instant.now());
            } else {
                break;
            }
        }
        outboxEventRepository.saveAll(events);
    }

    private boolean tryPublish(OutboxEvent event) {
        try {
            kafkaProducer.send(new ProducerRecord<>(topic, event.getAggregateId(), event.getPayload())).get();
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (ExecutionException e) {
            return false;
        }
    }
}
