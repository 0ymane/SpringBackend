package org.ayken.springbackend.features.helpdesk.tickets.actions;

import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.tickets.exceptions.TicketNotFoundException;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.springframework.stereotype.Component;

@Component
public final class DeleteTicketAction {

    private final TicketRepository ticketRepository;

    public DeleteTicketAction(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public void execute(Long id, AuthenticatedUser caller) {
        if (caller.role() == Role.CLIENT) {
            throw new IllegalArgumentException("Clients are not allowed to delete tickets");
        }
        var entity = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        ticketRepository.delete(entity);
    }
}
