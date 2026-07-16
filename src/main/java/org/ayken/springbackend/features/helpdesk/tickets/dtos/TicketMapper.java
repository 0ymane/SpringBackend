package org.ayken.springbackend.features.helpdesk.tickets.dtos;

import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketEntity;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;

import java.util.ArrayList;
import java.util.List;

public final class TicketMapper {

    public static TicketResponseDTO toResponse(TicketEntity entity, AuthenticatedUser caller) {
        List<TicketStatus> allowedTransitions = new ArrayList<>();
        boolean canAssign = false;
        boolean canEdit = false;

        if (caller != null) {
            // Edit permission: Admins/Support can edit any ticket. Clients can only edit their own tickets.
            canEdit = caller.role() == Role.ADMIN || caller.role() == Role.SUPPORT || entity.getReporterId().equals(caller.id());

            // Assign permission: Admins/Support can assign tickets. Clients cannot.
            canAssign = caller.role() == Role.ADMIN || caller.role() == Role.SUPPORT;

            // Transition permission:
            // Intersect state-machine transitions with role permissions
            for (TicketStatus targetStatus : TicketStatus.values()) {
                if (entity.getStatus().canTransitionTo(targetStatus)) {
                    if (caller.role() == Role.CLIENT) {
                        // Clients can only transition to CANCELLED
                        if (targetStatus == TicketStatus.CANCELLED) {
                            allowedTransitions.add(targetStatus);
                        }
                    } else {
                        // Support/Admin can do all transitions allowed by the state machine
                        allowedTransitions.add(targetStatus);
                    }
                }
            }
        }

        return new TicketResponseDTO(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getPriority(),
                entity.getType(),
                entity.getProductId(),
                entity.getAssigneeId(),
                entity.getReporterId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                allowedTransitions,
                canAssign,
                canEdit
        );
    }
}
