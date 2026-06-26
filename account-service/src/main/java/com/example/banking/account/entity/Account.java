package com.example.banking.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Models persisted account state and declares the JPA mapping used by the database layer.
 */

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "branch_id")
    private Long branchId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    @Column(nullable = false)
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", insertable = false, updatable = false)
    private Branch branch;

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
    * Retrieves customer id and returns the result in the format expected by the caller.
    */

    public Long getCustomerId() {
        return customerId;
    }

    /**
    * Stores customer id on the current object so later processing can use it.
    */

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    /**
    * Retrieves branch id and returns the result in the format expected by the caller.
    */

    public Long getBranchId() {
        return branchId;
    }

    /**
    * Stores branch id on the current object so later processing can use it.
    */

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    /**
    * Retrieves balance and returns the result in the format expected by the caller.
    */

    public BigDecimal getBalance() {
        return balance;
    }

    /**
    * Stores balance on the current object so later processing can use it.
    */

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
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

    /**
    * Retrieves version and returns the result in the format expected by the caller.
    */

    public Long getVersion() {
        return version;
    }

    /**
    * Stores version on the current object so later processing can use it.
    */

    public void setVersion(Long version) {
        this.version = version;
    }

    /**
    * Retrieves customer and returns the result in the format expected by the caller.
    */

    public Customer getCustomer() {
        return customer;
    }

    /**
    * Stores customer on the current object so later processing can use it.
    */

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    /**
    * Retrieves branch and returns the result in the format expected by the caller.
    */

    public Branch getBranch() {
        return branch;
    }

    /**
    * Stores branch on the current object so later processing can use it.
    */

    public void setBranch(Branch branch) {
        this.branch = branch;
    }
}
