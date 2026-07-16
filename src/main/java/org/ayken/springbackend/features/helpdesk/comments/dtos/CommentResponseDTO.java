package org.ayken.springbackend.features.helpdesk.comments.dtos;

import java.time.Instant;

public record CommentResponseDTO (
        Long id,
        String content,
        Long ticketId,
        Long authorId,
        Instant createdAt,
        Boolean isInternal
) {}
