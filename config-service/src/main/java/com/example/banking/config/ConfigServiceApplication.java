package com.example.banking.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Bootstraps the config Spring Boot application and starts the beans that belong to this module.
 */

@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {
    /**
    * Starts the Spring Boot application from the command line entry point.
    */

    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}

