package org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

interface JpaProductRepository extends JpaRepository<ProductEntity, Long> {
    boolean existsByKey(String key);

    @Query("SELECT p FROM ProductEntity p WHERE " +
           "LOWER(p.name) LIKE %:query% OR LOWER(p.key) LIKE %:query%")
    List<ProductEntity> searchProducts(@Param("query") String query, org.springframework.data.domain.Pageable pageable);
}
