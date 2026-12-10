package com.genuinebank.transaction.service;

import com.genuinebank.transaction.client.AccountServiceClient;
import com.genuinebank.transaction.client.NotificationRequest;
import com.genuinebank.transaction.client.NotificationServiceClient;
import com.genuinebank.transaction.dto.TransactionResponse;
import com.genuinebank.transaction.dto.TransferRequest;
import com.genuinebank.transaction.entity.Transaction;
import com.genuinebank.transaction.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    public TransactionService(TransactionRepository transactionRepository, AccountServiceClient accountServiceClient, NotificationServiceClient notificationServiceClient) {
        this.transactionRepository = transactionRepository;
        this.accountServiceClient = accountServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request) {
        // Idempotency check
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isEmpty()) {
            java.util.Optional<Transaction> existing = transactionRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                return TransactionResponse.from(existing.get());
            }
        }

        if (request.getSourceAccountId().equals(request.getTargetAccountId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Source and target cannot be the same");
        }

        // Debit source
        try {
            accountServiceClient.debit(request.getSourceAccountId(), request.getAmount());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient funds or account not found: " + e.getMessage());
        }

        // Credit target
        try {
            accountServiceClient.credit(request.getTargetAccountId(), request.getAmount());
        } catch (Exception e) {
            // Rollback debit
            accountServiceClient.credit(request.getSourceAccountId(), request.getAmount());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Target account not found");
        }

        Transaction transaction = Transaction.builder()
                .sourceAccountId(request.getSourceAccountId())
                .targetAccountId(request.getTargetAccountId())
                .amount(request.getAmount())
                .type("TRANSFER")
                .status("COMPLETED")
                .idempotencyKey(request.getIdempotencyKey())
                .build();
        transactionRepository.save(transaction);

        // Fire-and-forget notification
        try {
            notificationServiceClient.receiveNotification(
                new NotificationRequest(
                    UUID.fromString("b371d3aa-60c3-40df-a6c5-c17a9b85a8e8"),
                    "TRANSFER",
                    "Transfer of " + request.getAmount() + " completed from " + request.getSourceAccountId() + " to " + request.getTargetAccountId(),
                    "SENT"
                )
            );
        } catch (Exception e) {
            // Don't break transfer flow
        }

        return TransactionResponse.from(transaction);
    }

    public Page<TransactionResponse> getTransactions(UUID accountId, String status, Instant startDate, Instant endDate, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return transactionRepository.findWithFilters(accountId, status, startDate, endDate, search, pageable)
                .map(TransactionResponse::from);
    }

    public TransactionResponse getTransaction(UUID id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        return TransactionResponse.from(transaction);
    }
}