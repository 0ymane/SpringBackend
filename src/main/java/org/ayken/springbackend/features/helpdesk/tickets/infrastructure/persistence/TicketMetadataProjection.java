package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import org.ayken.springbackend.features.helpdesk.tickets.models.TicketPriority;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;

import java.time.Instant;

public interface TicketMetadataProjection {
    TicketStatus getStatus();
    TicketPriority getPriority();
    TicketType getType();
    Long getProductId();
    Instant getCreatedAt();
    Instant getUpdatedAt();
}
