package org.ayken.springbackend.features.helpdesk.tickets.dtos;

import java.time.Instant;

public record TimelineItemDTO(
        Long id,
        String type, // "COMMENT" or "EVENT"
        String content,
        Long authorId,
        String authorName,
        Instant createdAt,
        Boolean isInternal
) {}
