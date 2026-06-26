package com.example.banking.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Bootstraps the gateway Spring Boot application and starts the beans that belong to this module.
 */

@SpringBootApplication
public class ApiGatewayApplication {
    /**
    * Starts the Spring Boot application from the command line entry point.
    */

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}

