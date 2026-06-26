package com.example.banking.account.repository;

import com.example.banking.account.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Defines persistence access patterns for account so the service layer can query and update stored data cleanly.
 */

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByCustomerId(Long customerId);

    Page<Account> findByStatus(String status, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "branch"})
    @Query("""
            select a from Account a
             where a.status = :status
            """)
    Page<Account> findDetailedByStatus(@Param("status") String status, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "branch"})
    @Query("""
            select a from Account a
             where a.id = :id
            """)
    Optional<Account> findDetailedById(@Param("id") Long id);

    @Query("""
            select a from Account a
              join a.branch b
             where b.code = :branchCode
               and a.balance > :minBalance
            """)
    Page<Account> findHighValueAccounts(
            @Param("branchCode") String branchCode,
            @Param("minBalance") BigDecimal minBalance,
            Pageable pageable
    );

    @Query("""
            select a from Account a
              join a.customer c
             where lower(c.fullName) like lower(concat('%', :name, '%'))
            """)
    Page<Account> searchByCustomerName(@Param("name") String name, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);
}
