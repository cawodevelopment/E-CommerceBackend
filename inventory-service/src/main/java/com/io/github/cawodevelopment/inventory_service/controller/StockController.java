package com.io.github.cawodevelopment.inventory_service.controller;

import com.io.github.cawodevelopment.inventory_service.dto.stock.StockRequest;
import com.io.github.cawodevelopment.inventory_service.dto.stock.StockResponse;
import com.io.github.cawodevelopment.inventory_service.service.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/{product_id}")
    public ResponseEntity<StockResponse> getStockQuantityByProductId(
            @PathVariable("product_id") Long productId
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(stockService.getStockQuantityByProductId(productId));
    }

    @PutMapping("/{product_id}")
    public ResponseEntity<StockResponse> updateStockQuantityById(
            @PathVariable("product_id") Long productId,
            @RequestBody StockRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(stockService.updateStockQuantityById(productId, request));
    }
}
