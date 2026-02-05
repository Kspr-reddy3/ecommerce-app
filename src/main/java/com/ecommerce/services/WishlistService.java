package com.ecommerce.services;

import com.ecommerce.dto.WishlistDto;

public interface WishlistService {
    WishlistDto getWishlist(Long userId);

    WishlistDto addToWishlist(Long userId, Long productId);

    WishlistDto removeFromWishlist(Long userId, Long productId);
}
