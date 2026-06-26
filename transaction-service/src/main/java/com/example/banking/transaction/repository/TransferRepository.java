package com.example.banking.transaction.repository;

import com.example.banking.transaction.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Defines persistence access patterns for transfer so the service layer can query and update stored data cleanly.
 */

public interface TransferRepository extends JpaRepository<Transfer, Long> {
}

