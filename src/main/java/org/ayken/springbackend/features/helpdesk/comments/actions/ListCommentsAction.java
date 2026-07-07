package org.ayken.springbackend.features.helpdesk.comments.actions;

import org.ayken.springbackend.features.helpdesk.comments.dtos.CommentResponseDTO;
import org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence.CommentRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public final class ListCommentsAction {

    private final CommentRepository commentRepository;

    public ListCommentsAction(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public List<CommentResponseDTO> execute(Long ticketId) {
        return commentRepository.findByTicketId(ticketId).stream()
                .map(e -> new CommentResponseDTO(
                        e.getId(), e.getContent(),
                        e.getTicketId(), e.getAuthorId(),
                        e.getCreatedAt()
                ))
                .toList();
    }
}
