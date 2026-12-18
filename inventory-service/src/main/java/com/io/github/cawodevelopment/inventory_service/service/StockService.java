package com.io.github.cawodevelopment.inventory_service.service;

import com.io.github.cawodevelopment.inventory_service.dto.stock.StockRequest;
import com.io.github.cawodevelopment.inventory_service.dto.stock.StockResponse;
import com.io.github.cawodevelopment.inventory_service.entities.Stock;
import com.io.github.cawodevelopment.inventory_service.mappers.StockMapper;
import com.io.github.cawodevelopment.inventory_service.repositories.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final StockMapper stockMapper;

    public StockService(StockRepository stockRepository, StockMapper stockMapper) {
        this.stockRepository = stockRepository;
        this.stockMapper = stockMapper;
    }

    @Transactional(readOnly = true)
    public StockResponse getStockQuantityByProductId(Long productId) {
        Stock stock = stockRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product stock was not found"));
        return stockMapper.toStockResponse(stock);
    }

    @Transactional
    public StockResponse updateStockQuantityById(Long productId, StockRequest request) {
        if (productId == null || request == null || request.quantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product ID and non-negative quantity are required");
        }

        Stock stock = stockRepository.findById(productId)
                .orElseGet(() -> new Stock(productId, request.quantity(), LocalDateTime.now()));
        stock.setQuantity(request.quantity());
        stock.setUpdatedAt(LocalDateTime.now());

        Stock savedStock = stockRepository.save(stock);
        return stockMapper.toStockResponse(savedStock);
    }
}
