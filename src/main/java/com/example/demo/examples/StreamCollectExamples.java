package com.example.demo.examples;

import com.example.demo.entity.Product;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Interactive Examples: Understanding .collect(Collectors.toList())
 * 
 * Run this class to see practical examples of Stream operations
 * and understand how .collect() works!
 */
@Slf4j
public class StreamCollectExamples {
    
    // Sample data for examples
    private static final List<Product> SAMPLE_PRODUCTS = createSampleProducts();
    
    public static void main(String[] args) {
        System.out.println("=".repeat(80));
        System.out.println("🎓 JAVA STREAMS & COLLECTORS - INTERACTIVE EXAMPLES");
        System.out.println("=".repeat(80));
        System.out.println();
        
        // Run all examples
        example1_BasicCollect();
        example2_FilterAndCollect();
        example3_MapAndCollect();
        example4_FilterMapCollect();
        example5_CollectToSet();
        example6_CollectToMap();
        example7_GroupingBy();
        example8_Joining();
        example9_Counting();
        example10_Statistics();
        example11_RealWorldExample();
        example12_ComparisonWithLoop();
        
        System.out.println("=".repeat(80));
        System.out.println("✅ All examples completed!");
        System.out.println("=".repeat(80));
    }
    
    /**
     * Example 1: Basic .collect(Collectors.toList())
     * Shows the simplest use case
     */
    private static void example1_BasicCollect() {
        printHeader("Example 1: Basic Collect");
        
        // Convert stream back to list
        List<Product> products = SAMPLE_PRODUCTS.stream()
            .collect(Collectors.toList());
        
        System.out.println("Original list size: " + SAMPLE_PRODUCTS.size());
        System.out.println("Collected list size: " + products.size());
        System.out.println("Are they equal? " + (SAMPLE_PRODUCTS.size() == products.size()));
        System.out.println();
    }
    
    /**
     * Example 2: Filter then Collect
     * Shows how to filter items before collecting
     */
    private static void example2_FilterAndCollect() {
        printHeader("Example 2: Filter Active Products");
        
        // WITHOUT STREAMS (Traditional way)
        List<Product> activeProducts1 = new ArrayList<>();
        for (Product product : SAMPLE_PRODUCTS) {
            if (product.getActive()) {
                activeProducts1.add(product);
            }
        }
        
        // WITH STREAMS (Modern way)
        List<Product> activeProducts2 = SAMPLE_PRODUCTS.stream()
            .filter(Product::getActive)
            .collect(Collectors.toList());
        
        System.out.println("Total products: " + SAMPLE_PRODUCTS.size());
        System.out.println("Active products (loop): " + activeProducts1.size());
        System.out.println("Active products (stream): " + activeProducts2.size());
        System.out.println();
        
        // Show the active products
        System.out.println("Active products:");
        activeProducts2.forEach(p -> System.out.println("  - " + p.getName()));
        System.out.println();
    }
    
    /**
     * Example 3: Map then Collect
     * Shows how to transform items before collecting
     */
    private static void example3_MapAndCollect() {
        printHeader("Example 3: Extract Product Names");
        
        // WITHOUT STREAMS
        List<String> names1 = new ArrayList<>();
        for (Product product : SAMPLE_PRODUCTS) {
            names1.add(product.getName());
        }
        
        // WITH STREAMS
        List<String> names2 = SAMPLE_PRODUCTS.stream()
            .map(Product::getName)
            .collect(Collectors.toList());
        
        System.out.println("Product names (using streams):");
        names2.forEach(name -> System.out.println("  - " + name));
        System.out.println();
    }
    
    /**
     * Example 4: Filter + Map + Collect
     * Shows combining multiple operations
     */
    private static void example4_FilterMapCollect() {
        printHeader("Example 4: Get Names of Active Products");
        
        // WITHOUT STREAMS
        List<String> activeNames1 = new ArrayList<>();
        for (Product product : SAMPLE_PRODUCTS) {
            if (product.getActive()) {
                activeNames1.add(product.getName());
            }
        }
        
        // WITH STREAMS
        List<String> activeNames2 = SAMPLE_PRODUCTS.stream()
            .filter(Product::getActive)           // Step 1: Keep only active
            .map(Product::getName)                // Step 2: Extract name
            .collect(Collectors.toList());        // Step 3: Collect to List
        
        System.out.println("Active product names:");
        activeNames2.forEach(name -> System.out.println("  - " + name));
        System.out.println();
    }
    
