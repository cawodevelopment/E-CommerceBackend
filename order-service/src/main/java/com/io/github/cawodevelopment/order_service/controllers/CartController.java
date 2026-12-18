package com.io.github.cawodevelopment.order_service.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @GetMapping
    public ResponseEntity<String> getCartItems() {
        return ResponseEntity
                .status(200)
                .body("cart");
    }

    @PostMapping("/items")
    public ResponseEntity<String> addItemToCart(@PathVariable Long product_id) {
        return ResponseEntity
                .status(200)
                .body("cart");
    }

    @PostMapping("/items/{product_id}")
    public ResponseEntity<String> removeItemFromCart(@PathVariable Long product_id) {
        return ResponseEntity
                .status(200)
                .body("cart");
    }
}
