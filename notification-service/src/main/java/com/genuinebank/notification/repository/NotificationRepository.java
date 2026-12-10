package com.genuinebank.notification.repository;

import com.genuinebank.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByCustomerId(UUID customerId);
    List<Notification> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
}
