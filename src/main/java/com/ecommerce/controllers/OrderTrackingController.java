package com.ecommerce.controllers;

import com.ecommerce.dto.OrderTrackingDto;
import com.ecommerce.dto.UpdateOrderStatusRequest;
import com.ecommerce.services.OrderTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order-tracking")
@RequiredArgsConstructor
public class OrderTrackingController {
    private final OrderTrackingService trackingService;

    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderTrackingDto> updateStatus(
            @PathVariable Long orderId,
            @RequestBody UpdateOrderStatusRequest request
    ) {
        return ResponseEntity.ok(trackingService.updateStatus(orderId, request));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderTrackingDto> track(@PathVariable Long orderId) {
        return ResponseEntity.ok(trackingService.trackOrder(orderId));
    }
}
