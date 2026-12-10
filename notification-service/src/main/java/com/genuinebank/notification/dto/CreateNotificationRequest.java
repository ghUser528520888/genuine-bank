package com.genuinebank.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateNotificationRequest {
    @NotNull
    private UUID customerId;
    @NotBlank
    private String type;
    @NotBlank
    private String message;
    private String status;
}
