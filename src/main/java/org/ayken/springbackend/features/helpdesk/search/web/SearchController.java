package org.ayken.springbackend.features.helpdesk.search.web;

import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductEntity;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductRepository;
import org.ayken.springbackend.features.helpdesk.search.dtos.CommandPaletteSearchRequest;
import org.ayken.springbackend.features.helpdesk.search.dtos.CommandPaletteSearchResponse;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketPriority;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/search")
public class SearchController {

    private final TicketRepository ticketRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public SearchController(
            TicketRepository ticketRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/command-palette")
    public ResponseEntity<CommandPaletteSearchResponse> commandPaletteSearch(
            @RequestBody CommandPaletteSearchRequest request,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        String query = request.query() != null ? request.query().trim() : "";
        String location = request.currentLocation() != null ? request.currentLocation() : "";

        // 1. Fetch products map to resolve keys and names
        Map<Long, ProductEntity> productsMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(ProductEntity::getId, p -> p));

        List<CommandPaletteSearchResponse.TicketSearchResult> tickets = new ArrayList<>();
        List<CommandPaletteSearchResponse.ProductSearchResult> products = new ArrayList<>();
        List<CommandPaletteSearchResponse.UserSearchResult> users = new ArrayList<>();
        List<CommandPaletteSearchResponse.ActionOption> actions = new ArrayList<>();

        // 2. Exact ID match check
        TicketEntity exactTicket = null;
        Pattern idPattern = Pattern.compile("^(?:[a-zA-Z]+-)?(\\d+)$");
        Matcher idMatcher = idPattern.matcher(query);
        if (idMatcher.matches()) {
            try {
                Long numericId = Long.parseLong(idMatcher.group(1));
                Optional<TicketEntity> optTicket = ticketRepository.findById(numericId);
                if (optTicket.isPresent()) {
                    TicketEntity t = optTicket.get();
                    // Enforce security check: clients can only see their own
                    if (caller.role() != Role.CLIENT || t.getReporterId().equals(caller.id())) {
                        exactTicket = t;
                        ProductEntity p = productsMap.get(t.getProductId());
                        String pKey = p != null ? p.getKey() : "BAG";
                        String pName = p != null ? p.getName() : "";
                        tickets.add(new CommandPaletteSearchResponse.TicketSearchResult(
                                pKey + "-" + t.getId(),
                                t.getId(),
                                t.getTitle(),
                                t.getStatus().name(),
                                pKey,
                                pName
                        ));
                    }
                }
            } catch (NumberFormatException ignored) {}
        }

        // 3. Search tickets fuzzy (title / description)
        if (!query.isEmpty()) {
            final TicketEntity finalExact = exactTicket;
            boolean isClient = caller.role() == Role.CLIENT;
            Long excludeId = finalExact != null ? finalExact.getId() : null;

            List<TicketEntity> foundTickets = ticketRepository.searchTickets(
                    query, isClient, caller.id(), excludeId, 5
            );

            for (TicketEntity t : foundTickets) {
                ProductEntity p = productsMap.get(t.getProductId());
                String pKey = p != null ? p.getKey() : "BAG";
                String pName = p != null ? p.getName() : "";
                tickets.add(new CommandPaletteSearchResponse.TicketSearchResult(
                        pKey + "-" + t.getId(),
                        t.getId(),
                        t.getTitle(),
                        t.getStatus().name(),
                        pKey,
                        pName
                ));
            }

            // Search Products
            productRepository.searchProducts(query, 3).forEach(p -> products.add(
                    new CommandPaletteSearchResponse.ProductSearchResult(p.getId(), p.getName(), p.getKey())
            ));

            // Search Users
            userRepository.searchUsers(query, 3).forEach(u -> users.add(
                    new CommandPaletteSearchResponse.UserSearchResult(u.getId(), u.getName(), u.getEmail(), u.getRole().name())
            ));
        }

        // 4. Generate actions
        // Universal Actions
        actions.add(new CommandPaletteSearchResponse.ActionOption(
                "create_ticket", "Create Ticket...", "TICKET_ACTION", "create_ticket", null
        ));
        actions.add(new CommandPaletteSearchResponse.ActionOption(
                "view_dashboard", "View Dashboard", "NAVIGATION", "navigate", "/dashboard"
        ));
        actions.add(new CommandPaletteSearchResponse.ActionOption(
                "view_my_tickets", "View My Tickets", "NAVIGATION", "navigate", "/board?filter=mine"
        ));

        // Contextual Actions (If viewing a ticket)
        Pattern ticketUrlPattern = Pattern.compile("/tickets/(\\d+)");
        Matcher urlMatcher = ticketUrlPattern.matcher(location);
        if (urlMatcher.find()) {
            try {
                Long currentTicketId = Long.parseLong(urlMatcher.group(1));
                Optional<TicketEntity> currentOpt = ticketRepository.findById(currentTicketId);
                if (currentOpt.isPresent()) {
                    TicketEntity cur = currentOpt.get();
                    actions.add(new CommandPaletteSearchResponse.ActionOption(
                            "copy_link", "Copy Ticket Link", "TICKET_ACTION", "copy_link", "/tickets/" + cur.getId()
                    ));

                    // Allowed status transitions
                    for (TicketStatus ts : TicketStatus.values()) {
                        if (cur.getStatus().canTransitionTo(ts)) {
                            if (caller.role() != Role.CLIENT || ts == TicketStatus.CANCELLED) {
                                actions.add(new CommandPaletteSearchResponse.ActionOption(
                                        "set_status_" + ts.name().toLowerCase(),
                                        "Move to " + ts.name().replace("_", " "),
                                        "TICKET_ACTION",
                                        "set_status",
                                        ts.name()
                                ));
                            }
                        }
                    }

                    // Support/Admin contextual actions
                    if (caller.role() == Role.ADMIN || caller.role() == Role.SUPPORT) {
                        actions.add(new CommandPaletteSearchResponse.ActionOption(
                                "assign_to_me", "Assign to me", "TICKET_ACTION", "assign_to_me", cur.getId().toString()
                        ));
                        actions.add(new CommandPaletteSearchResponse.ActionOption(
                                "add_internal_note", "Add Internal Note...", "TICKET_ACTION", "add_internal_note", null
                        ));

                        for (TicketPriority tp : TicketPriority.values()) {
                            actions.add(new CommandPaletteSearchResponse.ActionOption(
                                    "set_priority_" + tp.name().toLowerCase(),
                                    "Change Priority to " + tp.name(),
                                    "TICKET_ACTION",
                                    "change_priority",
                                    tp.name()
                             ));
                        }
                    }
                }
            } catch (NumberFormatException ignored) {}
        }

        // Admin-only actions
        if (caller.role() == Role.ADMIN) {
            actions.add(new CommandPaletteSearchResponse.ActionOption(
                    "manage_products", "Manage Products", "ADMIN", "navigate", "/admin/products"
            ));
            actions.add(new CommandPaletteSearchResponse.ActionOption(
                    "update_user_role", "Update User Role...", "ADMIN", "update_user_role", null
            ));
        }

        return ResponseEntity.ok(new CommandPaletteSearchResponse(tickets, products, users, actions));
    }
}
