package com.nimbleways.springboilerplate.domain.policy;

import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.entities.Product;

import java.time.LocalDate;

public class NormalProductOrderPolicy implements ProductOrderPolicy {
    private final ProductOrderActions actions;

    public NormalProductOrderPolicy(ProductOrderActions actions) {
        this.actions = actions;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.NORMAL;
    }

    @Override
    public void handle(Product product, LocalDate currentDate) {
        if (product.hasAvailableStock()) {
            actions.fulfillAvailable(product);
            return;
        }
        if (product.hasPositiveLeadTime()) {
            actions.notifyDelay(product, product.getLeadTime());
        }
    }
}
