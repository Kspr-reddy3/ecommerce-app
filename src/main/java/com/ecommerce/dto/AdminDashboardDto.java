package com.ecommerce.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class AdminDashboardDto {
    private long totalUsers;
    private long totalProducts;
    private long totalOrders;

    // Money values
    private BigDecimal totalRevenue;   // sum of order totals
    private BigDecimal totalSales;     // sum of sold items value (order_items.price * qty) — optional/alias for revenue

    private long outOfStockProducts;
    private long lowStockProducts;     // stock below threshold

    private List<TopProductDto> topProducts;   // top selling products
    private List<RecentOrderDto> recentOrders; // optional recent orders snapshot
}
