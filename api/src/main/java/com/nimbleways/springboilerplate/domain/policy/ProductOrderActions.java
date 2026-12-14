package com.nimbleways.springboilerplate.domain.policy;

import com.nimbleways.springboilerplate.domain.port.NotificationGateway;
import com.nimbleways.springboilerplate.domain.port.ProductGateway;
import com.nimbleways.springboilerplate.entities.Product;

public class ProductOrderActions {
    private final ProductGateway productGateway;
    private final NotificationGateway notificationGateway;

    public ProductOrderActions(ProductGateway productGateway, NotificationGateway notificationGateway) {
        this.productGateway = productGateway;
        this.notificationGateway = notificationGateway;
    }

    public void fulfillAvailable(Product product) {
        product.decrementAvailable();
        productGateway.save(product);
    }

    public void notifyDelay(Product product, int leadTime) {
        product.setLeadTime(leadTime);
        productGateway.save(product);
        notificationGateway.sendDelayNotification(leadTime, product.getName());
    }

    public void notifyOutOfStock(Product product, boolean markOutOfStock) {
        notificationGateway.sendOutOfStockNotification(product.getName());
        if (markOutOfStock) {
            product.markOutOfStock();
        }
        productGateway.save(product);
    }

    public void notifyExpiration(Product product) {
        notificationGateway.sendExpirationNotification(product.getName(), product.getExpiryDate());
        product.markOutOfStock();
        productGateway.save(product);
    }
}
