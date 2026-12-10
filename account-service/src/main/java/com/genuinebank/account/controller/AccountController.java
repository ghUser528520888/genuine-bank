package com.genuinebank.account.controller;

import com.genuinebank.account.dto.AccountResponse;
import com.genuinebank.account.dto.CreateAccountRequest;
import com.genuinebank.account.service.AccountService;
import com.genuinebank.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAccounts(
            @RequestParam("customerId") UUID customerId) {
        List<AccountResponse> accounts = accountService.getAccountsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(accounts, "Accounts retrieved"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccount(@PathVariable("id") UUID id) {
        AccountResponse account = accountService.getAccount(id);
        return ResponseEntity.ok(ApiResponse.success(account, "Account retrieved"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        AccountResponse account = accountService.createAccount(request);
        return ResponseEntity.ok(ApiResponse.success(account, "Account created"));
    }

    @PutMapping("/{id}/debit")
    public ResponseEntity<ApiResponse<AccountResponse>> debit(
            @PathVariable("id") UUID id, @RequestParam("amount") BigDecimal amount) {
        AccountResponse account = accountService.debit(id, amount);
        return ResponseEntity.ok(ApiResponse.success(account, "Debited"));
    }

    @PutMapping("/{id}/credit")
    public ResponseEntity<ApiResponse<AccountResponse>> credit(
            @PathVariable("id") UUID id, @RequestParam("amount") BigDecimal amount) {
        AccountResponse account = accountService.credit(id, amount);
        return ResponseEntity.ok(ApiResponse.success(account, "Credited"));
    }
}