package com.ecommerce.dto;

import lombok.Data;

@Data
public class ReviewRequest {
    private Long userId;
    private Long productId;
    private int rating;      // 1–5
    private String comment;
}
