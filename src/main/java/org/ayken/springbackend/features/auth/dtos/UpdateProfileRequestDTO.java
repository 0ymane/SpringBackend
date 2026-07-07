package org.ayken.springbackend.features.auth.dtos;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequestDTO(
        @Size(max = 255, message = "Name must not exceed 255 characters")
        String name
) {}
