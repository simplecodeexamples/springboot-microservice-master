package com.example.banking.transaction.outbox;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"transactions"})
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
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
        embeddedKafkaBroker.consumeFromAnEmbeddedTopic(consumer, "transactions");

        outboxPublisher.publishBatch();

        ConsumerRecord<String, String> record = KafkaTestUtils.getSingleRecord(consumer, "transactions");
        assertThat(record.key()).isEqualTo("123");
        assertThat(record.value()).isEqualTo("{\"transferId\":123}");

        List<OutboxEvent> remaining = outboxEventRepository.findUnprocessed(PageRequest.of(0, 10));
        assertThat(remaining).isEmpty();
    }

    private Consumer<String, String> newConsumer() {
        Map<String, Object> props = KafkaTestUtils.consumerProps("outboxPublisherIT", "false", embeddedKafkaBroker);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), new StringDeserializer()).createConsumer();
    }
}

