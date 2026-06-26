package com.example.banking.transaction.outbox;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Defines persistence access patterns for outbox event so the service layer can query and update stored data cleanly.
 */

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    @Query("select e from OutboxEvent e where e.processedAt is null order by e.createdAt asc")
    List<OutboxEvent> findUnprocessed(Pageable pageable);
}

