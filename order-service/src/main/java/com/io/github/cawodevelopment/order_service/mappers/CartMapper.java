package com.io.github.cawodevelopment.order_service.mappers;

import com.io.github.cawodevelopment.order_service.dto.cart.AddCartItemRequest;
import com.io.github.cawodevelopment.order_service.dto.cart.CartItemResponse;
import com.io.github.cawodevelopment.order_service.dto.cart.CartResponse;
import com.io.github.cawodevelopment.order_service.entities.Cart;
import com.io.github.cawodevelopment.order_service.entities.CartItem;
import java.util.List;

public class CartMapper {
    public CartResponse toCartResponse(Cart cart, List<CartItem> items) {
        return new CartResponse(cart.getId(), items.stream().map(this::toCartItemResponse).toList());
    }

    public CartItemResponse toCartItemResponse(CartItem item) {
        return new CartItemResponse(item.getProductId(), item.getQuantity());
    }

    public CartItem toCartItem(AddCartItemRequest request, Long cartId) {
        return new CartItem(null, request.productId(), cartId, request.quantity());
    }
}
