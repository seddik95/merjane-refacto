package com.nimbleways.springboilerplate.domain.model;

import java.util.Arrays;
import java.util.Optional;

public enum ProductType {
    NORMAL,
    SEASONAL,
    EXPIRABLE;

    public static Optional<ProductType> from(String rawType) {
        if (rawType == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(type -> type.name().equals(rawType))
                .findFirst();
    }
}
