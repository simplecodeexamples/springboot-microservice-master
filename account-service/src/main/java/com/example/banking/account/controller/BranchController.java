package com.example.banking.account.controller;

import com.example.banking.account.dto.BranchDto;
import com.example.banking.account.dto.CreateBranchRequest;
import com.example.banking.account.service.BranchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/branches")
@Tag(name = "Branches", description = "Branch management with Caffeine caching")
public class BranchController {
    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @PostMapping
    @Operation(summary = "Create branch")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Branch created"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content)
    })
    public ResponseEntity<BranchDto> create(@Valid @RequestBody CreateBranchRequest request) {
        return ResponseEntity.ok(branchService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get branch by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Branch found"),
            @ApiResponse(responseCode = "404", description = "Branch not found", content = @Content)
    })
    public ResponseEntity<BranchDto> getById(
            @Parameter(description = "Branch id", example = "1") @PathVariable Long id
    ) {
        return ResponseEntity.ok(branchService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get branch by code")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Branch found"),
            @ApiResponse(responseCode = "404", description = "Branch not found", content = @Content)
    })
    public ResponseEntity<BranchDto> getByCode(
            @Parameter(description = "Branch code", example = "HQ") @RequestParam("code") String code
    ) {
        return ResponseEntity.ok(branchService.getByCode(code));
    }
}
