package com.example.banking.account.locking;

import com.example.banking.account.entity.Account;
import com.example.banking.account.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;

@SpringBootTest
@TestPropertySource(properties = {
        "eureka.client.enabled=false"
})
class OptimisticLockingIT {
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void concurrentUpdatesCauseOptimisticLockConflict() {
        Long accountId = transactionTemplate.execute(status -> {
            Account account = new Account();
            account.setCustomerId(1L);
            account.setBalance(new BigDecimal("100.00"));
            account.setStatus("ACTIVE");
            account.setCreatedAt(Instant.now());
            return accountRepository.saveAndFlush(account).getId();
        });

        Account staleCopy = transactionTemplate.execute(status -> accountRepository.findById(accountId).orElseThrow());

        transactionTemplate.executeWithoutResult(status -> {
            Account fresh = accountRepository.findById(accountId).orElseThrow();
            fresh.setBalance(fresh.getBalance().add(new BigDecimal("1.00")));
            accountRepository.saveAndFlush(fresh);
        });

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
            staleCopy.setBalance(staleCopy.getBalance().add(new BigDecimal("1.00")));
            accountRepository.saveAndFlush(staleCopy);
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void pessimisticWriteLockPreventsConcurrentLockAcquisition() throws Exception {
        Long accountId = transactionTemplate.execute(status -> {
            Account account = new Account();
            account.setCustomerId(1L);
            account.setBalance(new BigDecimal("100.00"));
            account.setStatus("ACTIVE");
            account.setCreatedAt(Instant.now());
            return accountRepository.saveAndFlush(account).getId();
        });

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch lockHeld = new CountDownLatch(1);
        CountDownLatch releaseLock = new CountDownLatch(1);

        try {
            Future<Void> holder = executor.submit(() -> {
                transactionTemplate.executeWithoutResult(status -> {
                    accountRepository.findByIdForUpdate(accountId).orElseThrow();
                    lockHeld.countDown();
                    try {
                        if (!releaseLock.await(5, TimeUnit.SECONDS)) {
                            throw new IllegalStateException("Test lock not released in time");
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException(e);
                    }
                });
                return null;
            });

            if (!lockHeld.await(5, TimeUnit.SECONDS)) {
                fail("Failed to acquire pessimistic lock in time");
            }

            Future<Long> contender = executor.submit(() -> transactionTemplate.execute(status ->
                    accountRepository.findByIdForUpdate(accountId).orElseThrow().getId()
            ));

            try {
                contender.get(200, TimeUnit.MILLISECONDS);
                fail("Expected contender transaction to block or fail while lock is held");
            } catch (TimeoutException expectedBlocked) {
            } catch (ExecutionException e) {
                if (e.getCause() == null) {
                    throw e;
                }
            }

            releaseLock.countDown();

            holder.get(5, TimeUnit.SECONDS);

            try {
                contender.get(5, TimeUnit.SECONDS);
            } catch (ExecutionException ignoredIfFailedFast) {
                transactionTemplate.execute(status ->
                        accountRepository.findByIdForUpdate(accountId).orElseThrow().getId()
                );
            }
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
