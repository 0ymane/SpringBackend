package org.ayken.springbackend.features.auth.models;

import java.util.Objects;

public record User(
        Long id,
        Email email,
        PasswordHash passwordHash
) {

    public User {


        Objects.requireNonNull(email, "Authenticated user email is required");
        Objects.requireNonNull(passwordHash, "Authenticated user password hash is required");

        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Authenticated user id is required");
        }
    }
}
