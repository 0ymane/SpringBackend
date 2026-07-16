package org.ayken.springbackend.features.helpdesk.search.dtos;

import java.util.List;

public record CommandPaletteSearchResponse(
        List<TicketSearchResult> tickets,
        List<ProductSearchResult> products,
        List<UserSearchResult> users,
        List<ActionOption> actions
) {
    public record TicketSearchResult(
            String id, // e.g. "BAG-142"
            Long numericId,
            String title,
            String status,
            String productKey,
            String productName
    ) {}

    public record ProductSearchResult(
            Long id,
            String name,
            String key
    ) {}

    public record UserSearchResult(
            Long id,
            String name,
            String email,
            String role
    ) {}

    public record ActionOption(
            String id,
            String label,
            String category, // NAVIGATION, TICKET_ACTION, ADMIN
            String command, // navigate, create_ticket, assign_to_me, set_status, change_priority, toggle_theme
            String parameter
    ) {}
}
