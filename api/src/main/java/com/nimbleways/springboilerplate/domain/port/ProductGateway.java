package com.nimbleways.springboilerplate.domain.port;

import com.nimbleways.springboilerplate.entities.Product;

public interface ProductGateway {
    Product save(Product product);
}
