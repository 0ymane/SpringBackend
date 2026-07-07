package org.ayken.springbackend.features.helpdesk.tickets.dtos;

import jakarta.validation.constraints.*;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketPriority;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;

public record CreateTicketRequestDTO(

        @NotBlank(message = "Title is required")
        @Size(max = 500, message = "Title must not exceed 500 characters")
        String title,

        @Size(max = 50000, message = "Description must not exceed 50000 characters")
        String description,

        @NotNull(message = "Priority is required")
        TicketPriority priority,

        @NotNull(message = "Type is required")
        TicketType type

) {}
