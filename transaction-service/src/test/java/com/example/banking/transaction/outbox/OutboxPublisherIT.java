package com.example.banking.transaction.outbox;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"transactions"})
@TestPropertySource(properties = {
        "banking.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "banking.kafka.topic.transfers=transactions",
        "banking.outbox.poll-delay-ms=60000"
})
class OutboxPublisherIT {
    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private OutboxPublisher outboxPublisher;

    private Consumer<String, String> consumer;

    @AfterEach
    void tearDown() {
        if (consumer != null) {
            consumer.close();
        }
        outboxEventRepository.deleteAll();
    }

    @Test
    void publishesUnprocessedOutboxEventAndMarksProcessed() {
        OutboxEvent event = new OutboxEvent();
        event.setAggregateType("Transfer");
        event.setAggregateId("123");
        event.setEventType("TransferCreated");
        event.setPayload("{\"transferId\":123}");
        event.setCreatedAt(Instant.now());
        outboxEventRepository.save(event);

        consumer = newConsumer();
        consumer.subscribe(List.of("transactions"));

        outboxPublisher.publishBatch();

        ConsumerRecord<String, String> record = pollSingleRecord();
        assertThat(record.key()).isEqualTo("123");
        assertThat(record.value()).isEqualTo("{\"transferId\":123}");

        List<OutboxEvent> remaining = outboxEventRepository.findUnprocessed(PageRequest.of(0, 10));
        assertThat(remaining).isEmpty();
    }

    private Consumer<String, String> newConsumer() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, embeddedKafkaBroker.getBrokersAsString());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "outboxPublisherIT");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        return new KafkaConsumer<>(props);
    }

    private ConsumerRecord<String, String> pollSingleRecord() {
        for (int i = 0; i < 50; i++) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(200));
            if (!records.isEmpty()) {
                return records.iterator().next();
            }
        }
        throw new AssertionError("Expected a Kafka record on topic transactions");
    }
}
