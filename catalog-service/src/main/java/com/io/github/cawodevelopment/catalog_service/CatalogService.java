
package com.io.github.cawodevelopment.catalog_service;

import com.io.github.cawodevelopment.catalog_service.dto.ProductCreateRequest;
import com.io.github.cawodevelopment.catalog_service.dto.ProductResponse;
import com.io.github.cawodevelopment.catalog_service.dto.ProductUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class CatalogService {

    private final CatalogRepository catalogRepository;
    private final ProductMapper productMapper;

    public CatalogService(CatalogRepository catalogRepository, ProductMapper productMapper) {
        this.catalogRepository = catalogRepository;
        this.productMapper = productMapper;
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return catalogRepository.findAll(pageable)
                .map(productMapper::toProductResponse);
    }

    public ProductResponse getProductById(Long id) {
        Product product = catalogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product with ID " + id + " was not found"));

        return productMapper.toProductResponse(product);
    }

    public ProductResponse addProduct(ProductCreateRequest request) {
        Product product = productMapper.createRequestToProduct(request);

        Product savedProduct = catalogRepository.save(product);

        return productMapper.toProductResponse(savedProduct);
    }

    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {
        Product product = catalogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product with ID " + id + " was not found"));

        Product updatedProduct = productMapper.updateRequestToProduct(product, request);

        catalogRepository.save(updatedProduct);

        return productMapper.toProductResponse(updatedProduct);
    }

    public void deleteProduct(Long id) {
        if (!catalogRepository.existsById(id)) {
            throw new RuntimeException("Product with ID " + id + " was not found");
        }

        catalogRepository.deleteById(id);
    }
}
