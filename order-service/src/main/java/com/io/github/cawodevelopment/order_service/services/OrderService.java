package com.io.github.cawodevelopment.order_service.services;

import com.io.github.cawodevelopment.order_service.dto.order.OrderResponse;
import com.io.github.cawodevelopment.order_service.dto.order.CheckoutRequest;
import com.io.github.cawodevelopment.order_service.dto.order.PaymentRequest;
import com.io.github.cawodevelopment.order_service.dto.inventory.ReservationRequest;
import com.io.github.cawodevelopment.order_service.entities.Order;
import com.io.github.cawodevelopment.order_service.entities.OrderItem;
import com.io.github.cawodevelopment.order_service.entities.OrderStatus;
import com.io.github.cawodevelopment.order_service.entities.Cart;
import com.io.github.cawodevelopment.order_service.entities.CartItem;
import com.io.github.cawodevelopment.order_service.mappers.OrderMapper;
import com.io.github.cawodevelopment.order_service.repositories.CartRepository;
import com.io.github.cawodevelopment.order_service.repositories.CartItemRepository;
import com.io.github.cawodevelopment.order_service.repositories.OrderItemRepository;
import com.io.github.cawodevelopment.order_service.repositories.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.time.LocalDateTime;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;
    private final RestClient restClient;
    private final RestClient catalogClient;
    private final RestClient inventoryClient;
    private final OrderMapper orderMapper = new OrderMapper();

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                        CartItemRepository cartItemRepository, OrderItemRepository orderItemRepository,
                        @Value("${payment.service.url:http://localhost:8080}") String paymentServiceUrl,
                        @Value("${catalog.service.url:http://localhost:8080}") String catalogServiceUrl,
                        @Value("${inventory.service.url:http://localhost:8080}") String inventoryServiceUrl) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
        this.restClient = RestClient.builder().baseUrl(paymentServiceUrl).build();
        this.catalogClient = RestClient.builder().baseUrl(catalogServiceUrl).build();
        this.inventoryClient = RestClient.builder().baseUrl(inventoryServiceUrl).build();
    }

    public List<OrderResponse> getAllOrders(Long userId) {
        return orderRepository.findAllByUserId(userId).stream().map(this::toResponse).toList();
    }

    public OrderResponse getOrderById(Long userId, Long id) {
        Order order = orderRepository.findByIdAndUserId(id, userId).orElseThrow(() -> new IllegalArgumentException("Order with ID " + id + " was not found for the current user"));
        return toResponse(order);
    }

    public OrderResponse runCheckout(Long userId, String bearerToken, CheckoutRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart was not found for the current user"));
        List<CartItem> cartItems = cartItemRepository.findAllByCartId(cart.getId());
        if (cartItems.isEmpty()) throw new IllegalArgumentException("Cannot complete checkout because the cart is empty");

        LocalDateTime now = LocalDateTime.now();
        List<ProductDetails> products = cartItems.stream().map(item -> catalogClient.get()
                .uri("/api/products/{id}", item.getProductId()).header(org.springframework.http.HttpHeaders.AUTHORIZATION, bearerToken)
                .retrieve().body(ProductDetails.class)).toList();
        int totalCents = 0;
        String currency = products.getFirst().currency();
        for (int i = 0; i < cartItems.size(); i++) {
            ProductDetails product = products.get(i);
            if (!product.active()) throw new IllegalArgumentException("Product with ID " + product.id() + " is unavailable");
            if (!currency.equals(product.currency())) throw new IllegalArgumentException("Checkout cannot include products priced in different currencies");
            totalCents = Math.addExact(totalCents, Math.multiplyExact(product.priceCents(), cartItems.get(i).getQuantity()));
        }
        Order order = new Order(null, userId, OrderStatus.PENDING, totalCents, currency, "", now, now);
        order = orderRepository.save(order);
        Long newOrderId = order.getId();
        List<OrderItem> items = java.util.stream.IntStream.range(0, cartItems.size()).mapToObj(i -> new OrderItem(null, newOrderId, cartItems.get(i).getProductId(), cartItems.get(i).getQuantity(), products.get(i).priceCents())).toList();
        orderItemRepository.saveAll(items);
        List<ReservationRequest> reservations = cartItems.stream()
                .map(item -> new ReservationRequest(newOrderId, item.getProductId(), item.getQuantity())).toList();
        List<ReservationRequest> reserved = new java.util.ArrayList<>();
        try {
            for (ReservationRequest reservation : reservations) {
                inventoryClient.post().uri("/internal/reservations").header(org.springframework.http.HttpHeaders.AUTHORIZATION, bearerToken)
                        .contentType(MediaType.APPLICATION_JSON).body(reservation).retrieve().toBodilessEntity();
                reserved.add(reservation);
            }
            restClient.post().uri("/internal/payments").contentType(MediaType.APPLICATION_JSON)
                    .body(new PaymentRequest(order.getId(), order.getTotalPriceCents(), order.getCurrency(), request.paymentMethodOrDefault()))
                    .retrieve().toBodilessEntity();
        } catch (RuntimeException failure) {
            for (ReservationRequest reservation : reserved) {
                try {
                    inventoryClient.post().uri("/internal/reservations/{orderId}/release", reservation.orderId())
                            .header(org.springframework.http.HttpHeaders.AUTHORIZATION, bearerToken)
                            .contentType(MediaType.APPLICATION_JSON).body(reservation).retrieve().toBodilessEntity();
                } catch (RuntimeException ignored) { }
            }
            throw failure;
        }
        order.setOrderStatus(OrderStatus.PAID);
        order.setUpdatedAt(LocalDateTime.now());
        order = orderRepository.save(order);
        cartItemRepository.deleteAll(cartItems);
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getId(), order.getOrderStatus(), order.getTotalPriceCents(), order.getCurrency(), order.getFailureReason(), order.getCreatedAt(), orderItemRepository.findAllByOrderId(order.getId()).stream().map(orderMapper::toOrderItemResponse).toList());
    }

    private record ProductDetails(Long id, int priceCents, String currency, boolean active) {}
}
