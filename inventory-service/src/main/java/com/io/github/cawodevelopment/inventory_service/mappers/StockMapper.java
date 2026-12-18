package com.io.github.cawodevelopment.inventory_service.mappers;

import com.io.github.cawodevelopment.inventory_service.dto.stock.StockResponse;
import com.io.github.cawodevelopment.inventory_service.entities.Stock;
import org.springframework.stereotype.Component;

@Component
public class StockMapper {
    public StockResponse toStockResponse(Stock stock) {
        return new StockResponse(
                stock.getProductId(),
                stock.getQuantity(),
                stock.getUpdatedAt()
        );
    }
}
