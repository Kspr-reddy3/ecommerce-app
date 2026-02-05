package com.ecommerce.controllers;

import com.ecommerce.dto.AddCartItemRequest;
import com.ecommerce.dto.CartDto;
import com.ecommerce.dto.CartItemDto;
import com.ecommerce.dto.UpdateCartItemRequest;
import com.ecommerce.entities.CartItem;
import com.ecommerce.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    // Get user's cart
    @GetMapping("/{userId}")
    public ResponseEntity<CartDto> getCart(@PathVariable Long userId) {
        CartDto dto = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(dto);
    }

    // Add item
    @PostMapping("/{userId}/items")
    public ResponseEntity<CartItemDto> addItem(@PathVariable Long userId,
                                               @RequestBody AddCartItemRequest request) {

        CartItem item = cartService.addItemToCart(userId, request);

        CartItemDto dto = CartItemDto.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .itemPrice(item.getItemPrice())
                .build();

        return ResponseEntity.ok(dto);
    }

    // Update item quantity
    @PutMapping("/{userId}/items/{itemId}")
    public ResponseEntity<CartItemDto> updateItem(@PathVariable Long userId,
                                                  @PathVariable Long itemId,
                                                  @RequestBody UpdateCartItemRequest request) {
        CartItem item = cartService.updateCartItem(userId, itemId, request.getQuantity());

        CartItemDto dto = CartItemDto.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .itemPrice(item.getItemPrice())
                .build();

        return ResponseEntity.ok(dto);
    }

    // Remove item
    @DeleteMapping("/{userId}/items/{itemId}")
    public ResponseEntity<Void> removeItem(@PathVariable Long userId,
                                           @PathVariable Long itemId) {
        cartService.removeCartItem(userId, itemId);
        return ResponseEntity.noContent().build();
    }

    // Clear cart
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}
