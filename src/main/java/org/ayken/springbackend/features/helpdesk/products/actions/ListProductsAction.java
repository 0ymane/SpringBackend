package org.ayken.springbackend.features.helpdesk.products.actions;

import org.ayken.springbackend.features.helpdesk.products.dtos.ProductResponseDTO;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public final class ListProductsAction {

    private final ProductRepository productRepository;

    public ListProductsAction(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponseDTO> execute() {
        return productRepository.findAll().stream()
                .map(entity -> new ProductResponseDTO(
                        entity.getId(),
                        entity.getName(),
                        entity.getKey(),
                        entity.getDescription(),
                        entity.getCreatedAt()
                ))
                .toList();
    }
}
