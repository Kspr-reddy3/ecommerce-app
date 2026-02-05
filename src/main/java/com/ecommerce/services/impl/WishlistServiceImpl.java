package com.ecommerce.services.impl;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.dto.WishlistDto;
import com.ecommerce.entities.Product;
import com.ecommerce.entities.User;
import com.ecommerce.entities.Wishlist;
import com.ecommerce.repositories.ProductRepository;
import com.ecommerce.repositories.UserRepository;
import com.ecommerce.repositories.WishlistRepository;
import com.ecommerce.services.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    private Wishlist getOrCreateWishlist(Long userId) {
        return wishlistRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    Wishlist wishlist = new Wishlist();
                    wishlist.setUser(user);
                    return wishlistRepository.save(wishlist);
                });
    }

    @Override
    public WishlistDto getWishlist(Long userId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        return mapToDto(wishlist);
    }

    @Override
    public WishlistDto addToWishlist(Long userId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(userId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!wishlist.getProducts().contains(product)) {
            wishlist.getProducts().add(product);
        }

        return mapToDto(wishlistRepository.save(wishlist));
    }

    @Override
    public WishlistDto removeFromWishlist(Long userId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(userId);

        wishlist.setProducts(
                wishlist.getProducts().stream()
                        .filter(p -> !p.getId().equals(productId))
                        .collect(Collectors.toList())
        );

        return mapToDto(wishlistRepository.save(wishlist));
    }

    // Mapper
    private WishlistDto mapToDto(Wishlist wishlist) {
        WishlistDto dto = new WishlistDto();
        dto.setId(wishlist.getId());
        dto.setUserId(wishlist.getUser().getId());

        dto.setProducts(
                wishlist.getProducts().stream()
                        .map(p -> {
                            ProductDTO pd = new ProductDTO();
                            pd.setId(p.getId());
                            pd.setName(p.getName());
                            pd.setPrice(p.getPrice());
                            pd.setImageUrl(p.getImageUrl());
                            return pd;
                        })
                        .collect(Collectors.toList())
        );

        return dto;
    }
}
