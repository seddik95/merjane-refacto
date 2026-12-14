package com.nimbleways.springboilerplate.domain.port;

import java.time.LocalDate;

public interface NotificationGateway {
    void sendDelayNotification(int leadTime, String productName);

    void sendOutOfStockNotification(String productName);

    void sendExpirationNotification(String productName, LocalDate expiryDate);
}
