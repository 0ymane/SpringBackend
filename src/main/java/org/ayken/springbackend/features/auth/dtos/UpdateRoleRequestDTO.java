package org.ayken.springbackend.features.auth.dtos;

import jakarta.validation.constraints.NotNull;
import org.ayken.springbackend.features.auth.models.Role;

public record UpdateRoleRequestDTO(
        @NotNull(message = "Role is required")
        Role role
) {}
