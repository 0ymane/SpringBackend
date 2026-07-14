package org.ayken.springbackend.features.dashboard.models;

public record ProductTicketCount(Long productId, String productName, long count) {
    public ProductTicketCount {
        if (count < 0) {
            throw new IllegalArgumentException("count cannot be negative");
        }
    }
}
