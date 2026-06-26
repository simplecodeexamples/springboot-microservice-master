package com.example.banking.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Bootstraps the notification Spring Boot application and starts the beans that belong to this module.
 */

@SpringBootApplication
public class NotificationServiceApplication {
    /**
    * Starts the Spring Boot application from the command line entry point.
    */

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}

