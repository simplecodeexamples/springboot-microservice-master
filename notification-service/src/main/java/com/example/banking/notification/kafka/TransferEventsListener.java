package com.example.banking.notification.kafka;

import com.example.banking.notification.config.KafkaConsumerConfig;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class TransferEventsListener {
    private static final Logger log = LoggerFactory.getLogger(TransferEventsListener.class);

    private final KafkaConsumerConfig kafkaConsumerConfig;
    private final TransferEventStore transferEventStore;
    private final String topic;
    private final boolean consumerEnabled;

    private Consumer<String, String> consumer;
    private Thread pollThread;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public TransferEventsListener(
            KafkaConsumerConfig kafkaConsumerConfig,
            TransferEventStore transferEventStore,
            @Value("${banking.kafka.topic.transfers}") String topic,
            @Value("${banking.kafka.consumer.enabled:true}") boolean consumerEnabled
    ) {
        this.kafkaConsumerConfig = kafkaConsumerConfig;
        this.transferEventStore = transferEventStore;
        this.topic = topic;
        this.consumerEnabled = consumerEnabled;
    }

    @PostConstruct
    void start() {
        if (!consumerEnabled) {
            log.info("Kafka transfer consumer disabled by configuration");
            return;
        }
        consumer = new KafkaConsumer<>(kafkaConsumerConfig.consumerProperties(), new StringDeserializer(), new StringDeserializer());
        consumer.subscribe(List.of(topic));
        running.set(true);
        pollThread = Thread.ofVirtual().name("transfer-events-consumer").start(this::pollLoop);
    }

    private void pollLoop() {
        try {
            while (running.get()) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
                for (ConsumerRecord<String, String> record : records) {
                    processRecord(record);
                }
                if (!records.isEmpty()) {
                    consumer.commitSync();
                }
            }
        } catch (WakeupException e) {
            if (running.get()) {
                log.warn("Kafka consumer wakeup during shutdown", e);
            }
        } catch (Exception e) {
            log.error("Kafka poll loop failed", e);
        } finally {
            if (consumer != null) {
                consumer.close();
            }
        }
    }

    private void processRecord(ConsumerRecord<String, String> record) {
        try {
            transferEventStore.add(new ReceivedTransferEvent(record.key(), record.value(), Instant.now(), false, null));
        } catch (Exception e) {
            log.error("Failed to process transfer event key={}", record.key(), e);
            transferEventStore.add(new ReceivedTransferEvent(record.key(), record.value(), Instant.now(), true, e.getMessage()));
        }
    }

    @PreDestroy
    void stop() {
        running.set(false);
        if (consumer != null) {
            consumer.wakeup();
        }
        if (pollThread != null) {
            try {
                pollThread.join(Duration.ofSeconds(5));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
