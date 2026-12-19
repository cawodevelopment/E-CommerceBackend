package com.io.github.cawodevelopment.order_service.controllers;

import com.io.github.cawodevelopment.order_service.dto.order.OrderResponse;
import com.io.github.cawodevelopment.order_service.dto.order.CheckoutRequest;
import jakarta.validation.Valid;
import com.io.github.cawodevelopment.order_service.services.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.io.github.cawodevelopment.order_service.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity
                .status(200)
                .body(orderService.getAllOrders(user.getUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long id) {
        return ResponseEntity
                .status(200)
                .body(orderService.getOrderById(user.getUserId(), id));
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> runCheckout(@AuthenticationPrincipal CustomUserDetails user, HttpServletRequest servletRequest, @Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity
                .status(200)
                .body(orderService.runCheckout(user.getUserId(), servletRequest.getHeader(HttpHeaders.AUTHORIZATION), request));
    }
}
