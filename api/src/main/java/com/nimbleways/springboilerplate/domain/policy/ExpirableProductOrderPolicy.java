package com.nimbleways.springboilerplate.domain.policy;

import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.entities.Product;

import java.time.LocalDate;

public class ExpirableProductOrderPolicy implements ProductOrderPolicy {
    private final ProductOrderActions actions;

    public ExpirableProductOrderPolicy(ProductOrderActions actions) {
        this.actions = actions;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.EXPIRABLE;
    }

    @Override
    public void handle(Product product, LocalDate currentDate) {
        if (product.hasAvailableStock() && product.isNotExpiredOn(currentDate)) {
            actions.fulfillAvailable(product);
            return;
        }
        actions.notifyExpiration(product);
    }
}
