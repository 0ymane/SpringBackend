package org.ayken.springbackend.features.helpdesk.tickets.dtos;

import jakarta.validation.constraints.*;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketPriority;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;

public record UpdateTicketRequestDTO(

        @NotBlank(message = "Title is required")
        @Size(max = 500)
        String title,

        @Size(max = 50000)
        String description,

        @NotNull(message = "Priority is required")
        TicketPriority priority,

        @NotNull(message = "Type is required")
        TicketType type,

        Long assigneeId

) {}
