package com.genuinebank.customer.dto;

import com.genuinebank.common.util.PiiMaskUtil;
import com.genuinebank.customer.entity.Customer;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class CustomerResponse {
    private UUID id;
    private String fullName;   // masked
    private String ssn;        // masked
    private String email;      // masked
    private String phone;      // masked
    private String street;
    private String city;
    private String state;
    private String zip;
    private LocalDate dateOfBirth;

    public static CustomerResponse from(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .fullName(PiiMaskUtil.maskName(customer.getFullName()))
                .ssn(PiiMaskUtil.maskSsn(customer.getSsn()))
                .email(PiiMaskUtil.maskEmail(customer.getEmail()))
                .phone(PiiMaskUtil.maskPhone(customer.getPhone()))
                .street(customer.getStreet())
                .city(customer.getCity())
                .state(customer.getState())
                .zip(customer.getZip())
                .dateOfBirth(customer.getDateOfBirth())
                .build();
    }
}