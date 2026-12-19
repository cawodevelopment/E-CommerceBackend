package com.io.github.cawodevelopment.order_service.mappers;

import com.io.github.cawodevelopment.order_service.dto.order.OrderItemResponse;
import com.io.github.cawodevelopment.order_service.dto.order.OrderResponse;
import com.io.github.cawodevelopment.order_service.dto.order.OrderSummaryResponse;
import com.io.github.cawodevelopment.order_service.entities.Order;
import com.io.github.cawodevelopment.order_service.entities.OrderItem;

import java.util.List;

public class OrderMapper {
    public OrderResponse toOrderResponse(Order order, List<OrderItem> items) {
        return new OrderResponse(order.getId(), order.getOrderStatus(), order.getTotalPriceCents(), order.getCurrency(), order.getFailureReason(), order.getCreatedAt(), items.stream().map(this::toOrderItemResponse).toList());
    }

    public OrderSummaryResponse toOrderSummaryResponse(Order order) {
        return new OrderSummaryResponse(order.getId(), order.getOrderStatus(), order.getTotalPriceCents(), order.getCurrency(), order.getCreatedAt());
    }

    public OrderItemResponse toOrderItemResponse(OrderItem item) {
        return new OrderItemResponse(item.getProductId(), item.getQuantity(), item.getUnitPriceCents());
    }
}
