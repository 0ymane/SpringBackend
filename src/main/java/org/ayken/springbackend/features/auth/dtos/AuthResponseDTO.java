package org.ayken.springbackend.features.auth.dtos;


import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.ayken.springbackend.features.auth.models.Role;

import java.time.Instant;


public record AuthResponseDTO(
        @JsonProperty("userId") Long userId,
        String email,
        String name,
        String token,
        Role role,
        Instant expiresAt

) {}
