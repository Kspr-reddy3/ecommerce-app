package com.ecommerce.services.impl;

import com.ecommerce.dto.DashboardSummaryDto;
import com.ecommerce.repositories.OrderRepository;
import com.ecommerce.repositories.PaymentRepository;
import com.ecommerce.repositories.ProductRepository;
import com.ecommerce.repositories.UserRepository;
import com.ecommerce.services.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

        private final UserRepository userRepository;
        private final ProductRepository productRepository;
        private final OrderRepository orderRepository;
        private final PaymentRepository paymentRepository;

        @Override
        public DashboardSummaryDto getSummary() {

            long totalUsers = userRepository.count();
            long totalProducts = productRepository.count();
            long totalOrders = orderRepository.count();

            // Total revenue via successful payments only
            Double totalSales = paymentRepository.sumSuccessfulPayments();

            if (totalSales == null) totalSales = 0.0;

            long outOfStock = productRepository.countByStock(0);
            long lowStock = productRepository.countByStockLessThanEqual(5);

            return DashboardSummaryDto.builder()
                    .totalUsers(totalUsers)
                    .totalProducts(totalProducts)
                    .totalOrders(totalOrders)
                    .totalRevenue(totalSales)
                    .totalSales(totalSales)
                    .outOfStockProducts(outOfStock)
                    .lowStockProducts(lowStock)
                    .build();
        }
}
