package org.ayken.springbackend.features.helpdesk.tickets.actions;

import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketResponseDTO;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.UpdateTicketRequestDTO;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TicketMapper;
import org.ayken.springbackend.features.helpdesk.tickets.exceptions.TicketNotFoundException;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.AuditLogEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.AuditLogRepository;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.WatcherEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.WatcherRepository;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UpdateTicketAction {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final WatcherRepository watcherRepository;

    public UpdateTicketAction(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            AuditLogRepository auditLogRepository,
            WatcherRepository watcherRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.watcherRepository = watcherRepository;
    }

    @Transactional
    public TicketResponseDTO execute(Long id, UpdateTicketRequestDTO request, AuthenticatedUser caller) {
        TicketEntity entity = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        Long oldAssigneeId = entity.getAssigneeId();

        if (caller.role() == Role.CLIENT) {
            if (!entity.getReporterId().equals(caller.id())) {
                throw new IllegalArgumentException("Clients can only edit their own tickets");
            }
            if (request.type() != TicketType.SUPPORT && request.type() != TicketType.BUG) {
                throw new IllegalArgumentException("Clients can only set ticket type to BUG or SUPPORT");
            }
            if (request.assigneeId() != null && !request.assigneeId().equals(entity.getAssigneeId())) {
                throw new IllegalArgumentException("Clients cannot assign tickets");
            }
        } else {
            // Assignment guard for SUPPORT/ADMIN
            if (request.assigneeId() != null) {
                UserEntity assignee = userRepository.findById(request.assigneeId())
                        .orElseThrow(() -> new IllegalArgumentException("Assignee user not found"));
                if (assignee.getRole() == Role.CLIENT) {
                    throw new IllegalArgumentException("Cannot assign tickets to a CLIENT user");
                }
            }
        }

        entity.update(
                request.title(), request.description(),
                request.priority(), request.type(),
                request.assigneeId()
        );
        ticketRepository.save(entity);

        if (!java.util.Objects.equals(oldAssigneeId, request.assigneeId())) {
            auditLogRepository.save(new AuditLogEntity(
                    id,
                    caller.id(),
                    "REASSIGN",
                    "Reassigned ticket from user ID " + oldAssigneeId + " to " + request.assigneeId()
            ));

            if (request.assigneeId() != null && !watcherRepository.existsByTicketIdAndUserId(id, request.assigneeId())) {
                watcherRepository.save(new WatcherEntity(id, request.assigneeId()));
            }
        }

        return TicketMapper.toResponse(entity, caller);
    }
}
