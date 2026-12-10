package com.genuinebank.transaction.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "notification-service", url = "${notification.service.url:http://localhost:8086}", configuration = FeignConfig.class)
public interface NotificationServiceClient {

    @PostMapping("/api/notifications/internal")
    Object receiveNotification(@RequestBody NotificationRequest request);
}