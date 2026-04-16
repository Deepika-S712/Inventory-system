package com.inventory.config;

import com.inventory.entity.Product;
import com.inventory.entity.Supplier;
import com.inventory.entity.User;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import com.inventory.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, ProductRepository productRepository, SupplierRepository supplierRepository) {
        return args -> {
            // Seed Admin User
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin123");
                admin.setRole("ADMIN");
                userRepository.save(admin);
            }

            // Seed some default suppliers if empty
            if (supplierRepository.count() == 0) {
                Supplier s1 = new Supplier();
                s1.setName("Acme Corp");
                s1.setContact("john@acme.com");
                s1.setAddress("123 Factory Lane");
                s1.setPricePerUnit(50.0);
                s1.setAvailabilityStatus("Available");
                supplierRepository.save(s1);

                Supplier s2 = new Supplier();
                s2.setName("Global Supplies");
                s2.setContact("contact@global.com");
                s2.setAddress("456 World Ave");
                s2.setPricePerUnit(45.0);
                s2.setAvailabilityStatus("Available");
                supplierRepository.save(s2);
            }

            // Seed some products
            if (productRepository.count() == 0) {
                Product p1 = new Product();
                p1.setName("Wireless Mouse");
                p1.setCategory("Electronics");
                p1.setPrice(1500.0);
                p1.setQuantity(20);
                p1.setMinimumStockLevel(5);
                productRepository.save(p1);

                Product p2 = new Product();
                p2.setName("Office Chair");
                p2.setCategory("Furniture");
                p2.setPrice(4500.0);
                p2.setQuantity(3); // Low stock!
                p2.setMinimumStockLevel(5);
                productRepository.save(p2);
            }
        };
    }
}
