package com.ecommerce.dto;

import com.ecommerce.entities.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderTrackingDto {
    private Long orderId;
    private OrderStatus currentStatus;
    private LocalDateTime orderDate;
    private Double totalAmount;
    private List<OrderHistoryDto> history;
}
