package com.example.banking.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Bootstraps the identity Spring Boot application and starts the beans that belong to this module.
 */

@SpringBootApplication
public class IdentityServiceApplication {
    /**
    * Starts the Spring Boot application from the command line entry point.
    */

    public static void main(String[] args) {
        SpringApplication.run(IdentityServiceApplication.class, args);
    }
}

