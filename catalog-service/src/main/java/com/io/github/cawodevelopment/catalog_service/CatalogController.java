package com.io.github.cawodevelopment.catalog_service;

import com.io.github.cawodevelopment.catalog_service.dto.ProductCreateRequest;
import com.io.github.cawodevelopment.catalog_service.dto.ProductResponse;
import com.io.github.cawodevelopment.catalog_service.dto.ProductUpdateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/products")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(Pageable pageable) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(catalogService.getAllProducts(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(catalogService.getProductById(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> addProduct(@RequestBody ProductCreateRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(catalogService.addProduct(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @RequestBody ProductUpdateRequest request) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(catalogService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        catalogService.deleteProduct(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .build();
    }
}
