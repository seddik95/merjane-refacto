package com.nimbleways.springboilerplate.infrastructure.config;

import com.nimbleways.springboilerplate.application.ProcessOrderUseCase;
import com.nimbleways.springboilerplate.domain.policy.ExpirableProductOrderPolicy;
import com.nimbleways.springboilerplate.domain.policy.NormalProductOrderPolicy;
import com.nimbleways.springboilerplate.domain.policy.ProductOrderActions;
import com.nimbleways.springboilerplate.domain.policy.ProductOrderPolicy;
import com.nimbleways.springboilerplate.domain.policy.ProductOrderPolicyRegistry;
import com.nimbleways.springboilerplate.domain.policy.SeasonalProductOrderPolicy;
import com.nimbleways.springboilerplate.domain.port.NotificationGateway;
import com.nimbleways.springboilerplate.domain.port.OrderGateway;
import com.nimbleways.springboilerplate.domain.port.ProductGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;

@Configuration
public class OrderProcessingConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public ProductOrderActions productOrderActions(
            ProductGateway productGateway,
            NotificationGateway notificationGateway) {
        return new ProductOrderActions(productGateway, notificationGateway);
    }

    @Bean
    public ProductOrderPolicy normalProductOrderPolicy(ProductOrderActions actions) {
        return new NormalProductOrderPolicy(actions);
    }

    @Bean
    public ProductOrderPolicy seasonalProductOrderPolicy(ProductOrderActions actions) {
        return new SeasonalProductOrderPolicy(actions);
    }

    @Bean
    public ProductOrderPolicy expirableProductOrderPolicy(ProductOrderActions actions) {
        return new ExpirableProductOrderPolicy(actions);
    }

    @Bean
    public ProductOrderPolicyRegistry productOrderPolicyRegistry(List<ProductOrderPolicy> policies) {
        return new ProductOrderPolicyRegistry(policies);
    }

    @Bean
    public ProcessOrderUseCase processOrderUseCase(
            OrderGateway orderGateway,
            ProductOrderPolicyRegistry policyRegistry,
            Clock clock) {
        return new ProcessOrderUseCase(orderGateway, policyRegistry, clock);
    }
}
