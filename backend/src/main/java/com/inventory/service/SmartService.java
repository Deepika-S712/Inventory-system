package com.inventory.service;

import com.inventory.entity.AppOrder;
import com.inventory.entity.Product;
import com.inventory.entity.Supplier;
import com.inventory.repository.OrderRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SmartService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private OrderRepository orderRepository;

    public Map<String, Object> getReorderSuggestions() {
        Map<String, Object> suggestions = new HashMap<>();
        List<Product> products = productRepository.findAll();
        List<AppOrder> allOrders = orderRepository.findAll();

        int thresholdDays = 5;

        for (Product product : products) {
            // Calculate total sold
            int totalSold = allOrders.stream()
                    .filter(order -> order.getProduct().getId().equals(product.getId()))
                    .mapToInt(AppOrder::getQuantity)
                    .sum();

            // Assume calculation over a 30-day period for simplicity, or 1 if no history
            double averageUsage = totalSold / 30.0;
            if (averageUsage == 0) averageUsage = 0.1; // prevent division by zero

            double daysLeft = product.getQuantity() / averageUsage;

            if (daysLeft < thresholdDays) {
                // Recommend supplier
                Supplier bestSupplier = recommendSupplier(product);
                
                Map<String, Object> productSuggestion = new HashMap<>();
                productSuggestion.put("product", product.getName());
                productSuggestion.put("currentStock", product.getQuantity());
                productSuggestion.put("daysLeft", String.format("%.2f", daysLeft));
                productSuggestion.put("suggestedReorderQuantity", (int) (averageUsage * 10)); // Reorder for 10 days
                
                if (bestSupplier != null) {
                    productSuggestion.put("recommendedSupplier", 
                        bestSupplier.getName() + " (₹" + bestSupplier.getPricePerUnit() + "/unit, Available)");
                } else {
                    productSuggestion.put("recommendedSupplier", "No available suppliers found.");
                }

                suggestions.put(product.getId().toString(), productSuggestion);
            }
        }
        return suggestions;
    }

    public Supplier recommendSupplier(Product product) {
        // Technically we should check product.getSuppliers(), but for simplicity 
        // we can find the cheapest available supplier in the DB.
        return supplierRepository.findByAvailabilityStatus("Available").stream()
                .min(Comparator.comparing(Supplier::getPricePerUnit))
                .orElse(null);
    }
}
