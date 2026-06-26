package com.example.banking.account.repository;

import com.example.banking.account.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Defines persistence access patterns for branch so the service layer can query and update stored data cleanly.
 */

public interface BranchRepository extends JpaRepository<Branch, Long> {
    Optional<Branch> findByCode(String code);
}

