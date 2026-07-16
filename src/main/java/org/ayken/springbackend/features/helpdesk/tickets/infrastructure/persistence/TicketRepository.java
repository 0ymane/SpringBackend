package org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TicketRepository {

    private final JpaTicketRepository jpaRepository;

    TicketRepository(JpaTicketRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    public TicketEntity save(TicketEntity entity) {
        return jpaRepository.save(entity);
    }

    public Optional<TicketEntity> findById(Long id) {
        return jpaRepository.findById(id);
    }

    public List<TicketEntity> findAll() {
        return jpaRepository.findAll();
    }

    public List<TicketEntity> findByProductId(Long productId) {
        return jpaRepository.findByProductId(productId);
    }

    public List<TicketMetadataProjection> findAllMetadata() {
        return jpaRepository.findAllMetadata();
    }

    public List<TicketEntity> searchTickets(String query, boolean isClient, Long callerId, Long excludeId, int limit) {
        return jpaRepository.searchTickets(
                query.toLowerCase(),
                isClient,
                callerId,
                excludeId,
                org.springframework.data.domain.PageRequest.of(0, limit)
        );
    }

    public void delete(TicketEntity entity) {
        jpaRepository.delete(entity);
    }
}
