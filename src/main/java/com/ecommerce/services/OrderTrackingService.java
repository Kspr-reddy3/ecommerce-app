package com.ecommerce.services;

import com.ecommerce.dto.OrderTrackingDto;
import com.ecommerce.dto.UpdateOrderStatusRequest;

public interface OrderTrackingService {
    OrderTrackingDto updateStatus(Long orderId, UpdateOrderStatusRequest request);
    OrderTrackingDto trackOrder(Long orderId);
}
