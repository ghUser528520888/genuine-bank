package com.genuinebank.transaction.controller;

import com.genuinebank.transaction.dto.TransactionResponse;
import com.genuinebank.transaction.dto.TransferRequest;
import com.genuinebank.transaction.service.TransactionService;
import com.genuinebank.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfers")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(
            @Valid @RequestBody TransferRequest request) {
        TransactionResponse response = transactionService.transfer(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Transfer completed"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactions(
            @RequestParam(value = "accountId", required = false) UUID accountId,
            @RequestParam(value = "status", required = false, defaultValue = "") String status,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Instant start = startDate != null ? Instant.parse(startDate) : null;
        Instant end = endDate != null ? Instant.parse(endDate) : null;
        Page<TransactionResponse> transactions = transactionService.getTransactions(accountId, status, start, end, search, page, size);
        return ResponseEntity.ok(ApiResponse.success(transactions, "Transactions retrieved"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransaction(
            @PathVariable("id") UUID id) {
        TransactionResponse transaction = transactionService.getTransaction(id);
        return ResponseEntity.ok(ApiResponse.success(transaction, "Transaction retrieved"));
    }
}