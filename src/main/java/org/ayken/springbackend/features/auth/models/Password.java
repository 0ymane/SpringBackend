package org.ayken.springbackend.features.auth.models;

import java.util.Objects;

public record Password(String value) {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 72;

    public Password {
        Objects.requireNonNull(value, "Password is required");

        if (value.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        if (value.length() < MIN_LENGTH) {
            throw new IllegalArgumentException("Password must contain at least 8 characters");
        }

        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Password must not exceed 72 characters");
        }
    }
}
