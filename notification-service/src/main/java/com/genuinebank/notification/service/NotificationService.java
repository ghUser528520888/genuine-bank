package com.genuinebank.notification.service;

import com.genuinebank.notification.adapter.NotificationAdapter;
import com.genuinebank.notification.dto.CreateNotificationRequest;
import com.genuinebank.notification.dto.NotificationResponse;
import com.genuinebank.notification.entity.Notification;
import com.genuinebank.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationAdapter notificationAdapter;

    public NotificationService(NotificationRepository notificationRepository, NotificationAdapter notificationAdapter) {
        this.notificationRepository = notificationRepository;
        this.notificationAdapter = notificationAdapter;
    }

    public List<NotificationResponse> getNotificationsByCustomer(UUID customerId) {
        return notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(NotificationResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public NotificationResponse receiveNotification(CreateNotificationRequest request) {
        String status = (request.getStatus() != null && !request.getStatus().isBlank())
                ? request.getStatus().toUpperCase()
                : "SENT";
        Notification notification = Notification.builder()
                .customerId(request.getCustomerId())
                .type(request.getType().toUpperCase())
                .message(request.getMessage())
                .status(status)
                .build();
        notificationRepository.save(notification);
        notificationAdapter.send(notification);
        return NotificationResponse.from(notification);
    }
}
