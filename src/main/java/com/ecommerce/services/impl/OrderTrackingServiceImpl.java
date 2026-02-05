package com.ecommerce.services.impl;

import com.ecommerce.dto.OrderHistoryDto;
import com.ecommerce.dto.OrderTrackingDto;
import com.ecommerce.dto.UpdateOrderStatusRequest;
import com.ecommerce.entities.Order;
import com.ecommerce.entities.OrderHistory;
import com.ecommerce.entities.OrderStatus;
import com.ecommerce.repositories.OrderHistoryRepository;
import com.ecommerce.repositories.OrderRepository;
import com.ecommerce.services.OrderTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderTrackingServiceImpl implements OrderTrackingService {

    private final OrderRepository orderRepository;
    private final OrderHistoryRepository historyRepository;

    @Override
    public OrderTrackingDto updateStatus(Long orderId, UpdateOrderStatusRequest request) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();

        if (oldStatus == newStatus) {
            throw new RuntimeException("Order is already in this status");
        }

        // Update order status
        order.setStatus(newStatus);
        orderRepository.save(order);

        // Save history
        OrderHistory history = OrderHistory.builder()
                .order(order)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedAt(LocalDateTime.now())
                .notes(request.getNotes())
                .build();

        historyRepository.save(history);

        return trackOrder(orderId);
    }

    @Override
    public OrderTrackingDto trackOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        var history = historyRepository.findByOrderId(orderId)
                .stream()
                .map(h -> OrderHistoryDto.builder()
                        .oldStatus(h.getOldStatus())
                        .newStatus(h.getNewStatus())
                        .changedAt(h.getChangedAt())
                        .notes(h.getNotes())
                        .build())
                .collect(Collectors.toList());

        return OrderTrackingDto.builder()
                .orderId(order.getId())
                .orderDate(order.getOrderDate())
                .currentStatus(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .history(history)
                .build();
    }
}
