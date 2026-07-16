package org.ayken.springbackend.features.helpdesk.tickets.actions;

import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketResponseDTO;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketMapper;
import org.ayken.springbackend.features.helpdesk.tickets.exceptions.TicketNotFoundException;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.AuditLogEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.AuditLogRepository;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TransitionTicketStatusAction {

    private final TicketRepository ticketRepository;
    private final AuditLogRepository auditLogRepository;

    public TransitionTicketStatusAction(TicketRepository ticketRepository, AuditLogRepository auditLogRepository) {
        this.ticketRepository = ticketRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public TicketResponseDTO execute(Long id, TicketStatus newStatus, AuthenticatedUser caller) {
        TicketEntity entity = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (caller.role() == Role.CLIENT && !entity.getReporterId().equals(caller.id())) {
            throw new IllegalArgumentException("Clients can only transition the status of their own tickets");
        }

        TicketStatus oldStatus = entity.getStatus();
        entity.changeStatus(newStatus, caller.role());
        ticketRepository.save(entity);

        auditLogRepository.save(new AuditLogEntity(
                id,
                caller.id(),
                "UPDATE_STATUS",
                "Changed status from " + oldStatus + " to " + newStatus
        ));

        return TicketMapper.toResponse(entity, caller);
    }
}
