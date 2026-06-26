package com.example.banking.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Models persisted customer state and declares the JPA mapping used by the database layer.
 */

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(length = 320)
    private String email;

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
    * Retrieves full name and returns the result in the format expected by the caller.
    */

    public String getFullName() {
        return fullName;
    }

    /**
    * Stores full name on the current object so later processing can use it.
    */

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
    * Retrieves email and returns the result in the format expected by the caller.
    */

    public String getEmail() {
        return email;
    }

    /**
    * Stores email on the current object so later processing can use it.
    */

    public void setEmail(String email) {
        this.email = email;
    }
}

