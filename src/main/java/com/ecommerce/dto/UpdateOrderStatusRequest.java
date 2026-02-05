package com.ecommerce.dto;

import com.ecommerce.entities.OrderStatus;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {
    private OrderStatus status;
    private String notes;
}
