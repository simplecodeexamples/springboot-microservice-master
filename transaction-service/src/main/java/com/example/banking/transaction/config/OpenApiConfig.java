package com.example.banking.transaction.config;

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
    * Handles transaction service open api as part of the open api config workflow.
    */

    @Bean
    public OpenAPI transactionServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Transaction Service API")
                .description("Banking transaction-service endpoints for transfers and outbox-backed processing.")
                .version("v1")
                .contact(new Contact().name("Banking Microservices").email("support@example.com"))
                .license(new License().name("Apache 2.0")));
    }
}
