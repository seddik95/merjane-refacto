package com.nimbleways.springboilerplate.domain.port;

import com.nimbleways.springboilerplate.entities.Order;

import java.util.Optional;

public interface OrderGateway {
    Optional<Order> findById(Long orderId);
}
