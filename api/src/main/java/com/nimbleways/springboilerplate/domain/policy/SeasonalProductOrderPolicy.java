package com.nimbleways.springboilerplate.domain.policy;

import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.entities.Product;

import java.time.LocalDate;

public class SeasonalProductOrderPolicy implements ProductOrderPolicy {
    private final ProductOrderActions actions;

    public SeasonalProductOrderPolicy(ProductOrderActions actions) {
        this.actions = actions;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.SEASONAL;
    }

    @Override
    public void handle(Product product, LocalDate currentDate) {
        if (product.isWithinSeason(currentDate) && product.hasAvailableStock()) {
            actions.fulfillAvailable(product);
            return;
        }
        handleOutOfStockOrOutOfSeason(product, currentDate);
    }

    private void handleOutOfStockOrOutOfSeason(Product product, LocalDate currentDate) {
        if (product.doesRestockExceedSeason(currentDate)) {
            actions.notifyOutOfStock(product, true);
            return;
        }
        if (product.isBeforeSeasonStart(currentDate)) {
            actions.notifyOutOfStock(product, false);
            return;
        }
        actions.notifyDelay(product, product.getLeadTime());
    }
}
