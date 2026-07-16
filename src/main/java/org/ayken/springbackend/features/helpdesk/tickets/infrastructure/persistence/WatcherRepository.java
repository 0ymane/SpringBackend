package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatcherRepository extends JpaRepository<WatcherEntity, Long> {
    List<WatcherEntity> findByTicketId(Long ticketId);
    Optional<WatcherEntity> findByTicketIdAndUserId(Long ticketId, Long userId);
    boolean existsByTicketIdAndUserId(Long ticketId, Long userId);
}
