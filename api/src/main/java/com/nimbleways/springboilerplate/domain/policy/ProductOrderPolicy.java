package com.nimbleways.springboilerplate.domain.policy;

import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.entities.Product;

import java.time.LocalDate;

public interface ProductOrderPolicy {
    ProductType supportedType();

    void handle(Product product, LocalDate currentDate);
}
