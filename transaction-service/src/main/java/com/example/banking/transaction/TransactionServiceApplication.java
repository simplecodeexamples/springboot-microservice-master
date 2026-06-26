package com.example.banking.transaction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Bootstraps the transaction Spring Boot application and starts the beans that belong to this module.
 */

@SpringBootApplication
@EnableScheduling
public class TransactionServiceApplication {
    /**
    * Starts the Spring Boot application from the command line entry point.
    */

    public static void main(String[] args) {
        SpringApplication.run(TransactionServiceApplication.class, args);
    }
}
