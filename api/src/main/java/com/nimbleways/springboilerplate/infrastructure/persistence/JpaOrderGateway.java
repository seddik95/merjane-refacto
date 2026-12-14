package com.nimbleways.springboilerplate.infrastructure.persistence;

import com.nimbleways.springboilerplate.domain.port.OrderGateway;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class JpaOrderGateway implements OrderGateway {
    private final OrderRepository orderRepository;

    public JpaOrderGateway(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Optional<Order> findById(Long orderId) {
        return orderRepository.findById(orderId);
    }
}
