package com.example.banking.transaction.client;

/**
 * Provides unknown account exception behavior inside the client package.
 */

public class UnknownAccountException extends RuntimeException {
    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public UnknownAccountException(Long accountId) {
        super("Unknown account: " + accountId);
    }
}

