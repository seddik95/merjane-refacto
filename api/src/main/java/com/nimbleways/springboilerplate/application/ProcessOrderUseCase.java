package com.nimbleways.springboilerplate.application;

import com.nimbleways.springboilerplate.domain.policy.ProductOrderPolicyRegistry;
import com.nimbleways.springboilerplate.domain.port.OrderGateway;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.NoSuchElementException;

public class ProcessOrderUseCase {
    private final OrderGateway orderGateway;
    private final ProductOrderPolicyRegistry policyRegistry;
    private final Clock clock;

    public ProcessOrderUseCase(
            OrderGateway orderGateway,
            ProductOrderPolicyRegistry policyRegistry,
            Clock clock) {
        this.orderGateway = orderGateway;
        this.policyRegistry = policyRegistry;
        this.clock = clock;
    }

    @Transactional
    public Long execute(Long orderId) {
        Order order = orderGateway.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found with id: " + orderId));
        LocalDate today = LocalDate.now(clock);
        for (Product product : order.getItems()) {
            policyRegistry.findPolicy(product.getType())
                    .ifPresent(policy -> policy.handle(product, today));
        }
        return order.getId();
    }
}
