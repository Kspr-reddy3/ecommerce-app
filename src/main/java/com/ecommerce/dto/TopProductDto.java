package com.ecommerce.dto;

import lombok.*;

import java.math.BigDecimal;
@Data
@Builder
public class TopProductDto {
    private Long productId;
    private String productName;
    private Long quantitySold;
    private BigDecimal revenue;
}
