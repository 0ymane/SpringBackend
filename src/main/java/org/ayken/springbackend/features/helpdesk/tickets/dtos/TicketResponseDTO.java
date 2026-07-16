package org.ayken.springbackend.features.helpdesk.tickets.dtos;

import org.ayken.springbackend.features.helpdesk.tickets.models.TicketPriority;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;

import java.time.Instant;
import java.util.List;

public record TicketResponseDTO(
        Long id,
        String title,
        String description,
        TicketStatus status,
        TicketPriority priority,
        TicketType type,
        Long productId,
        Long assigneeId,
        Long reporterId,
        Instant createdAt,
        Instant updatedAt,
        List<TicketStatus> allowedTransitions,
        Boolean canAssign,
        Boolean canEdit
) {}
