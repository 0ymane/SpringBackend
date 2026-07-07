package org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface JpaProductRepository extends JpaRepository<ProductEntity, Long> {
    boolean existsByKey(String key);
}
