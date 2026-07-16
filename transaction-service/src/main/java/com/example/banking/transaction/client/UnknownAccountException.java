package com.example.banking.transaction.client;

public class UnknownAccountException extends RuntimeException {
    public UnknownAccountException(Long accountId) {
        super("Unknown account: " + accountId);
    }
}

