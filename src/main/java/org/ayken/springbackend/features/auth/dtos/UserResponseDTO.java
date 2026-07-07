package org.ayken.springbackend.features.auth.dtos;

import org.ayken.springbackend.features.auth.models.Role;

public record UserResponseDTO(
        Long id,
        String email,
        String name,
        Role role
) {}
