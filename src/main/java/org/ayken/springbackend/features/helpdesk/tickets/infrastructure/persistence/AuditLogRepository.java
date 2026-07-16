package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
    List<AuditLogEntity> findByTicketIdOrderByCreatedAtDesc(Long ticketId);
}
