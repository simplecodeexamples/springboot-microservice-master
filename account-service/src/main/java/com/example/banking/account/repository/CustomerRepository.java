package com.example.banking.account.repository;

import com.example.banking.account.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Defines persistence access patterns for customer so the service layer can query and update stored data cleanly.
 */

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}

