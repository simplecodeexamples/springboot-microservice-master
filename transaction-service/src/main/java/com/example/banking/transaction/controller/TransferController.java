package com.example.banking.transaction.controller;

import com.example.banking.transaction.dto.CreateTransferRequest;
import com.example.banking.transaction.dto.TransferDto;
import com.example.banking.transaction.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes REST endpoints for transfer operations and translates HTTP calls into service or repository interactions.
 */

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {
    private final TransferService transferService;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    /**
    * Creates a new record by validating inputs and coordinating the required downstream operations.
    */

    @PostMapping
    public ResponseEntity<TransferDto> create(@Valid @RequestBody CreateTransferRequest request) {
        return ResponseEntity.ok(transferService.createTransfer(request));
    }
}

