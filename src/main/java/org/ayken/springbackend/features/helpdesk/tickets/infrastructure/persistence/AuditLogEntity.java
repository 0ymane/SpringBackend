package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.Instant;

@Getter
@Entity
@Table(name = "audit_logs")
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_id", nullable = true)
    private Long ticketId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", referencedColumnName = "id", insertable = false, updatable = false)
    @org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
    private TicketEntity ticket;

    @Column(name = "user_id", nullable = false)
    private Long userId; // Operator

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    @org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
    private org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity user;

    @Column(name = "action_type", nullable = false)
    private String actionType; // UPDATE_STATUS, REASSIGN, CHANGE_ROLE

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AuditLogEntity() {}

    public AuditLogEntity(Long ticketId, Long userId, String actionType, String description) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.actionType = actionType;
        this.description = description;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