    /**
     * Example 5: Collect to Set (removes duplicates)
     */
    private static void example5_CollectToSet() {
        printHeader("Example 5: Get Unique Categories");
        
        // Collect to Set (no duplicates)
        Set<String> categories = SAMPLE_PRODUCTS.stream()
            .map(Product::getCategory)
            .collect(Collectors.toSet());
        
        System.out.println("Unique categories:");
        categories.forEach(cat -> System.out.println("  - " + cat));
        System.out.println();
    }
    
    /**
     * Example 6: Collect to Map
     */
    private static void example6_CollectToMap() {
        printHeader("Example 6: Create ID to Product Map");
        
        // Collect to Map (ID -> Product)
        Map<Long, Product> productMap = SAMPLE_PRODUCTS.stream()
            .collect(Collectors.toMap(
                Product::getId,           // Key: product ID
                product -> product        // Value: product itself
            ));
        
        System.out.println("Product map created with " + productMap.size() + " entries");
        System.out.println("Product with ID 1: " + productMap.get(1L).getName());
        System.out.println("Product with ID 2: " + productMap.get(2L).getName());
        System.out.println();
    }
    
    /**
     * Example 7: Group By Category
     */
    private static void example7_GroupingBy() {
        printHeader("Example 7: Group Products by Category");
        
        // Group products by category
        Map<String, List<Product>> byCategory = SAMPLE_PRODUCTS.stream()
            .collect(Collectors.groupingBy(Product::getCategory));
        
        System.out.println("Products grouped by category:");
        byCategory.forEach((category, products) -> {
            System.out.println("  " + category + ": " + products.size() + " products");
            products.forEach(p -> System.out.println("    - " + p.getName()));
        });
        System.out.println();
    }
    
    /**
     * Example 8: Join Strings
     */
    private static void example8_Joining() {
        printHeader("Example 8: Join Product Names");
        
        // Join all product names with comma
        String allNames = SAMPLE_PRODUCTS.stream()
            .map(Product::getName)
            .collect(Collectors.joining(", "));
        
        System.out.println("All product names:");
        System.out.println(allNames);
        System.out.println();
        
        // Join with custom prefix and suffix
        String fancyNames = SAMPLE_PRODUCTS.stream()
            .map(Product::getName)
            .collect(Collectors.joining(", ", "Products: [", "]"));
        
        System.out.println("Fancy format:");
        System.out.println(fancyNames);
        System.out.println();
    }
    
    /**
     * Example 9: Count Products by Category
     */
    private static void example9_Counting() {
        printHeader("Example 9: Count Products by Category");
        
        // Count products in each category
        Map<String, Long> countByCategory = SAMPLE_PRODUCTS.stream()
            .collect(Collectors.groupingBy(
                Product::getCategory,
                Collectors.counting()
            ));
        
        System.out.println("Product count by category:");
        countByCategory.forEach((category, count) -> 
            System.out.println("  " + category + ": " + count + " products")
        );
        System.out.println();
    }
    
