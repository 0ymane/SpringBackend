package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface JpaTicketRepository extends JpaRepository<TicketEntity, Long> {
    List<TicketEntity> findByProductId(Long productId);
}
