package org.ayken.springbackend.features.helpdesk.products.web;

import jakarta.validation.Valid;
import org.ayken.springbackend.features.helpdesk.products.actions.*;
import org.ayken.springbackend.features.helpdesk.products.dtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final CreateProductAction createProductAction;
    private final GetProductAction getProductAction;
    private final ListProductsAction listProductsAction;
    private final UpdateProductAction updateProductAction;
    private final DeleteProductAction deleteProductAction;

    public ProductController(
            CreateProductAction createProductAction,
            GetProductAction getProductAction,
            ListProductsAction listProductsAction,
            UpdateProductAction updateProductAction,
            DeleteProductAction deleteProductAction
    ) {
        this.createProductAction = createProductAction;
        this.getProductAction = getProductAction;
        this.listProductsAction = listProductsAction;
        this.updateProductAction = updateProductAction;
        this.deleteProductAction = deleteProductAction;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDTO> create(@Valid @RequestBody CreateProductRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createProductAction.execute(request));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> list() {
        return ResponseEntity.ok(listProductsAction.execute());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> get(@PathVariable Long id) {
        return ResponseEntity.ok(getProductAction.execute(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequestDTO request
    ) {
        return ResponseEntity.ok(updateProductAction.execute(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteProductAction.execute(id);
        return ResponseEntity.noContent().build();
    }
}
