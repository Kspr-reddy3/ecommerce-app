package com.ecommerce.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderDto {
    private Long id;
    private LocalDateTime orderDate;
    private Double totalAmount;
    private String status;
    private Long userId;
    private Long addressId;
    private List<OrderItemDto> items;
}
