package org.ayken.springbackend.features.helpdesk.products.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProductRequestDTO(
        @NotBlank(message = "Product name is required")
        @Size(max = 255)
        String name,

        @Size(max = 5000)
        String description
) {}
