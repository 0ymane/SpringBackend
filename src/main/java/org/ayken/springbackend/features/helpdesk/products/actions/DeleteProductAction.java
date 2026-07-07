package org.ayken.springbackend.features.helpdesk.products.actions;

import org.ayken.springbackend.features.helpdesk.products.exceptions.ProductNotFoundException;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductRepository;
import org.springframework.stereotype.Component;

@Component
public final class DeleteProductAction {

    private final ProductRepository productRepository;

    public DeleteProductAction(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(Long id) {
        var entity = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        productRepository.delete(entity);
    }
}
