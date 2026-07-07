package org.ayken.springbackend.features.helpdesk.products.actions;

import org.ayken.springbackend.features.helpdesk.products.dtos.ProductResponseDTO;
import org.ayken.springbackend.features.helpdesk.products.exceptions.ProductNotFoundException;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductEntity;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductRepository;
import org.springframework.stereotype.Component;

@Component
public final class GetProductAction {

    private final ProductRepository productRepository;

    public GetProductAction(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponseDTO execute(Long id) {
        ProductEntity entity = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return new ProductResponseDTO(
                entity.getId(),
                entity.getName(),
                entity.getKey(),
                entity.getDescription(),
                entity.getCreatedAt()
        );
    }
}
