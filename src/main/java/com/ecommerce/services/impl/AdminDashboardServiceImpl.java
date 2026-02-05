package com.ecommerce.services.impl;

import com.ecommerce.dto.AdminDashboardDto;
import com.ecommerce.dto.RecentOrderDto;
import com.ecommerce.dto.TopProductDto;
import com.ecommerce.entities.OrderItem;
import com.ecommerce.entities.Product;
import com.ecommerce.repositories.OrderItemRepository;
import com.ecommerce.repositories.OrderRepository;
import com.ecommerce.repositories.ProductRepository;
import com.ecommerce.repositories.UserRepository;
import com.ecommerce.services.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

        private final UserRepository userRepository;
        private final ProductRepository productRepository;
        private final OrderRepository orderRepository;
        private final OrderItemRepository orderItemRepository;

        // threshold for "low stock" (you can make it configurable)
        private static final long LOW_STOCK_THRESHOLD = 5L;

        @Override
        public AdminDashboardDto getDashboard() {
            // totals
            long totalUsers = userRepository.count();
            long totalProducts = productRepository.count();
            long totalOrders = orderRepository.count();

            // revenue (try repository query first, fallback to iterate orders)
            BigDecimal totalRevenue;
            try {
                totalRevenue = orderRepository.sumTotalAmount();
                if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
            } catch (Exception ex) {
                totalRevenue = orderRepository.findAll()
                        .stream()
                        .map(o -> o.getTotalAmount() == null ? BigDecimal.ZERO : BigDecimal.valueOf(o.getTotalAmount()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }

            // totalSales (alias for revenue) — we can also compute from order_items
            BigDecimal totalSales = BigDecimal.ZERO;
            try {
                // compute using OrderItem entries if repository has custom query
                Long totalQty = orderItemRepository.sumQuantitySold();
                // If more advanced per-item revenue needed, we will compute below via revenueAndQtyByProduct
                // Fallback: compute revenue from order items directly
                totalSales = orderItemRepository.findAll().stream()
                        .map(oi -> BigDecimal.valueOf(oi.getPrice()).multiply(BigDecimal.valueOf(oi.getQuantity())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            } catch (Exception ignored) {
                // fallback: use order totals
                totalSales = totalRevenue;
            }

            // stock info
            long outOfStock;
            long lowStock;
            try {
                outOfStock = Optional.ofNullable(productRepository.countOutOfStock()).orElse(0L);
                lowStock = Optional.ofNullable(productRepository.countLowStock(LOW_STOCK_THRESHOLD)).orElse(0L);
            } catch (Exception ex) {
                // fallback: compute from all products
                List<Product> all = productRepository.findAll();
                outOfStock = all.stream().filter(p -> p.getStock() == null || p.getStock() <= 0).count();
                lowStock = all.stream().filter(p -> p.getStock() != null && p.getStock() > 0 && p.getStock() < LOW_STOCK_THRESHOLD).count();
            }

            // Top selling products
            List<TopProductDto> topProducts = new ArrayList<>();
            try {
                // if custom query revenueAndQtyByProduct exists, use it
                List<Object[]> rows = orderItemRepository.revenueAndQtyByProduct();
                for (Object[] r : rows) {
                    Long pid = ((Number) r[0]).longValue();
                    String pname = (String) r[1];
                    Long qty = ((Number) r[2]).longValue();
                    BigDecimal revenue = r[3] != null ? new BigDecimal(r[3].toString()) : BigDecimal.ZERO;
                    topProducts.add(TopProductDto.builder()
                            .productId(pid)
                            .productName(pname)
                            .quantitySold(qty)
                            .revenue(revenue)
                            .build());
                }
            } catch (Exception ex) {
                // fallback: aggregate from order items fetched normally
                Map<Long, TopProductDto> agg = new HashMap<>();
                List<OrderItem> items = orderItemRepository.findAll();
                for (OrderItem oi : items) {
                    Long pid = oi.getProduct().getId();
                    TopProductDto cur = agg.get(pid);
                    BigDecimal revenue = BigDecimal.valueOf(oi.getPrice()).multiply(BigDecimal.valueOf(oi.getQuantity()));
                    if (cur == null) {
                        cur = TopProductDto.builder()
                                .productId(pid)
                                .productName(oi.getProduct().getName())
                                .quantitySold((long) oi.getQuantity())
                                .revenue(revenue)
                                .build();
                    } else {
                        cur.setQuantitySold(cur.getQuantitySold() + oi.getQuantity());
                        cur.setRevenue(cur.getRevenue().add(revenue));
                    }
                    agg.put(pid, cur);
                }
                topProducts = agg.values().stream()
                        .sorted(Comparator.comparingLong(TopProductDto::getQuantitySold).reversed())
                        .limit(10)
                        .collect(Collectors.toList());
            }

            // Recent orders snapshot (most recent 5)
            List<RecentOrderDto> recentOrders = orderRepository.findAll().stream()
                    .sorted(Comparator.comparing(o -> o.getOrderDate() == null ? LocalDateTime.MIN : o.getOrderDate(), Comparator.reverseOrder()))
                    .limit(5)
                    .map(o -> RecentOrderDto.builder()
                            .orderId(o.getId())
                            .orderDate(o.getOrderDate())
                            .userId(o.getUser() != null ? o.getUser().getId() : null)
                            .totalAmount(o.getTotalAmount() == null ? BigDecimal.ZERO : BigDecimal.valueOf(o.getTotalAmount()))
                            .status(o.getStatus() != null ? o.getStatus().name() : null)
                            .build())
                    .collect(Collectors.toList());

            return AdminDashboardDto.builder()
                    .totalUsers(totalUsers)
                    .totalProducts(totalProducts)
                    .totalOrders(totalOrders)
                    .totalRevenue(totalRevenue)
                    .totalSales(totalSales)
                    .outOfStockProducts(outOfStock)
                    .lowStockProducts(lowStock)
                    .topProducts(topProducts)
                    .recentOrders(recentOrders)
                    .build();
        }

    }
