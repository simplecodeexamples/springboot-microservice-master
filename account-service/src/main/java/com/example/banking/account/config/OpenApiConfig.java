package com.example.banking.account.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI accountServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Account Service API")
                .description("Banking account-service endpoints for accounts, customers, and branches.")
                .version("v1")
                .contact(new Contact().name("Banking Microservices").email("support@example.com"))
                .license(new License().name("Apache 2.0")));
    }
}
