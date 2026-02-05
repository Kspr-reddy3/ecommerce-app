package com.ecommerce.dto;

import lombok.*;

@Data
@Builder
public class DashboardSummaryDto {
    private long totalUsers;
    private long totalProducts;
    private long totalOrders;

    private double totalRevenue;
    private double totalSales;

    private long outOfStockProducts;
    private long lowStockProducts; // stock <= 5

}
