package org.ayken.springbackend.features.helpdesk.products.dtos;

import java.time.Instant;

public record ProductResponseDTO(
        Long id,
        String name,
        String key,
        String description,
        Instant createdAt
) {}
