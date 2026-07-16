package org.ayken.springbackend.features.helpdesk.tickets.web;

import jakarta.validation.Valid;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.helpdesk.tickets.actions.*;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.*;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketPriority;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TicketController {

    private final CreateTicketAction createTicketAction;
    private final GetTicketAction getTicketAction;
    private final ListTicketsAction listTicketsAction;
    private final UpdateTicketAction updateTicketAction;
    private final DeleteTicketAction deleteTicketAction;
    private final TransitionTicketStatusAction transitionTicketStatusAction;
    private final GetTicketTimelineAction getTicketTimelineAction;

    public TicketController(
            CreateTicketAction createTicketAction,
            GetTicketAction getTicketAction,
            ListTicketsAction listTicketsAction,
            UpdateTicketAction updateTicketAction,
            DeleteTicketAction deleteTicketAction,
            TransitionTicketStatusAction transitionTicketStatusAction,
            GetTicketTimelineAction getTicketTimelineAction
    ) {
        this.createTicketAction = createTicketAction;
        this.getTicketAction = getTicketAction;
        this.listTicketsAction = listTicketsAction;
        this.updateTicketAction = updateTicketAction;
        this.deleteTicketAction = deleteTicketAction;
        this.transitionTicketStatusAction = transitionTicketStatusAction;
        this.getTicketTimelineAction = getTicketTimelineAction;
    }

    @PostMapping("/products/{productId}/tickets")
    public ResponseEntity<TicketResponseDTO> create(
            @PathVariable Long productId,
            @Valid @RequestBody CreateTicketRequestDTO request,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {

        assert caller != null;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createTicketAction.execute(request, productId, caller));
    }

    @GetMapping("/products/{productId}/tickets")
    public ResponseEntity<List<TicketResponseDTO>> list(
            @PathVariable Long productId,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) TicketType type,
            @RequestParam(required = false) Long assigneeId,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        return ResponseEntity.ok(
                listTicketsAction.execute(productId, status, priority, type, assigneeId, caller)
        );
    }

    @GetMapping("/tickets/{id}")
    public ResponseEntity<TicketResponseDTO> get(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        return ResponseEntity.ok(getTicketAction.execute(id, caller));
    }

    @PutMapping("/tickets/{id}")
    public ResponseEntity<TicketResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketRequestDTO request,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        return ResponseEntity.ok(updateTicketAction.execute(id, request, caller));
    }

    @DeleteMapping("/tickets/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        deleteTicketAction.execute(id, caller);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/tickets/{id}/status")
    public ResponseEntity<TicketResponseDTO> transitionStatus(
            @PathVariable Long id,
            @Valid @RequestBody TransitionStatusRequestDTO request,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        return ResponseEntity.ok(
                transitionTicketStatusAction.execute(id, request.status(), caller)
        );
    }

    @GetMapping("/tickets/{id}/timeline")
    public ResponseEntity<List<TimelineItemDTO>> getTimeline(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        return ResponseEntity.ok(getTicketTimelineAction.execute(id, caller));
    }
}
