package com.example.banking.transaction.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Implements part of the outbox pattern for outbox event so database updates and event publication stay reliable.
 */

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aggregate_type", nullable = false, length = 100)
    private String aggregateType;

    @Column(name = "aggregate_id", nullable = false, length = 100)
    private String aggregateId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    /**
    * Retrieves id and returns the result in the format expected by the caller.
    */

    public Long getId() {
        return id;
    }

    /**
    * Stores id on the current object so later processing can use it.
    */

    public void setId(Long id) {
        this.id = id;
    }

    /**
    * Retrieves aggregate type and returns the result in the format expected by the caller.
    */

    public String getAggregateType() {
        return aggregateType;
    }

    /**
    * Stores aggregate type on the current object so later processing can use it.
    */

    public void setAggregateType(String aggregateType) {
        this.aggregateType = aggregateType;
    }

    /**
    * Retrieves aggregate id and returns the result in the format expected by the caller.
    */

    public String getAggregateId() {
        return aggregateId;
    }

    /**
    * Stores aggregate id on the current object so later processing can use it.
    */

    public void setAggregateId(String aggregateId) {
        this.aggregateId = aggregateId;
    }

    /**
    * Retrieves event type and returns the result in the format expected by the caller.
    */

    public String getEventType() {
        return eventType;
    }

    /**
    * Stores event type on the current object so later processing can use it.
    */

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    /**
    * Retrieves payload and returns the result in the format expected by the caller.
    */

    public String getPayload() {
        return payload;
    }

    /**
    * Stores payload on the current object so later processing can use it.
    */

    public void setPayload(String payload) {
        this.payload = payload;
    }

    /**
    * Retrieves created at and returns the result in the format expected by the caller.
    */

    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
    * Stores created at on the current object so later processing can use it.
    */

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    /**
    * Retrieves processed at and returns the result in the format expected by the caller.
    */

    public Instant getProcessedAt() {
        return processedAt;
    }

    /**
    * Stores processed at on the current object so later processing can use it.
    */

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }
}