    /**
     * Example 10: Calculate Statistics
     */
    private static void example10_Statistics() {
        printHeader("Example 10: Price Statistics");
        
        // Calculate average price
        double avgPrice = SAMPLE_PRODUCTS.stream()
            .mapToDouble(p -> p.getPrice().doubleValue())
            .average()
            .orElse(0.0);
        
        // Find most expensive
        Optional<Product> mostExpensive = SAMPLE_PRODUCTS.stream()
            .max(Comparator.comparing(Product::getPrice));
        
        // Find cheapest
        Optional<Product> cheapest = SAMPLE_PRODUCTS.stream()
            .min(Comparator.comparing(Product::getPrice));
        
        // Calculate total value
        BigDecimal totalValue = SAMPLE_PRODUCTS.stream()
            .map(Product::getPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        System.out.println("Price Statistics:");
        System.out.println("  Average price: $" + String.format("%.2f", avgPrice));
        System.out.println("  Most expensive: " + mostExpensive.map(p -> 
            p.getName() + " ($" + p.getPrice() + ")").orElse("N/A"));
        System.out.println("  Cheapest: " + cheapest.map(p -> 
            p.getName() + " ($" + p.getPrice() + ")").orElse("N/A"));
        System.out.println("  Total value: $" + totalValue);
        System.out.println();
    }
    
    /**
     * Example 11: Real-World Search Example
     */
    private static void example11_RealWorldExample() {
        printHeader("Example 11: Search Products (Real-World)");
        
        String searchKeyword = "laptop";
        
        // Search products containing keyword
        List<Product> searchResults = SAMPLE_PRODUCTS.stream()
            .filter(p -> p.getName().toLowerCase().contains(searchKeyword.toLowerCase()) ||
                        p.getDescription().toLowerCase().contains(searchKeyword.toLowerCase()))
            .filter(Product::getActive)
            .sorted(Comparator.comparing(Product::getName))
            .collect(Collectors.toList());
        
        System.out.println("Search results for '" + searchKeyword + "':");
        if (searchResults.isEmpty()) {
            System.out.println("  No products found");
        } else {
            searchResults.forEach(p -> 
                System.out.println("  - " + p.getName() + " ($" + p.getPrice() + ")")
            );
        }
        System.out.println();
    }
    
    /**
     * Example 12: Side-by-Side Comparison
     */
    private static void example12_ComparisonWithLoop() {
        printHeader("Example 12: Loop vs Stream Comparison");
        
        String category = "Electronics";
        BigDecimal maxPrice = new BigDecimal("1000");
        
        System.out.println("Task: Get names of active Electronics under $1000");
        System.out.println();
        
        // METHOD 1: Traditional Loop
        System.out.println("METHOD 1: Traditional Loop");
        System.out.println("-".repeat(40));
        List<String> result1 = new ArrayList<>();
        for (Product product : SAMPLE_PRODUCTS) {
            if (product.getActive() && 
                product.getCategory().equals(category) &&
                product.getPrice().compareTo(maxPrice) < 0) {
                result1.add(product.getName());
            }
        }
        System.out.println("Code lines: ~7");
        System.out.println("Results: " + result1);
        System.out.println();
        
        // METHOD 2: Stream
        System.out.println("METHOD 2: Stream");
        System.out.println("-".repeat(40));
        List<String> result2 = SAMPLE_PRODUCTS.stream()
            .filter(Product::getActive)
            .filter(p -> p.getCategory().equals(category))
            .filter(p -> p.getPrice().compareTo(maxPrice) < 0)
            .map(Product::getName)
            .collect(Collectors.toList());
        System.out.println("Code lines: ~6 (more readable)");
        System.out.println("Results: " + result2);
        System.out.println();
        
        System.out.println("Both methods produce the same result!");
        System.out.println("Streams are more concise and readable! ✨");
        System.out.println();
    }
    
    // Helper method to print section headers
    private static void printHeader(String title) {
        System.out.println("─".repeat(80));
        System.out.println("📚 " + title);
        System.out.println("─".repeat(80));
    }
    
    // Create sample products for examples
    private static List<Product> createSampleProducts() {
        List<Product> products = new ArrayList<>();
        
        products.add(createProduct(1L, "Gaming Laptop", "High-performance gaming laptop", 
            new BigDecimal("1299.99"), "Electronics", true));
        products.add(createProduct(2L, "Office Laptop", "Business laptop for professionals", 
            new BigDecimal("899.99"), "Electronics", true));
        products.add(createProduct(3L, "Wireless Mouse", "Ergonomic wireless mouse", 
            new BigDecimal("29.99"), "Electronics", true));
        products.add(createProduct(4L, "Mechanical Keyboard", "RGB gaming keyboard", 
            new BigDecimal("89.99"), "Electronics", true));
        products.add(createProduct(5L, "Office Chair", "Ergonomic office chair", 
            new BigDecimal("299.99"), "Furniture", true));
        products.add(createProduct(6L, "Standing Desk", "Adjustable standing desk", 
            new BigDecimal("599.99"), "Furniture", true));
        products.add(createProduct(7L, "Notebook", "Premium notebook", 
            new BigDecimal("12.99"), "Stationery", true));
        products.add(createProduct(8L, "Old Laptop", "Discontinued model", 
            new BigDecimal("499.99"), "Electronics", false));
        
        return products;
    }
    
    private static Product createProduct(Long id, String name, String description, 
                                        BigDecimal price, String category, Boolean active) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(10);
        product.setCategory(category);
        product.setBrand("Sample Brand");
        product.setActive(active);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return product;
    }
}
