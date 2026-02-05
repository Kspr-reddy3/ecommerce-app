package com.ecommerce.services;

import com.ecommerce.dto.ReviewDto;
import com.ecommerce.dto.ReviewRequest;

import java.util.List;

public interface ReviewService {
    ReviewDto addReview(ReviewRequest request);

    ReviewDto updateReview(Long reviewId, ReviewRequest request);

    void deleteReview(Long reviewId);

    List<ReviewDto> getReviewsForProduct(Long productId);
}
