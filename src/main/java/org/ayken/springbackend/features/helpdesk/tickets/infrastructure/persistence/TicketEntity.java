package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import org.ayken.springbackend.features.helpdesk.tickets.exceptions.InvalidStatusTransitionException;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketPriority;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketType;

import java.time.Instant;

@Getter
@Entity
@Table(name = "tickets")
public class TicketEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_type", nullable = false)
    private TicketType type;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "assignee_id", nullable = true)
    private Long assigneeId;

    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TicketEntity() {}

    public TicketEntity(
            String title, String description, TicketPriority priority, TicketType type,
            Long productId, Long reporterId
    ) {
        this.title = title;
        this.description = description;
        this.status = TicketStatus.OPEN;
        this.priority = priority;
        this.type = type;
        this.productId = productId;
        this.reporterId = reporterId;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void changeStatus(TicketStatus newStatus) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new InvalidStatusTransitionException(this.status, newStatus);
        }
        this.status = newStatus;
    }

    public void update(
            String title, String description,
            TicketPriority priority, TicketType type,
            Long assigneeId
    ) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.type = type;
        this.assigneeId = assigneeId;
    }
}
