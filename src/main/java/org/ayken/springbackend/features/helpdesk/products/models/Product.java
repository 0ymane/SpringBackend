package org.ayken.springbackend.features.helpdesk.products.models;

import java.time.Instant;
import java.util.Objects;

public record Product(
        Long id,
        String name,
        String key,
        String description,
        Instant createdAt
) {
    public Product {
        Objects.requireNonNull(name, "Product name is required");
        Objects.requireNonNull(key, "Product key is required");
        if (key.isBlank() || key.length() > 10) {
            throw new IllegalArgumentException("Product key must be 1-10 characters");
        }
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Product id must be positive");
        }
    }
}
