package com.example.banking.transaction.service;

import com.example.banking.common.AuthenticatedRequestContextHolder;
import com.example.banking.transaction.client.AccountServiceClient;
import com.example.banking.transaction.dto.CreateTransferRequest;
import com.example.banking.transaction.dto.TransferDto;
import com.example.banking.transaction.entity.Transfer;
import com.example.banking.transaction.outbox.OutboxService;
import com.example.banking.transaction.outbox.TransferCreatedEvent;
import com.example.banking.transaction.repository.TransferRepository;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Contains the main business workflow for transfer operations and coordinates persistence, messaging, and validation steps.
 */

@Service
public class TransferService {
    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

    private final TransferRepository transferRepository;
    private final AccountServiceClient accountServiceClient;
    private final OutboxService outboxService;
    private final ObservationRegistry observationRegistry;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public TransferService(
            TransferRepository transferRepository,
            AccountServiceClient accountServiceClient,
            OutboxService outboxService,
            ObservationRegistry observationRegistry
    ) {
        this.transferRepository = transferRepository;
        this.accountServiceClient = accountServiceClient;
        this.outboxService = outboxService;
        this.observationRegistry = observationRegistry;
    }

    /**
    * Creates transfer by validating inputs and coordinating the required downstream operations.
    */

    @Transactional
    public TransferDto createTransfer(CreateTransferRequest request) {
        return Observation.createNotStarted("banking.transfer.create", observationRegistry)
                .lowCardinalityKeyValue("service", "transaction-service")
                .lowCardinalityKeyValue("operation", "create-transfer")
                .highCardinalityKeyValue("fromAccountId", String.valueOf(request.fromAccountId()))
                .highCardinalityKeyValue("toAccountId", String.valueOf(request.toAccountId()))
                .observe(() -> {
                    String actor = AuthenticatedRequestContextHolder.getOrAnonymous().username();
                    log.info(
                            "transfer_create actor={} fromAccountId={} toAccountId={} amount={}",
                            actor,
                            request.fromAccountId(),
                            request.toAccountId(),
                            request.amount()
                    );
                    accountServiceClient.assertAccountExists(request.fromAccountId());
                    accountServiceClient.assertAccountExists(request.toAccountId());

                    Transfer transfer = new Transfer();
                    transfer.setFromAccountId(request.fromAccountId());
                    transfer.setToAccountId(request.toAccountId());
                    transfer.setAmount(request.amount());
                    transfer.setStatus("RECORDED");
                    transfer.setCreatedAt(Instant.now());

                    Transfer saved = transferRepository.save(transfer);

                    outboxService.recordTransferCreated(
                            new TransferCreatedEvent(
                                    saved.getId(),
                                    saved.getFromAccountId(),
                                    saved.getToAccountId(),
                                    saved.getAmount(),
                                    saved.getCreatedAt()
                            )
                    );

                    return toDto(saved);
                });
    }

    private TransferDto toDto(Transfer transfer) {
        return new TransferDto(
                transfer.getId(),
                transfer.getFromAccountId(),
                transfer.getToAccountId(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getCreatedAt()
        );
    }
}
