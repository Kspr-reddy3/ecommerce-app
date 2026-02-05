package com.ecommerce.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;
@Data
public class WishlistDto {
    private Long id;
    private Long userId;
    private List<ProductDTO> products;
}
