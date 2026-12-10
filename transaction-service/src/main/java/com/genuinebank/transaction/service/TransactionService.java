package com.genuinebank.transaction.service;

import com.genuinebank.transaction.client.AccountServiceClient;
import com.genuinebank.transaction.dto.TransactionResponse;
import com.genuinebank.transaction.dto.TransferRequest;
import com.genuinebank.transaction.entity.Transaction;
import com.genuinebank.transaction.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;

    public TransactionService(TransactionRepository transactionRepository, AccountServiceClient accountServiceClient) {
        this.transactionRepository = transactionRepository;
        this.accountServiceClient = accountServiceClient;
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

        return TransactionResponse.from(transaction);
    }

    public List<TransactionResponse> getTransactions(UUID accountId) {
        return transactionRepository.findBySourceAccountIdOrTargetAccountId(accountId, accountId).stream()
                .map(TransactionResponse::from)
                .collect(Collectors.toList());
    }

    public TransactionResponse getTransaction(UUID id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        return TransactionResponse.from(transaction);
    }
}