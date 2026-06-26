package com.example.banking.transaction.outbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Implements part of the outbox pattern for outbox publisher so database updates and event publication stay reliable.
 */

@Component
public class OutboxPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public OutboxPublisher(
            OutboxEventRepository outboxEventRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${banking.kafka.topic.transfers}") String topic
    ) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /**
    * Publishes the message to the configured broker so downstream consumers can react asynchronously.
    */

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
            kafkaTemplate.send(topic, event.getAggregateId(), event.getPayload()).get();
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (ExecutionException e) {
            return false;
        }
    }
}
