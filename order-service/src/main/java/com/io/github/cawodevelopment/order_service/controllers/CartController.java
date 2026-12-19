package com.io.github.cawodevelopment.order_service.controllers;

import com.io.github.cawodevelopment.order_service.dto.cart.CartItemResponse;
import com.io.github.cawodevelopment.order_service.dto.cart.CartResponse;
import com.io.github.cawodevelopment.order_service.dto.cart.AddCartItemRequest;
import jakarta.validation.Valid;
import com.io.github.cawodevelopment.order_service.services.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.io.github.cawodevelopment.order_service.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> getCart(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity
                .status(200)
                .body(cartService.getCart(user.getUserId()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItemToCart(@AuthenticationPrincipal CustomUserDetails user, @Valid @RequestBody AddCartItemRequest request) {
        return ResponseEntity
                .status(200)
                .body(cartService.addItemToCart(user.getUserId(), request));
    }

    @PostMapping("/items/{product_id}")
    public ResponseEntity<CartResponse> removeItemFromCart(@AuthenticationPrincipal CustomUserDetails user, @PathVariable("product_id") Long productId) {
        return ResponseEntity
                .status(200)
                .body(cartService.removeItemFromCart(user.getUserId(), productId));
    }
}
