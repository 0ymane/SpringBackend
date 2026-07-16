package org.ayken.springbackend.features.helpdesk.comments.web;

import jakarta.validation.Valid;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.helpdesk.comments.actions.CreateCommentAction;
import org.ayken.springbackend.features.helpdesk.comments.actions.DeleteCommentAction;
import org.ayken.springbackend.features.helpdesk.comments.actions.ListCommentsAction;
import org.ayken.springbackend.features.helpdesk.comments.dtos.CommentResponseDTO;
import org.ayken.springbackend.features.helpdesk.comments.dtos.CreateCommentRequestDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CommentController {

    private final CreateCommentAction createCommentAction;
    private final ListCommentsAction listCommentsAction;
    private final DeleteCommentAction deleteCommentAction;

    public CommentController(
            CreateCommentAction createCommentAction,
            ListCommentsAction listCommentsAction,
            DeleteCommentAction deleteCommentAction
    ) {
        this.createCommentAction = createCommentAction;
        this.listCommentsAction = listCommentsAction;
        this.deleteCommentAction = deleteCommentAction;
    }

    @PostMapping("/tickets/{ticketId}/comments")
    public ResponseEntity<CommentResponseDTO> create(
            @PathVariable Long ticketId,
            @Valid @RequestBody CreateCommentRequestDTO request,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createCommentAction.execute(request, ticketId, caller));
    }

    @GetMapping("/tickets/{ticketId}/comments")
    public ResponseEntity<List<CommentResponseDTO>> list(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        return ResponseEntity.ok(listCommentsAction.execute(ticketId, caller));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        assert caller != null;
        deleteCommentAction.execute(id, caller);
        return ResponseEntity.noContent().build();
    }
}
