package com.ecommerce.services.impl;

import com.ecommerce.dto.*;
import com.ecommerce.entities.*;
import com.ecommerce.repositories.CartItemRepository;
import com.ecommerce.repositories.CartRepository;
import com.ecommerce.repositories.ProductRepository;
import com.ecommerce.repositories.UserRepository;
import com.ecommerce.services.CartService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service

public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public CartDto getCartByUserId(Long userId) {
        Cart cart = cartRepository.findByUserId(userId).orElseGet(() -> {
            // return empty cart dto (no persistent cart yet)
            return null;
        });

        if (cart == null) {
            return CartDto.builder()
                    .id(null)
                    .userId(userId)
                    .items(java.util.List.of())
                    .totalPrice(0.0)
                    .build();
        }

        return mapToDto(cart);
    }

    @Override
    @Transactional
    public CartItem addItemToCart(Long userId, AddCartItemRequest request) {
        if (request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be > 0");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // stock validation
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Not enough stock. Available: " + product.getStock());
        }

        Cart cart = cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart c = new Cart();
            c.setUser(user);
            c.setTotalPrice(0.0);
            return cartRepository.save(c);
        });

        // If product already in cart -> increase quantity
        var existingOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId());
        CartItem item;
        if (existingOpt.isPresent()) {
            item = existingOpt.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            item.setItemPrice(item.getQuantity() * product.getPrice());
            cartItemRepository.save(item);
        } else {
            item = CartItem.builder()
                    .product(product)
                    .quantity(request.getQuantity())
                    .itemPrice(request.getQuantity() * product.getPrice())
                    .cart(cart)
                    .build();
            cart.addItem(item);
            cartItemRepository.save(item);
        }

        recalcAndSaveCart(cart);
        return item;
    }

    @Override
    @Transactional
    public CartItem updateCartItem(Long userId, Long cartItemId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be > 0");
        }

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        // verify cart owner
        Cart cart = item.getCart();
        if (cart == null || !cart.getUser().getId().equals(userId)) {
            throw new RuntimeException("Cart item does not belong to user");
        }

        Product product = item.getProduct();
        if (product.getStock() < quantity) {
            throw new RuntimeException("Not enough stock. Available: " + product.getStock());
        }

        item.setQuantity(quantity);
        item.setItemPrice(quantity * product.getPrice());
        cartItemRepository.save(item);

        recalcAndSaveCart(cart);
        return item;
    }

    @Override
    @Transactional
    public void removeCartItem(Long userId, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        Cart cart = item.getCart();
        if (cart == null || !cart.getUser().getId().equals(userId)) {
            throw new RuntimeException("Cart item does not belong to user");
        }

        cart.removeItem(item);
        cartItemRepository.delete(item);
        recalcAndSaveCart(cart);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        cart.clearItems();
        cart.setTotalPrice(0.0);
        cartRepository.save(cart);
    }

    // ---------- helpers ----------
    private void recalcAndSaveCart(Cart cart) {
        double total = cart.getItems().stream()
                .mapToDouble(CartItem::getItemPrice)
                .sum();
        cart.setTotalPrice(total);
        cartRepository.save(cart);
    }

    private CartDto mapToDto(Cart cart) {
        return CartDto.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .totalPrice(cart.getTotalPrice())
                .items(cart.getItems().stream().map(i -> CartItemDto.builder()
                        .id(i.getId())
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .quantity(i.getQuantity())
                        .itemPrice(i.getItemPrice())
                        .build()).collect(Collectors.toList()))
                .build();
    }
}
