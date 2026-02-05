package com.ecommerce.dto;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class ReviewDto {
    private Long id;
    private Long userId;
    private String userName;

    private Long productId;
    private String productName;

    private int rating;
    private String comment;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
