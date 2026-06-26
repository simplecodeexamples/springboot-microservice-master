package com.example.banking.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Groups framework configuration so infrastructure behavior stays separate from domain logic.
 */

@Configuration
public class OpenApiConfig {
    /**
    * Handles notification service open api as part of the open api config workflow.
    */

    @Bean
    public OpenAPI notificationServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Notification Service API")
                .description("Banking notification-service endpoints for direct notifications and event-driven alerts.")
                .version("v1")
                .contact(new Contact().name("Banking Microservices").email("support@example.com"))
                .license(new License().name("Apache 2.0")));
    }
}
