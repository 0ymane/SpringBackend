package org.ayken.springbackend.features.helpdesk.products.actions;

import org.ayken.springbackend.features.helpdesk.products.dtos.ProductResponseDTO;
import org.ayken.springbackend.features.helpdesk.products.dtos.UpdateProductRequestDTO;
import org.ayken.springbackend.features.helpdesk.products.exceptions.ProductNotFoundException;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductEntity;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductRepository;
import org.springframework.stereotype.Component;

@Component
public final class UpdateProductAction {

    private final ProductRepository productRepository;

    public UpdateProductAction(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponseDTO execute(Long id, UpdateProductRequestDTO request) {
        ProductEntity entity = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        entity.rename(request.name());
        entity.changeDescription(request.description());
        productRepository.save(entity);

        return new ProductResponseDTO(
                entity.getId(),
                entity.getName(),
                entity.getKey(),
                entity.getDescription(),
                entity.getCreatedAt()
        );
    }
}
