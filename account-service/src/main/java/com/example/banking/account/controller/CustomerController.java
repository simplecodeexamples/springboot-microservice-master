package com.example.banking.account.controller;

import com.example.banking.account.dto.CreateCustomerRequest;
import com.example.banking.account.dto.CustomerDto;
import com.example.banking.account.entity.Customer;
import com.example.banking.account.repository.CustomerRepository;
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
public class CustomerController {
    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @PostMapping
    public ResponseEntity<CustomerDto> create(@Valid @RequestBody CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        Customer saved = customerRepository.save(customer);
        return ResponseEntity.ok(new CustomerDto(saved.getId(), saved.getFullName(), saved.getEmail()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDto> getById(@PathVariable Long id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Customer not found"));
        return ResponseEntity.ok(new CustomerDto(customer.getId(), customer.getFullName(), customer.getEmail()));
    }
}
