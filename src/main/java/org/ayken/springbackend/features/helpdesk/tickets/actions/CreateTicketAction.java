package org.ayken.springbackend.features.helpdesk.tickets.actions;

import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.CreateTicketRequestDTO;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketResponseDTO;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.springframework.stereotype.Component;

@Component
public final class CreateTicketAction {

    private final TicketRepository ticketRepository;

    public CreateTicketAction(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public TicketResponseDTO execute(CreateTicketRequestDTO request, Long productId, AuthenticatedUser caller) {
        TicketEntity entity = ticketRepository.save(new TicketEntity(
                request.title(),
                request.description(),
                request.priority(),
                request.type(),
                productId,
                caller.id()
        ));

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
