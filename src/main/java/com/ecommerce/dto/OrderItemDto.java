package com.ecommerce.dto;

import lombok.*;

@Data
@Builder
public class OrderItemDto {
    private Long productId;
    private String productName;
    private Integer quantity;
    private Double price;
}
