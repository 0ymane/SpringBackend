package org.ayken.springbackend.features.auth.infrastructure.Jwt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Objects;

public record JwtToken(
        @NotBlank
        String value,

        @NotNull
        Instant expiresAt
) {
    public JwtToken {
        Objects.requireNonNull(value);
        Objects.requireNonNull(expiresAt);

        if ( value.isBlank()) {
            throw new IllegalArgumentException("JWT token value must not be blank");
        }
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    @Override
    public String toString() {
        return "JwtToken[expiresAt=" + expiresAt + "]";
    }
}
