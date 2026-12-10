package com.genuinebank.transaction.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "account-service", url = "${account.service.url:http://localhost:8083}", configuration = FeignConfig.class)
public interface AccountServiceClient {

    @GetMapping("/api/accounts/{id}")
    Object getAccount(@PathVariable("id") UUID id);

    @PutMapping("/api/accounts/{id}/debit")
    Object debit(@PathVariable("id") UUID id, @RequestParam("amount") BigDecimal amount);

    @PutMapping("/api/accounts/{id}/credit")
    Object credit(@PathVariable("id") UUID id, @RequestParam("amount") BigDecimal amount);
}