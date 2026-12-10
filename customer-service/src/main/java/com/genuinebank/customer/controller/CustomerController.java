package com.genuinebank.customer.controller;

import com.genuinebank.customer.dto.CustomerResponse;
import com.genuinebank.customer.dto.CustomerUpdateRequest;
import com.genuinebank.customer.service.CustomerService;
import com.genuinebank.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CustomerResponse>> getProfile(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        CustomerResponse response = customerService.getProfile(token);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile retrieved"));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CustomerUpdateRequest request) {
        String token = authHeader.replace("Bearer ", "");
        CustomerResponse response = customerService.updateProfile(token, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated"));
    }
}