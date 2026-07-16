package org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

    private final JpaProductRepository jpaRepository;

    ProductRepository(JpaProductRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    public ProductEntity save(ProductEntity entity) {
        return jpaRepository.save(entity);
    }

    public Optional<ProductEntity> findById(Long id) {
        return jpaRepository.findById(id);
    }

    public List<ProductEntity> findAll() {
        return jpaRepository.findAll();
    }

    public boolean existsByKey(String key) {
        return jpaRepository.existsByKey(key);
    }

    public List<ProductEntity> searchProducts(String query, int limit) {
        return jpaRepository.searchProducts(
                query.toLowerCase(),
                org.springframework.data.domain.PageRequest.of(0, limit)
        );
    }

    public void delete(ProductEntity entity) {
        jpaRepository.delete(entity);
    }
}
