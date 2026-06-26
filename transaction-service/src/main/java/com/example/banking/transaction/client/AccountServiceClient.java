package com.example.banking.transaction.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Provides account service client behavior inside the client package.
 */

@Component
public class AccountServiceClient {
    private final RestClient restClient;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public AccountServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${banking.account-service.base-url}") String baseUrl
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    /**
    * Checks the expected condition and fails fast when the external dependency does not satisfy the requirement.
    */

    @Retry(name = "accountService")
    @CircuitBreaker(name = "accountService")
    public void assertAccountExists(Long accountId) {
        try {
            restClient.get()
                    .uri("/api/v1/accounts/{id}", accountId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new UnknownAccountException(accountId);
            }
            throw ex;
        }
    }
}
