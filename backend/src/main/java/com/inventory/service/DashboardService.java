package com.inventory.service;

import com.inventory.entity.AppOrder;
import com.inventory.entity.Product;
import com.inventory.repository.OrderRepository;
import com.inventory.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        List<Product> products = productRepository.findAll();
        List<AppOrder> orders = orderRepository.findAll();

        long totalProducts = products.size();
        long totalOrders = orders.size();
        long lowStockItems = products.stream()
                .filter(p -> p.getQuantity() <= p.getMinimumStockLevel())
                .count();

        metrics.put("totalProducts", totalProducts);
        metrics.put("totalOrders", totalOrders);
        metrics.put("lowStockItems", lowStockItems);

        // Chart Data: Product Stock Levels (Bar Chart)
        Map<String, Integer> stockLevels = products.stream()
                .collect(Collectors.toMap(Product::getName, Product::getQuantity, (a, b) -> a));
        metrics.put("stockLevels", stockLevels);

        // Chart Data: Product Category Distribution (Pie Chart)
        Map<String, Long> categoryDistribution = products.stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
        metrics.put("categoryDistribution", categoryDistribution);

        // Chart Data: Orders over time (Line Chart)
        // Grouping by Order Date
        Map<String, Long> ordersOverTime = orders.stream()
                .filter(o -> o.getOrderDate() != null)
                .collect(Collectors.groupingBy(o -> o.getOrderDate().toLocalDate().toString(), Collectors.counting()));
        metrics.put("ordersOverTime", ordersOverTime);

        return metrics;
    }
}
