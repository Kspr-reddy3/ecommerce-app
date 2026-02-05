package com.ecommerce.services.impl;

import com.ecommerce.dto.CreateOrderRequest;
import com.ecommerce.dto.OrderDto;
import com.ecommerce.dto.OrderItemDto;
import com.ecommerce.entities.*;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.repositories.*;
import com.ecommerce.services.OrderService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService { private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    public OrderDto placeOrder(CreateOrderRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new RuntimeException("Address not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty!");
        }

        // Create order (not reassigned later)
        Order order = Order.builder()
                .user(user)
                .address(address)
                .status(OrderStatus.PENDING)
                .orderDate(LocalDateTime.now())
                .totalAmount(cart.getTotalPrice())
                .build();

        // Save to get order ID
        Order savedOrder = orderRepository.save(order);

        // Create order items (uses savedOrder — final in lambda)
        List<OrderItem> orderItems = cart.getItems().stream()
                .map(ci -> OrderItem.builder()
                        .order(savedOrder)
                        .product(ci.getProduct())
                        .quantity(ci.getQuantity())
                        .price(ci.getItemPrice())
                        .build())
                .collect(Collectors.toList());

        orderItemRepository.saveAll(orderItems);

        // Attach items back to order
        savedOrder.setOrderItems(orderItems);
        orderRepository.save(savedOrder);

        // --- FIX: copy cart items BEFORE clearing (to avoid merge problem) ---
        List<CartItem> itemsToDelete = new ArrayList<>(cart.getItems());

        // Clear cart safely
        cart.getItems().clear();   // detach children
        cart.setTotalPrice(0.0);
        cartRepository.save(cart); // save cart with empty items

        // now delete the referenced items
        cartItemRepository.deleteAll(itemsToDelete);

        // Build DTO response
        List<OrderItemDto> dtoItems = orderItems.stream()
                .map(i -> OrderItemDto.builder()
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderDto.builder()
                .id(savedOrder.getId())
                .orderDate(savedOrder.getOrderDate())
                .totalAmount(savedOrder.getTotalAmount())
                .status(savedOrder.getStatus().name())
                .userId(user.getId())
                .addressId(address.getId())
                .items(dtoItems)
                .build();
    }

    @Override
    public OrderDto getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        List<OrderItemDto> dtoItems = order.getOrderItems().stream()
                .map(i -> OrderItemDto.builder()
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderDto.builder()
                .id(order.getId())
                .orderDate(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .userId(order.getUser().getId())
                .addressId(order.getAddress().getId())
                .items(dtoItems)
                .build();
    }
    }
