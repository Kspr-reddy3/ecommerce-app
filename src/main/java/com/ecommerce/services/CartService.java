package com.ecommerce.services;

import com.ecommerce.dto.AddCartItemRequest;
import com.ecommerce.dto.CartDto;
import com.ecommerce.entities.CartItem;


public interface CartService {
    CartItem addItemToCart(Long userId, AddCartItemRequest request);
    CartItem updateCartItem(Long userId, Long itemId, int quantity);
    void removeCartItem(Long userId, Long itemId);
    void clearCart(Long userId);
    CartDto getCartByUserId(Long userId);

}
