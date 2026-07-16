package org.ayken.springbackend.features.helpdesk.tickets.models;

import java.util.Map;
import java.util.Set;

public enum TicketStatus {
    BACKLOG,
    IN_PROGRESS,
    IN_REVIEW,
    DONE,
    CANCELLED;

    private static final Map<TicketStatus, Set<TicketStatus>> ALLOWED_TRANSITIONS = Map.of(
            BACKLOG, Set.of(IN_PROGRESS, CANCELLED),
            IN_PROGRESS, Set.of(IN_REVIEW, CANCELLED),
            IN_REVIEW, Set.of(DONE, CANCELLED),
            DONE, Set.of(),
            CANCELLED, Set.of()
    );

    public boolean canTransitionTo(TicketStatus target) {
        return ALLOWED_TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }
}
