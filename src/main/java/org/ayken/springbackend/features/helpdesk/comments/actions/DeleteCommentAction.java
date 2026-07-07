package org.ayken.springbackend.features.helpdesk.comments.actions;

import org.ayken.springbackend.core.exceptions.InsufficientPermissionsException;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.comments.exceptions.CommentNotFoundException;
import org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence.CommentEntity;
import org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence.CommentRepository;
import org.springframework.stereotype.Component;

@Component
public final class DeleteCommentAction {

    private final CommentRepository commentRepository;

    public DeleteCommentAction(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public void execute(Long id, AuthenticatedUser caller) {
        CommentEntity entity = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException(id));

        if (!entity.getAuthorId().equals(caller.id()) && caller.role() != Role.ADMIN) {
            throw new InsufficientPermissionsException();
        }

        commentRepository.delete(entity);
    }
}
