package com.example.banking.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Bootstraps the account Spring Boot application and starts the beans that belong to this module.
 */

@EnableCaching
@SpringBootApplication
public class AccountServiceApplication {
    /**
    * Starts the Spring Boot application from the command line entry point.
    */

    public static void main(String[] args) {
        SpringApplication.run(AccountServiceApplication.class, args);
    }
}
