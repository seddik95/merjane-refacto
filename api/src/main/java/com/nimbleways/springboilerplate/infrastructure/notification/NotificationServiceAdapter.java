package com.nimbleways.springboilerplate.infrastructure.notification;

import com.nimbleways.springboilerplate.domain.port.NotificationGateway;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class NotificationServiceAdapter implements NotificationGateway {
    private final NotificationService notificationService;

    public NotificationServiceAdapter(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void sendDelayNotification(int leadTime, String productName) {
        notificationService.sendDelayNotification(leadTime, productName);
    }

    @Override
    public void sendOutOfStockNotification(String productName) {
        notificationService.sendOutOfStockNotification(productName);
    }

    @Override
    public void sendExpirationNotification(String productName, LocalDate expiryDate) {
        notificationService.sendExpirationNotification(productName, expiryDate);
    }
}
