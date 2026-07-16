package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "ticket_watchers", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"ticket_id", "user_id"})
})
public class WatcherEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_id", nullable = false)
    private Long ticketId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", referencedColumnName = "id", insertable = false, updatable = false)
    @org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
    private TicketEntity ticket;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    @org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
    private org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity user;

    protected WatcherEntity() {}

    public WatcherEntity(Long ticketId, Long userId) {
        this.ticketId = ticketId;
        this.userId = userId;
    }
}
