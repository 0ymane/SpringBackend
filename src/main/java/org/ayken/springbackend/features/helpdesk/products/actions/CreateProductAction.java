package org.ayken.springbackend.features.helpdesk.products.actions;


import org.ayken.springbackend.features.helpdesk.products.dtos.CreateProductRequestDTO;
import org.ayken.springbackend.features.helpdesk.products.dtos.ProductResponseDTO;
import org.ayken.springbackend.features.helpdesk.products.exceptions.DuplicateProductKeyException;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductEntity;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductRepository;
import org.springframework.stereotype.Component;

@Component
public final class CreateProductAction {

    private final ProductRepository productRepository;

    public CreateProductAction(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponseDTO execute(CreateProductRequestDTO request) {
        if (productRepository.existsByKey(request.key())) {
            throw new DuplicateProductKeyException(request.key());
        }

        ProductEntity entity = productRepository.save(
                new ProductEntity(request.name(), request.key(), request.description())
        );

        return new ProductResponseDTO(
                entity.getId(),
                entity.getName(),
                entity.getKey(),
                entity.getDescription(),
                entity.getCreatedAt()
        );
    }
}
