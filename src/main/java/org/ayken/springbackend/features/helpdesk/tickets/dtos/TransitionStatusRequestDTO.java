package org.ayken.springbackend.features.helpdesk.tickets.dtos;

import jakarta.validation.constraints.NotNull;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;

public record TransitionStatusRequestDTO(
        @NotNull(message = "Status is required")
        TicketStatus status
) {}
