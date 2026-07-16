package com.example.banking.account.controller;

import com.example.banking.account.dto.AccountDetailsDto;
import com.example.banking.account.dto.AccountDto;
import com.example.banking.account.dto.AccountSummaryDto;
import com.example.banking.account.dto.BalanceUpdateRequest;
import com.example.banking.account.dto.CreateAccountRequest;
import com.example.banking.account.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Accounts", description = "Account CRUD, queries, balance updates, and parallel summary")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account by id", description = "Returns a single account by primary key.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account found"),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content)
    })
    public ResponseEntity<AccountDto> getAccountById(
            @Parameter(description = "Account id", example = "1") @PathVariable Long id
    ) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @GetMapping("/{id}/summary")
    @Operation(summary = "Get account summary", description = "Fetches account and branch details in parallel using CompletableFuture.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Summary returned"),
            @ApiResponse(responseCode = "404", description = "Account or branch not found", content = @Content)
    })
    public ResponseEntity<AccountSummaryDto> getAccountSummary(
            @Parameter(description = "Account id", example = "1") @PathVariable Long id
    ) {
        return ResponseEntity.ok(accountService.getAccountSummary(id));
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "Get account with customer and branch details")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Details returned"),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content)
    })
    public ResponseEntity<AccountDetailsDto> getAccountDetailsById(
            @Parameter(description = "Account id", example = "1") @PathVariable Long id
    ) {
        return ResponseEntity.ok(accountService.getAccountDetailsById(id));
    }

    @GetMapping
    @Operation(summary = "List accounts by customer id")
    @ApiResponse(responseCode = "200", description = "Accounts returned")
    public ResponseEntity<List<AccountDto>> getAccountsByCustomerId(
            @Parameter(description = "Customer id", example = "1") @RequestParam("customerId") Long customerId
    ) {
        return ResponseEntity.ok(accountService.getAccountsByCustomerId(customerId));
    }

    @GetMapping("/page")
    @Operation(summary = "Page accounts by status")
    @ApiResponse(responseCode = "200", description = "Page returned")
    public ResponseEntity<Page<AccountDto>> getAccountsByStatus(
            @Parameter(description = "Account status", example = "ACTIVE") @RequestParam("status") String status,
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.getAccountsByStatus(status, pageable));
    }

    @GetMapping("/details")
    @Operation(summary = "Page account details by status")
    @ApiResponse(responseCode = "200", description = "Page returned")
    public ResponseEntity<Page<AccountDetailsDto>> getAccountDetailsByStatus(
            @Parameter(description = "Account status", example = "ACTIVE") @RequestParam("status") String status,
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.getAccountDetailsByStatus(status, pageable));
    }

    @GetMapping("/high-value")
    @Operation(summary = "Find high-value accounts in a branch")
    @ApiResponse(responseCode = "200", description = "Page returned")
    public ResponseEntity<Page<AccountDto>> getHighValueAccounts(
            @Parameter(description = "Branch code", example = "HQ") @RequestParam("branchCode") String branchCode,
            @Parameter(description = "Minimum balance", example = "1000") @RequestParam("minBalance") BigDecimal minBalance,
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.getHighValueAccounts(branchCode, minBalance, pageable));
    }

    @GetMapping("/by-customer-name")
    @Operation(summary = "Search accounts by customer name")
    @ApiResponse(responseCode = "200", description = "Page returned")
    public ResponseEntity<Page<AccountDto>> searchByCustomerName(
            @Parameter(description = "Customer name fragment", example = "alex") @RequestParam("name") String name,
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.searchByCustomerName(name, pageable));
    }

    @PostMapping
    @Operation(summary = "Create account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account created"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content)
    })
    public ResponseEntity<AccountDto> create(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.ok(accountService.createAccount(request));
    }

    @PatchMapping("/{id}/balance")
    @Operation(summary = "Apply balance delta (optimistic locking)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Balance updated"),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Optimistic lock conflict", content = @Content)
    })
    public ResponseEntity<AccountDto> applyBalanceDelta(
            @Parameter(description = "Account id", example = "1") @PathVariable Long id,
            @Valid @RequestBody BalanceUpdateRequest request
    ) {
        return ResponseEntity.ok(accountService.applyBalanceDelta(id, request));
    }

    @PatchMapping("/{id}/balance/pessimistic")
    @Operation(summary = "Apply balance delta (pessimistic locking)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Balance updated"),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content)
    })
    public ResponseEntity<AccountDto> applyBalanceDeltaPessimistic(
            @Parameter(description = "Account id", example = "1") @PathVariable Long id,
            @Valid @RequestBody BalanceUpdateRequest request
    ) {
        return ResponseEntity.ok(accountService.applyBalanceDeltaWithPessimisticLock(id, request));
    }
}
