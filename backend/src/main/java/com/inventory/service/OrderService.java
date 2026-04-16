package com.inventory.service;

import com.inventory.entity.AppOrder;
import com.inventory.entity.Product;
import com.inventory.repository.OrderRepository;
import com.inventory.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    public List<AppOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public AppOrder createOrder(AppOrder order) {
        // Find product
        Product product = productRepository.findById(order.getProduct().getId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check stock
        if (product.getQuantity() < order.getQuantity()) {
            throw new RuntimeException("Insufficient stock for product: " + product.getName());
        }

        // Reduce stock
        product.setQuantity(product.getQuantity() - order.getQuantity());
        productRepository.save(product);

        // Save order
        order.setProduct(product);
        if (order.getStatus() == null || order.getStatus().isEmpty()) {
            order.setStatus("Pending");
        }
        
        return orderRepository.save(order);
    }
    
    public AppOrder updateOrderStatus(Long id, String status) {
        AppOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
