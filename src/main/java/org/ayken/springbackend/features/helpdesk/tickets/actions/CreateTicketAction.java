package org.ayken.springbackend.features.helpdesk.tickets.actions;

import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductRepository;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.CreateTicketRequestDTO;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketResponseDTO;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketMapper;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.WatcherEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.WatcherRepository;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateTicketAction {

    private final TicketRepository ticketRepository;
    private final WatcherRepository watcherRepository;
    private final ProductRepository productRepository;

    public CreateTicketAction(TicketRepository ticketRepository, WatcherRepository watcherRepository, ProductRepository productRepository) {
        this.ticketRepository = ticketRepository;
        this.watcherRepository = watcherRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public TicketResponseDTO execute(CreateTicketRequestDTO request, Long productId, AuthenticatedUser caller) {
        if (!productRepository.findById(productId).isPresent()) {
            throw new IllegalArgumentException("Product not found");
        }

        if (caller.role() == Role.CLIENT) {
            if (request.type() != TicketType.SUPPORT && request.type() != TicketType.BUG) {
                throw new IllegalArgumentException("Clients can only create BUG or SUPPORT tickets");
            }
        }

        TicketEntity entity = ticketRepository.save(new TicketEntity(
                request.title(),
                request.description(),
                request.priority(),
                request.type(),
                productId,
                caller.id()
        ));

        // Auto watch
        watcherRepository.save(new WatcherEntity(entity.getId(), caller.id()));

        return TicketMapper.toResponse(entity, caller);
    }
}
