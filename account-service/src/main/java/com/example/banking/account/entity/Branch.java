package com.example.banking.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Models persisted branch state and declares the JPA mapping used by the database layer.
 */

@Entity
@Table(name = "branches")
public class Branch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20, unique = true)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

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
    * Retrieves code and returns the result in the format expected by the caller.
    */

    public String getCode() {
        return code;
    }

    /**
    * Stores code on the current object so later processing can use it.
    */

    public void setCode(String code) {
        this.code = code;
    }

    /**
    * Retrieves name and returns the result in the format expected by the caller.
    */

    public String getName() {
        return name;
    }

    /**
    * Stores name on the current object so later processing can use it.
    */

    public void setName(String name) {
        this.name = name;
    }
}

