package com.example.banking.account.service;

import com.example.banking.account.dto.AccountDetailsDto;
import com.example.banking.account.dto.AccountDto;
import com.example.banking.account.dto.AccountSummaryDto;
import com.example.banking.account.dto.BalanceUpdateRequest;
import com.example.banking.account.dto.BranchDto;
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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Service
public class AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final BranchService branchService;
    private final Executor virtualThreadExecutor;

    public AccountService(
            AccountRepository accountRepository,
            BranchService branchService,
            Executor virtualThreadExecutor
    ) {
        this.accountRepository = accountRepository;
        this.branchService = branchService;
        this.virtualThreadExecutor = virtualThreadExecutor;
    }

    @Transactional(readOnly = true)
    public AccountDto getAccountById(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
        return toDto(account);
    }

    @Transactional(readOnly = true)
    public AccountSummaryDto getAccountSummary(Long id) {
        Long branchId = accountRepository.findById(id)
                .map(Account::getBranchId)
                .orElseThrow(() -> new AccountNotFoundException(id));

        CompletableFuture<AccountDto> accountFuture = CompletableFuture.supplyAsync(
                () -> getAccountById(id),
                virtualThreadExecutor
        );
        CompletableFuture<BranchDto> branchFuture = CompletableFuture.supplyAsync(
                () -> branchService.getById(branchId),
                virtualThreadExecutor
        );

        return accountFuture.thenCombine(branchFuture, (account, branch) -> new AccountSummaryDto(
                account.id(),
                account.balance(),
                account.status(),
                branch.code(),
                branch.name()
        )).join();
    }

    @Transactional(readOnly = true)
    public AccountDetailsDto getAccountDetailsById(Long id) {
        Account account = accountRepository.findDetailedById(id).orElseThrow(() -> new AccountNotFoundException(id));
        return toDetailsDto(account);
    }

    @Transactional(readOnly = true)
    public List<AccountDto> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Page<AccountDto> getAccountsByStatus(String status, Pageable pageable) {
        return accountRepository.findByStatus(status, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Page<AccountDetailsDto> getAccountDetailsByStatus(String status, Pageable pageable) {
        return accountRepository.findDetailedByStatus(status, pageable).map(this::toDetailsDto);
    }

    @Transactional(readOnly = true)
    public Page<AccountDto> getHighValueAccounts(String branchCode, BigDecimal minBalance, Pageable pageable) {
        return accountRepository.findHighValueAccounts(branchCode, minBalance, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Page<AccountDto> searchByCustomerName(String name, Pageable pageable) {
        return accountRepository.searchByCustomerName(name, pageable).map(this::toDto);
    }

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

    @Transactional
    public AccountDto applyBalanceDelta(Long accountId, BalanceUpdateRequest request) {
        String actor = AuthenticatedRequestContextHolder.getOrAnonymous().username();
        log.info("account_balance_update actor={} accountId={} delta={}", actor, accountId, request.delta());

        Account account = accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
        account.setBalance(account.getBalance().add(request.delta()));
        return toDto(account);
    }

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
