package com.genuinebank.notification.adapter;

import com.genuinebank.notification.entity.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LogNotificationAdapter implements NotificationAdapter {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationAdapter.class);

    @Override
    public void send(Notification notification) {
        log.info("Placeholder notification adapter (log-only, no email/SMS provider): id={}, customerId={}, type={}, status={}, message={}",
                notification.getId(), notification.getCustomerId(), notification.getType(),
                notification.getStatus(), notification.getMessage());
    }
}
