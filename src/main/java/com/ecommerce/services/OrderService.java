package com.ecommerce.services;

import com.ecommerce.dto.CreateOrderRequest;
import com.ecommerce.dto.OrderDto;

import java.util.List;

public interface OrderService {

    OrderDto placeOrder(CreateOrderRequest request);
    OrderDto getOrder(Long orderId);
}
