package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

interface JpaTicketRepository extends JpaRepository<TicketEntity, Long> {
    List<TicketEntity> findByProductId(Long productId);

    @Query("SELECT t.status as status, t.priority as priority, t.type as type, " +
           "t.productId as productId, t.createdAt as createdAt, t.updatedAt as updatedAt " +
           "FROM TicketEntity t")
    List<TicketMetadataProjection> findAllMetadata();

    @Query("SELECT t FROM TicketEntity t WHERE " +
           "(:isClient = false OR t.reporterId = :callerId) AND " +
           "(:excludeId IS NULL OR t.id <> :excludeId) AND " +
           "(LOWER(t.title) LIKE %:query% OR LOWER(t.description) LIKE %:query%)")
    List<TicketEntity> searchTickets(
            @Param("query") String query,
            @Param("isClient") boolean isClient,
            @Param("callerId") Long callerId,
            @Param("excludeId") Long excludeId,
            org.springframework.data.domain.Pageable pageable
    );
}
