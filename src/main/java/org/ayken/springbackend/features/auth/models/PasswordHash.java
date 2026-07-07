package org.ayken.springbackend.features.auth.models;

import java.util.Objects;

public record PasswordHash(String value) {

    public PasswordHash {

        Objects.requireNonNull(value, "Password hash is required");

        if (value.isBlank()) {
            throw new IllegalArgumentException("Password hash is required");
        }
    }

    @Override
    public String toString() {
        return "[PROTECTED]";
    }
}
