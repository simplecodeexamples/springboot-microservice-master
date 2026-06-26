package com.example.banking.transaction.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Models persisted transfer state and declares the JPA mapping used by the database layer.
 */

@Entity
@Table(name = "transfers")
public class Transfer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "from_account_id", nullable = false)
    private Long fromAccountId;

    @Column(name = "to_account_id", nullable = false)
    private Long toAccountId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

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
    * Retrieves from account id and returns the result in the format expected by the caller.
    */

    public Long getFromAccountId() {
        return fromAccountId;
    }

    /**
    * Stores from account id on the current object so later processing can use it.
    */

    public void setFromAccountId(Long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    /**
    * Retrieves to account id and returns the result in the format expected by the caller.
    */

    public Long getToAccountId() {
        return toAccountId;
    }

    /**
    * Stores to account id on the current object so later processing can use it.
    */

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    /**
    * Retrieves amount and returns the result in the format expected by the caller.
    */

    public BigDecimal getAmount() {
        return amount;
    }

    /**
    * Stores amount on the current object so later processing can use it.
    */

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
    * Retrieves status and returns the result in the format expected by the caller.
    */

    public String getStatus() {
        return status;
    }

    /**
    * Stores status on the current object so later processing can use it.
    */

    public void setStatus(String status) {
        this.status = status;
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
}

