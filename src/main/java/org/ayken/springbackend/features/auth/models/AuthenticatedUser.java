package org.ayken.springbackend.features.auth.models;

import java.util.Objects;

public record AuthenticatedUser(
        Long id,
        Email email,
        String name,
        Role role
) {
    public AuthenticatedUser {
        Objects.requireNonNull(id, "Authenticated user id is required");
        if (id <= 0) {
            throw new IllegalArgumentException("Authenticated user id must be positive");
        }
        Objects.requireNonNull(email, "Authenticated user email is required");
        Objects.requireNonNull(role, "Authenticated user role is required");
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank if provided");
        }
    }
}
