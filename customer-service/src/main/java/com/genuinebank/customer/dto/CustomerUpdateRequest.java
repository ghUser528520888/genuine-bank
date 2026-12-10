package com.genuinebank.customer.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class CustomerUpdateRequest {
    private String fullName;
    @Email
    private String email;
    private String phone;
    private String street;
    private String city;
    private String state;
    private String zip;
}