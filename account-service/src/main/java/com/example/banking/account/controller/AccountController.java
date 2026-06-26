package com.example.banking.account.controller;

import com.example.banking.account.dto.AccountDetailsDto;
import com.example.banking.account.dto.AccountDto;
import com.example.banking.account.dto.BalanceUpdateRequest;
import com.example.banking.account.dto.CreateAccountRequest;
import com.example.banking.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDto> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<AccountDetailsDto> getAccountDetailsById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountDetailsById(id));
    }

    @GetMapping
    public ResponseEntity<List<AccountDto>> getAccountsByCustomerId(@RequestParam("customerId") Long customerId) {
        return ResponseEntity.ok(accountService.getAccountsByCustomerId(customerId));
    }

    @GetMapping("/page")
    public ResponseEntity<Page<AccountDto>> getAccountsByStatus(
            @RequestParam("status") String status,
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.getAccountsByStatus(status, pageable));
    }

    @GetMapping("/details")
    public ResponseEntity<Page<AccountDetailsDto>> getAccountDetailsByStatus(
            @RequestParam("status") String status,
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.getAccountDetailsByStatus(status, pageable));
    }

    @GetMapping("/high-value")
    public ResponseEntity<Page<AccountDto>> getHighValueAccounts(
            @RequestParam("branchCode") String branchCode,
            @RequestParam("minBalance") BigDecimal minBalance,
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.getHighValueAccounts(branchCode, minBalance, pageable));
    }

    @GetMapping("/by-customer-name")
    public ResponseEntity<Page<AccountDto>> searchByCustomerName(@RequestParam("name") String name, Pageable pageable) {
        return ResponseEntity.ok(accountService.searchByCustomerName(name, pageable));
    }

    @PostMapping
    public ResponseEntity<AccountDto> create(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.ok(accountService.createAccount(request));
    }

    @PatchMapping("/{id}/balance")
    public ResponseEntity<AccountDto> applyBalanceDelta(
            @PathVariable Long id,
            @Valid @RequestBody BalanceUpdateRequest request
    ) {
        return ResponseEntity.ok(accountService.applyBalanceDelta(id, request));
    }

    @PatchMapping("/{id}/balance/pessimistic")
    public ResponseEntity<AccountDto> applyBalanceDeltaPessimistic(
            @PathVariable Long id,
            @Valid @RequestBody BalanceUpdateRequest request
    ) {
        return ResponseEntity.ok(accountService.applyBalanceDeltaWithPessimisticLock(id, request));
    }
}
