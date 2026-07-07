package org.ayken.springbackend.features.helpdesk.products.dtos;

import jakarta.validation.constraints.*;

public record CreateProductRequestDTO(
        @NotBlank(message = "Product name is required")
        @Size(max = 255, message = "Name must not exceed 255 characters")
        String name,

        @NotBlank(message = "Product key is required")
        @Size(min = 1, max = 10, message = "Key must be 1-10 characters")
        @Pattern(regexp = "^[A-Za-z]+$", message = "Key must contain only letters")
        String key,

        @Size(max = 5000, message = "Description must not exceed 5000 characters")
        String description
) {}
