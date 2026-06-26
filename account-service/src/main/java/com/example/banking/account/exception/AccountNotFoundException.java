package com.example.banking.account.exception;

/**
 * Represents a domain-specific failure related to account not found.
 */

public class AccountNotFoundException extends RuntimeException {
    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public AccountNotFoundException(Long id) {
        super("Account not found: " + id);
    }
}

