package org.ayken.springbackend.features.helpdesk.tickets.actions;

import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence.CommentRepository;
import org.ayken.springbackend.features.helpdesk.tickets.dtos.TimelineItemDTO;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.AuditLogRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public final class GetTicketTimelineAction {

    private final AuditLogRepository auditLogRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public GetTicketTimelineAction(
            AuditLogRepository auditLogRepository,
            CommentRepository commentRepository,
            UserRepository userRepository
    ) {
        this.auditLogRepository = auditLogRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    public List<TimelineItemDTO> execute(Long ticketId, AuthenticatedUser caller) {
        var logs = auditLogRepository.findByTicketIdOrderByCreatedAtDesc(ticketId);
        var comments = commentRepository.findByTicketId(ticketId).stream()
                .filter(c -> !c.isInternal() || caller.role() != Role.CLIENT)
                .toList();

        List<Long> userIds = new ArrayList<>();
        logs.forEach(log -> {
            if (log.getUserId() != null) userIds.add(log.getUserId());
        });
        comments.forEach(comment -> {
            if (comment.getAuthorId() != null) userIds.add(comment.getAuthorId());
        });

        List<Long> uniqueUserIds = userIds.stream().distinct().toList();
        Map<Long, String> userNames = userRepository.findAllById(uniqueUserIds).stream()
                .collect(Collectors.toMap(
                        UserEntity::getId,
                        u -> u.getName() != null ? u.getName() : u.getEmail(),
                        (a, b) -> a
                ));

        List<TimelineItemDTO> timeline = new ArrayList<>();

        // Add audit log events
        logs.forEach(log -> {
            timeline.add(new TimelineItemDTO(
                    log.getId(),
                    "EVENT",
                    log.getDescription(),
                    log.getUserId(),
                    userNames.getOrDefault(log.getUserId(), "System"),
                    log.getCreatedAt(),
                    false
            ));
        });

        // Add comments, filtered by role permissions
        comments.forEach(comment -> {
            timeline.add(new TimelineItemDTO(
                    comment.getId(),
                    "COMMENT",
                    comment.getContent(),
                    comment.getAuthorId(),
                    userNames.getOrDefault(comment.getAuthorId(), "Unknown"),
                    comment.getCreatedAt(),
                    comment.isInternal()
            ));
        });

        // Sort chronologically (earliest to latest)
        timeline.sort(Comparator.comparing(TimelineItemDTO::createdAt));

        return timeline;
    }
}
