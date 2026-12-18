package com.io.github.cawodevelopment.order_service.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @GetMapping
    public ResponseEntity<String> getAllOrders() {
        return ResponseEntity
                .status(200)
                .body("orders");
    }

    @GetMapping("/{id}")
    public ResponseEntity<String> getOrderById(@PathVariable String id) {
        return ResponseEntity
                .status(200)
                .body("orders");
    }

    @PostMapping("/checkout")
    public ResponseEntity<String> runCheckout() {
        return ResponseEntity
                .status(200)
                .body("orders");
    }
}
