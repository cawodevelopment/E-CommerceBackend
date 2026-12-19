package com.io.github.cawodevelopment.order_service.services;

import com.io.github.cawodevelopment.order_service.dto.cart.AddCartItemRequest;
import com.io.github.cawodevelopment.order_service.dto.cart.CartResponse;
import com.io.github.cawodevelopment.order_service.dto.cart.CartItemResponse;
import com.io.github.cawodevelopment.order_service.entities.Cart;
import com.io.github.cawodevelopment.order_service.entities.CartItem;
import com.io.github.cawodevelopment.order_service.mappers.CartMapper;
import com.io.github.cawodevelopment.order_service.repositories.CartItemRepository;
import com.io.github.cawodevelopment.order_service.repositories.CartRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CartMapper cartMapper = new CartMapper();

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    public List<CartItemResponse> getCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .map(cart -> cartItemRepository.findAllByCartId(cart.getId()).stream().map(cartMapper::toCartItemResponse).toList())
                .orElseGet(List::of);
    }

    public CartResponse addItemToCart(Long userId, AddCartItemRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(new Cart(null, userId, LocalDateTime.now())));
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), request.productId())
                .map(existing -> { existing.setQuantity(existing.getQuantity() + request.quantity()); return existing; })
                .orElseGet(() -> cartMapper.toCartItem(request, cart.getId()));
        cartItemRepository.save(item);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return cartMapper.toCartResponse(cart, cartItemRepository.findAllByCartId(cart.getId()));
    }

    public CartResponse removeItemFromCart(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(() -> new IllegalArgumentException("Cart was not found for the current user"));
        cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).ifPresent(cartItemRepository::delete);
        return cartMapper.toCartResponse(cart, cartItemRepository.findAllByCartId(cart.getId()));
    }
}
