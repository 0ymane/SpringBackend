package org.ayken.springbackend.features.helpdesk.tickets.actions;

import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketResponseDTO;
import org.ayken.springbackend.features.helpdesk.tickets.exceptions.TicketNotFoundException;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.springframework.stereotype.Component;

@Component
public final class GetTicketAction {

    private final TicketRepository ticketRepository;

    public GetTicketAction(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public TicketResponseDTO execute(Long id) {
        TicketEntity entity = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        return map(entity);
    }

    private TicketResponseDTO map(TicketEntity e) {
        return new TicketResponseDTO(
                e.getId(), e.getTitle(), e.getDescription(),
                e.getStatus(), e.getPriority(), e.getType(),
                e.getProductId(), e.getAssigneeId(), e.getReporterId(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
