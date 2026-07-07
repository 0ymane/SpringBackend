package org.ayken.springbackend.features.helpdesk.comments.actions;

import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.helpdesk.comments.dtos.CommentResponseDTO;
import org.ayken.springbackend.features.helpdesk.comments.dtos.CreateCommentRequestDTO;
import org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence.CommentEntity;
import org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence.CommentRepository;
import org.ayken.springbackend.features.helpdesk.tickets.exceptions.TicketNotFoundException;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.springframework.stereotype.Component;

@Component
public final class CreateCommentAction {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;

    public CreateCommentAction(CommentRepository commentRepository, TicketRepository ticketRepository) {
        this.commentRepository = commentRepository;
        this.ticketRepository = ticketRepository;
    }

    public CommentResponseDTO execute(CreateCommentRequestDTO request, Long ticketId, AuthenticatedUser caller) {
        ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        CommentEntity entity = commentRepository.save(
                new CommentEntity(request.content(), ticketId, caller.id())
        );

        return new CommentResponseDTO(
                entity.getId(),
                entity.getContent(),
                entity.getTicketId(),
                entity.getAuthorId(),
                entity.getCreatedAt()
        );
    }
}
