package org.ayken.springbackend.features.auth.models;

import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    public Email {
        Objects.requireNonNull(value, "Email address is required");

        value = value.trim().toLowerCase();

        if (value.isBlank()) {
            throw new IllegalArgumentException("Email address is required");
        }

        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Email address is invalid");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
