package com.genuinebank.customer.service;

import com.genuinebank.customer.dto.CustomerResponse;
import com.genuinebank.customer.dto.CustomerUpdateRequest;
import com.genuinebank.customer.entity.Customer;
import com.genuinebank.customer.repository.CustomerRepository;
import com.genuinebank.common.security.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final JwtUtil jwtUtil;

    public CustomerService(CustomerRepository customerRepository, JwtUtil jwtUtil) {
        this.customerRepository = customerRepository;
        this.jwtUtil = jwtUtil;
    }

    public CustomerResponse getProfile(String token) {
        String username = jwtUtil.extractUsername(token);
        Customer customer = customerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        return CustomerResponse.from(customer);
    }

    @Transactional
    public CustomerResponse updateProfile(String token, CustomerUpdateRequest request) {
        String username = jwtUtil.extractUsername(token);
        Customer customer = customerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        if (request.getFullName() != null) customer.setFullName(request.getFullName());
        if (request.getEmail() != null) customer.setEmail(request.getEmail());
        if (request.getPhone() != null) customer.setPhone(request.getPhone());
        if (request.getStreet() != null) customer.setStreet(request.getStreet());
        if (request.getCity() != null) customer.setCity(request.getCity());
        if (request.getState() != null) customer.setState(request.getState());
        if (request.getZip() != null) customer.setZip(request.getZip());

        customerRepository.save(customer);
        return CustomerResponse.from(customer);
    }
}