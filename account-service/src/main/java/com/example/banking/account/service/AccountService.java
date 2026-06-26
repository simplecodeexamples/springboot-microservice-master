package com.example.banking.account.service;

import com.example.banking.account.dto.AccountDetailsDto;
import com.example.banking.account.dto.AccountDto;
import com.example.banking.account.dto.BalanceUpdateRequest;
import com.example.banking.account.dto.CreateAccountRequest;
import com.example.banking.account.entity.Account;
import com.example.banking.account.entity.Branch;
import com.example.banking.account.entity.Customer;
import com.example.banking.account.exception.AccountNotFoundException;
import com.example.banking.account.repository.AccountRepository;
import com.example.banking.common.AuthenticatedRequestContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Contains the main business workflow for account operations and coordinates persistence, messaging, and validation steps.
 */

@Service
public class AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
    * Retrieves account by id and returns the result in the format expected by the caller.
    */

    @Transactional(readOnly = true)
    public AccountDto getAccountById(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
        return toDto(account);
    }

    /**
    * Retrieves account details by id and returns the result in the format expected by the caller.
    */

    @Transactional(readOnly = true)
    public AccountDetailsDto getAccountDetailsById(Long id) {
        Account account = accountRepository.findDetailedById(id).orElseThrow(() -> new AccountNotFoundException(id));
        return toDetailsDto(account);
    }

    /**
    * Retrieves accounts by customer id and returns the result in the format expected by the caller.
    */

    @Transactional(readOnly = true)
    public List<AccountDto> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId).stream().map(this::toDto).toList();
    }

    /**
    * Retrieves accounts by status and returns the result in the format expected by the caller.
    */

    @Transactional(readOnly = true)
    public Page<AccountDto> getAccountsByStatus(String status, Pageable pageable) {
        return accountRepository.findByStatus(status, pageable).map(this::toDto);
    }

    /**
    * Retrieves account details by status and returns the result in the format expected by the caller.
    */

    @Transactional(readOnly = true)
    public Page<AccountDetailsDto> getAccountDetailsByStatus(String status, Pageable pageable) {
        return accountRepository.findDetailedByStatus(status, pageable).map(this::toDetailsDto);
    }

    /**
    * Retrieves high value accounts and returns the result in the format expected by the caller.
    */

    @Transactional(readOnly = true)
    public Page<AccountDto> getHighValueAccounts(String branchCode, BigDecimal minBalance, Pageable pageable) {
        return accountRepository.findHighValueAccounts(branchCode, minBalance, pageable).map(this::toDto);
    }

    /**
    * Searches for by customer name using the supplied criteria and returns the matching results.
    */

    @Transactional(readOnly = true)
    public Page<AccountDto> searchByCustomerName(String name, Pageable pageable) {
        return accountRepository.searchByCustomerName(name, pageable).map(this::toDto);
    }

    /**
    * Creates account by validating inputs and coordinating the required downstream operations.
    */

    @Transactional
    public AccountDto createAccount(CreateAccountRequest request) {
        String actor = AuthenticatedRequestContextHolder.getOrAnonymous().username();
        log.info("account_create actor={} customerId={} branchId={}", actor, request.customerId(), request.branchId());

        Account account = new Account();
        account.setCustomerId(request.customerId());
        account.setBranchId(request.branchId());
        account.setBalance(request.initialBalance());
        account.setStatus("ACTIVE");
        account.setCreatedAt(Instant.now());
        return toDto(accountRepository.save(account));
    }

    /**
    * Applies balance delta so the related aggregate is updated in a controlled way.
    */

    @Transactional
    public AccountDto applyBalanceDelta(Long accountId, BalanceUpdateRequest request) {
        String actor = AuthenticatedRequestContextHolder.getOrAnonymous().username();
        log.info("account_balance_update actor={} accountId={} delta={}", actor, accountId, request.delta());

        Account account = accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
        account.setBalance(account.getBalance().add(request.delta()));
        return toDto(account);
    }

    /**
    * Applies balance delta with pessimistic lock so the related aggregate is updated in a controlled way.
    */

    @Transactional
    public AccountDto applyBalanceDeltaWithPessimisticLock(Long accountId, BalanceUpdateRequest request) {
        String actor = AuthenticatedRequestContextHolder.getOrAnonymous().username();
        log.info("account_balance_pessimistic_update actor={} accountId={} delta={}", actor, accountId, request.delta());

        Account account = accountRepository.findByIdForUpdate(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
        account.setBalance(account.getBalance().add(request.delta()));
        return toDto(account);
    }

    private AccountDto toDto(Account account) {
        return new AccountDto(
                account.getId(),
                account.getCustomerId(),
                account.getBranchId(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getVersion()
        );
    }

    private AccountDetailsDto toDetailsDto(Account account) {
        Customer customer = account.getCustomer();
        Branch branch = account.getBranch();
        return new AccountDetailsDto(
                account.getId(),
                account.getCustomerId(),
                customer != null ? customer.getFullName() : null,
                customer != null ? customer.getEmail() : null,
                account.getBranchId(),
                branch != null ? branch.getCode() : null,
                branch != null ? branch.getName() : null,
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getVersion()
        );
    }
}
