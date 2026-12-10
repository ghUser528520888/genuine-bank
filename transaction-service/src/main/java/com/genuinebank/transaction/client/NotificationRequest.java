package com.genuinebank.transaction.client;

import lombok.Data;
import java.util.UUID;

@Data
public class NotificationRequest {
    private UUID customerId;
    private String type;
    private String message;
    private String status;

    public NotificationRequest(UUID customerId, String type, String message, String status) {
        this.customerId = customerId;
        this.type = type;
        this.message = message;
        this.status = status;
    }
}