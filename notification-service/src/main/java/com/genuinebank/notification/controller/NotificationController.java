package com.genuinebank.notification.controller;

import com.genuinebank.notification.dto.CreateNotificationRequest;
import com.genuinebank.notification.dto.NotificationResponse;
import com.genuinebank.notification.service.NotificationService;
import com.genuinebank.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(
            @RequestParam("customerId") UUID customerId) {
        List<NotificationResponse> notifications = notificationService.getNotificationsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(notifications, "Notifications retrieved"));
    }

    @PostMapping("/internal")
    public ResponseEntity<ApiResponse<NotificationResponse>> receiveNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        NotificationResponse notification = notificationService.receiveNotification(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(notification, "Notification accepted"));
    }
}
