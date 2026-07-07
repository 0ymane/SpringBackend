package org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CommentRepository {

    private final JpaCommentRepository jpaRepository;

    CommentRepository(JpaCommentRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    public CommentEntity save(CommentEntity entity) {
        return jpaRepository.save(entity);
    }

    public Optional<CommentEntity> findById(Long id) {
        return jpaRepository.findById(id);
    }

    public List<CommentEntity> findByTicketId(Long ticketId) {
        return jpaRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    public void delete(CommentEntity entity) {
        jpaRepository.delete(entity);
    }
}
