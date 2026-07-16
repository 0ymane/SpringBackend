package org.ayken.springbackend.features.helpdesk.tickets.actions;

import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketResponseDTO;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketMapper;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketPriority;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public final class ListTicketsAction {

    private final TicketRepository ticketRepository;

    public ListTicketsAction(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<TicketResponseDTO> execute(
            Long productId, TicketStatus status, TicketPriority priority,
            TicketType type, Long assigneeId, AuthenticatedUser caller
    ) {
        return ticketRepository.findByProductId(productId).stream()
                .filter(e -> caller.role() != Role.CLIENT || e.getReporterId().equals(caller.id()))
                .filter(e -> status == null || e.getStatus() == status)
                .filter(e -> priority == null || e.getPriority() == priority)
                .filter(e -> type == null || e.getType() == type)
                .filter(e -> assigneeId == null || assigneeId.equals(e.getAssigneeId()))
                .map(entity -> TicketMapper.toResponse(entity, caller))
                .toList();
    }
}
