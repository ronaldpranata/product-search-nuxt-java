package com.example.demo.config;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {
    
    @Bean
    public CommandLineRunner initData(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                log.info("Initializing sample data...");
                
                Product product1 = new Product();
                product1.setName("Laptop");
                product1.setDescription("High-performance laptop for professionals");
                product1.setPrice(new BigDecimal("999.99"));
                product1.setQuantity(10);
                product1.setCategory("Electronics");
                product1.setActive(true);
                
                Product product2 = new Product();
                product2.setName("Wireless Mouse");
                product2.setDescription("Ergonomic wireless mouse");
                product2.setPrice(new BigDecimal("29.99"));
                product2.setQuantity(50);
                product2.setCategory("Electronics");
                product2.setActive(true);
                
                Product product3 = new Product();
                product3.setName("Office Chair");
                product3.setDescription("Comfortable ergonomic office chair");
                product3.setPrice(new BigDecimal("199.99"));
                product3.setQuantity(20);
                product3.setCategory("Furniture");
                product3.setActive(true);
                
                Product product4 = new Product();
                product4.setName("Desk Lamp");
                product4.setDescription("LED desk lamp with adjustable brightness");
                product4.setPrice(new BigDecimal("39.99"));
                product4.setQuantity(30);
                product4.setCategory("Furniture");
                product4.setActive(true);
                
                Product product5 = new Product();
                product5.setName("Notebook");
                product5.setDescription("Premium quality notebook");
                product5.setPrice(new BigDecimal("9.99"));
                product5.setQuantity(100);
                product5.setCategory("Stationery");
                product5.setActive(true);
                
                productRepository.save(product1);
                productRepository.save(product2);
                productRepository.save(product3);
                productRepository.save(product4);
                productRepository.save(product5);
                
                log.info("Sample data initialized successfully!");
            } else {
                log.info("Database already contains data. Skipping initialization.");
            }
        };
    }
}
