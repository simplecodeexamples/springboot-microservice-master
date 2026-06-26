package com.example.banking.account.controller;

import com.example.banking.account.dto.BranchDto;
import com.example.banking.account.dto.CreateBranchRequest;
import com.example.banking.account.service.BranchService;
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
public class BranchController {
    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @PostMapping
    public ResponseEntity<BranchDto> create(@Valid @RequestBody CreateBranchRequest request) {
        return ResponseEntity.ok(branchService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BranchDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(branchService.getById(id));
    }

    @GetMapping
    public ResponseEntity<BranchDto> getByCode(@RequestParam("code") String code) {
        return ResponseEntity.ok(branchService.getByCode(code));
    }
}
