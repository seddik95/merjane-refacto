package com.nimbleways.springboilerplate.domain.policy;

import com.nimbleways.springboilerplate.domain.model.ProductType;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ProductOrderPolicyRegistry {
    private final Map<ProductType, ProductOrderPolicy> policies;

    public ProductOrderPolicyRegistry(List<ProductOrderPolicy> policies) {
        this.policies = policies.stream()
                .collect(Collectors.toUnmodifiableMap(
                        ProductOrderPolicy::supportedType,
                        Function.identity()));
    }

    public Optional<ProductOrderPolicy> findPolicy(String rawType) {
        return ProductType.from(rawType).map(policies::get);
    }
}
