
package com.io.github.cawodevelopment.catalog_service;

import com.io.github.cawodevelopment.catalog_service.dto.ProductCreateRequest;
import com.io.github.cawodevelopment.catalog_service.dto.ProductResponse;
import com.io.github.cawodevelopment.catalog_service.dto.ProductUpdateRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ProductMapper {

    public ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPriceCents(),
                product.getCurrency(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public Product createRequestToProduct(ProductCreateRequest request) {
        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPriceCents(request.priceCents());
        product.setCurrency(request.currency());
        product.setActive(true);
        product.setCreatedAt(LocalDate.now());
        product.setUpdatedAt(LocalDate.now());

        return product;
    }

    public Product updateRequestToProduct(Product product, ProductUpdateRequest request) {
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPriceCents(request.priceCents());
        product.setCurrency(request.currency());
        product.setUpdatedAt(LocalDate.now());

        return product;
    }
}
