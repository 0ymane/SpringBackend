package org.ayken.springbackend.features.helpdesk.comments.actions;

import org.ayken.springbackend.core.utils.HtmlSanitizer;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.ayken.springbackend.features.helpdesk.comments.dtos.CommentResponseDTO;
import org.ayken.springbackend.features.helpdesk.comments.dtos.CreateCommentRequestDTO;
import org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence.CommentEntity;
import org.ayken.springbackend.features.helpdesk.comments.infrastructure.persistence.CommentRepository;
import org.ayken.springbackend.features.helpdesk.tickets.exceptions.TicketNotFoundException;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.WatcherEntity;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.WatcherRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class CreateCommentAction {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final WatcherRepository watcherRepository;

    public CreateCommentAction(
            CommentRepository commentRepository,
            TicketRepository ticketRepository,
            UserRepository userRepository,
            WatcherRepository watcherRepository
    ) {
        this.commentRepository = commentRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.watcherRepository = watcherRepository;
    }

    @Transactional
    public CommentResponseDTO execute(CreateCommentRequestDTO request, Long ticketId, AuthenticatedUser caller) {
        ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        boolean isInternal = request.isInternal() != null && request.isInternal();
        if (caller.role() == Role.CLIENT) {
            isInternal = false;
        }

        String sanitizedContent = HtmlSanitizer.sanitize(request.content());

        CommentEntity entity = commentRepository.save(
                new CommentEntity(sanitizedContent, ticketId, caller.id(), isInternal)
        );

        // Mentions parsing
        Matcher matcher = Pattern.compile("@([a-zA-Z0-9_.-]+)").matcher(sanitizedContent);
        while (matcher.find()) {
            String mention = matcher.group(1).toLowerCase();
            List<UserEntity> possibleUsers = userRepository.searchMentions(mention);
            for (UserEntity user : possibleUsers) {
                String userNameClean = user.getName() != null ? user.getName().replace(" ", "").toLowerCase() : "";
                String userEmailClean = user.getEmail().toLowerCase();
                if (userNameClean.equals(mention) || userEmailClean.contains(mention)) {
                    if (!watcherRepository.existsByTicketIdAndUserId(ticketId, user.getId())) {
                        watcherRepository.save(new WatcherEntity(ticketId, user.getId()));
                    }
                }
            }
        }

        // Auto watcher
        if (!watcherRepository.existsByTicketIdAndUserId(ticketId, caller.id())) {
            watcherRepository.save(new WatcherEntity(ticketId, caller.id()));
        }

        return new CommentResponseDTO(
                entity.getId(),
                entity.getContent(),
                entity.getTicketId(),
                entity.getAuthorId(),
                entity.getCreatedAt(),
                entity.isInternal()
        );
    }
}
