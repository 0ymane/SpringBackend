package org.ayken.springbackend.features.auth.dtos;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.ayken.springbackend.features.auth.models.Role;

public record CurrentUserDTO(
        @JsonProperty("userId")
        Long userId,
        String email,
        String name,
        Role role




) {}
