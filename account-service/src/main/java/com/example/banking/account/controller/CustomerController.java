package com.example.banking.account.controller;

import com.example.banking.account.dto.CreateCustomerRequest;
import com.example.banking.account.dto.CustomerDto;
import com.example.banking.account.entity.Customer;
import com.example.banking.account.repository.CustomerRepository;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customers", description = "Customer registration and lookup")
public class CustomerController {
    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @PostMapping
    @Operation(summary = "Create customer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer created"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content)
    })
    public ResponseEntity<CustomerDto> create(@Valid @RequestBody CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        Customer saved = customerRepository.save(customer);
        return ResponseEntity.ok(new CustomerDto(saved.getId(), saved.getFullName(), saved.getEmail()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer found"),
            @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content)
    })
    public ResponseEntity<CustomerDto> getById(
            @Parameter(description = "Customer id", example = "1") @PathVariable Long id
    ) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Customer not found"));
        return ResponseEntity.ok(new CustomerDto(customer.getId(), customer.getFullName(), customer.getEmail()));
    }
}
