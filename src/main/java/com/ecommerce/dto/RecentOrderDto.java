package com.ecommerce.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class RecentOrderDto {
    private Long orderId;
    private LocalDateTime orderDate;
    private Long userId;
    private BigDecimal totalAmount;
    private String status;
}
