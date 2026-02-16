package com.example.demo.service;

import com.example.demo.dto.PagedResponse;
import com.example.demo.dto.ProductResponse;
import com.example.demo.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Static Product Service - Uses in-memory static data instead of database
 * Perfect for learning, testing, and prototyping without database setup
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StaticProductService {
    
    private final SearchScoringService searchScoringService;
    
    // Static in-memory product list
    private static final List<Product> STATIC_PRODUCTS = new ArrayList<>();
    private static Long nextId = 1L;
    
    // Initialize static data when class is loaded
    static {
        initializeStaticData();
    }
    
    /**
     * Initialize sample products in memory
     */
    private static void initializeStaticData() {
        STATIC_PRODUCTS.clear();
        
        // Electronics
        STATIC_PRODUCTS.add(createProduct(
            "MacBook Pro 16\"",
            "Apple M2 Max chip, 32GB RAM, 1TB SSD",
            new BigDecimal("2499.99"),
            15,
            "Electronics",
            "Apple",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "Dell XPS 15",
            "Intel i7, 16GB RAM, 512GB SSD",
            new BigDecimal("1799.99"),
            20,
            "Electronics",
            "Dell",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "Wireless Mouse",
            "Ergonomic wireless mouse with USB receiver",
            new BigDecimal("29.99"),
            100,
            "Electronics",
            "Logitech",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "Mechanical Keyboard",
            "RGB backlit mechanical gaming keyboard",
            new BigDecimal("89.99"),
            50,
            "Electronics",
            "Corsair",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "4K Monitor",
            "27-inch 4K UHD display with HDR",
            new BigDecimal("399.99"),
            30,
            "Electronics",
            "LG",
            true
        ));
        
        // Furniture
        STATIC_PRODUCTS.add(createProduct(
            "Office Chair",
            "Ergonomic office chair with lumbar support",
            new BigDecimal("299.99"),
            25,
            "Furniture",
            "Herman Miller",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "Standing Desk",
            "Electric height-adjustable standing desk",
            new BigDecimal("599.99"),
            15,
            "Furniture",
            "Uplift",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "Desk Lamp",
            "LED desk lamp with adjustable brightness",
            new BigDecimal("49.99"),
            60,
            "Furniture",
            "TaoTronics",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "Bookshelf",
            "5-tier wooden bookshelf",
            new BigDecimal("129.99"),
            20,
            "Furniture",
            "IKEA",
            true
        ));
        
        // Stationery
        STATIC_PRODUCTS.add(createProduct(
            "Notebook Set",
            "Pack of 5 premium quality notebooks",
            new BigDecimal("19.99"),
            200,
            "Stationery",
            "Moleskine",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "Pen Collection",
            "Set of 10 ballpoint pens",
            new BigDecimal("12.99"),
            150,
            "Stationery",
            "Pilot",
            true
        ));
        
        STATIC_PRODUCTS.add(createProduct(
            "Sticky Notes",
            "Colorful sticky notes pack",
            new BigDecimal("8.99"),
            300,
            "Stationery",
            "Post-it",
            true
        ));
        
        // Inactive product for testing
        STATIC_PRODUCTS.add(createProduct(
            "Old Laptop",
            "Discontinued model",
            new BigDecimal("499.99"),
            0,
            "Electronics",
            "HP",
            false
        ));
        
        log.info("Initialized {} static products", STATIC_PRODUCTS.size());
    }
    
    /**
     * Helper method to create a product
     */
    private static Product createProduct(String name, String description, BigDecimal price, 
                                        Integer quantity, String category, String brand, Boolean active) {
        Product product = new Product();
        product.setId(nextId++);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setCategory(category);
        product.setBrand(brand);
        product.setActive(active);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return product;
    }
    
    /**
     * Get all products
     */
    public List<ProductResponse> getAllProducts() {
        log.info("Fetching all static products");
        return STATIC_PRODUCTS.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get active products only
     */
    public List<ProductResponse> getActiveProducts() {
        log.info("Fetching active static products");
        return STATIC_PRODUCTS.stream()
                .filter(Product::getActive)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get product by ID
     */
    public Optional<ProductResponse> getProductById(Long id) {
        log.info("Fetching static product with ID: {}", id);
        return STATIC_PRODUCTS.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(this::mapToResponse);
    }
    
    /**
     * Get products by category
     */
    public List<ProductResponse> getProductsByCategory(String category) {
        log.info("Fetching static products by category: {}", category);
        return STATIC_PRODUCTS.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get products by brand
     */
    public List<ProductResponse> getProductsByBrand(String brand) {
        log.info("Fetching static products by brand: {}", brand);
        return STATIC_PRODUCTS.stream()
                .filter(p -> p.getBrand().equalsIgnoreCase(brand))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Search products with scoring
     */
    public List<ProductResponse> searchProducts(String keyword) {
        log.info("Searching static products with keyword: {}", keyword);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return getActiveProducts();
        }
        
        String searchKeyword = keyword.toLowerCase().trim();
        
        // Filter products that match the search keyword
        List<ProductResponse> results = STATIC_PRODUCTS.stream()
                .filter(Product::getActive)
                .map(product -> {
                    ProductResponse response = mapToResponse(product);
                    int score = searchScoringService.calculateScore(product, searchKeyword);
                    response.setSearchScore(score);
                    return response;
                })
                .filter(response -> response.getSearchScore() > 0)
                .sorted((a, b) -> Integer.compare(b.getSearchScore(), a.getSearchScore()))
                .collect(Collectors.toList());
        
        log.info("Found {} products matching keyword: {}", results.size(), keyword);
        return results;
    }
    
    /**
     * Search products with pagination
     */
    public PagedResponse<ProductResponse> searchProductsPaged(String keyword, int page, int size) {
        log.info("Searching static products with pagination - keyword: {}, page: {}, size: {}", keyword, page, size);
        
        List<ProductResponse> allResults = searchProducts(keyword);
        
        // Apply pagination manually
        int start = page * size;
        int end = Math.min(start + size, allResults.size());
        
        List<ProductResponse> pagedContent = start < allResults.size() 
                ? allResults.subList(start, end) 
                : List.of();
        
        int totalElements = allResults.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        return new PagedResponse<>(
                pagedContent,
                page,
                size,
                totalElements,
                totalPages
        );
    }
    
    /**
     * Get products with pagination
     */
    public PagedResponse<ProductResponse> getProductsPaged(int page, int size, String category, Boolean activeOnly) {
        log.info("Fetching static products with pagination - page: {}, size: {}, category: {}, activeOnly: {}", 
                page, size, category, activeOnly);
        
        // Filter products
        List<ProductResponse> filteredProducts = STATIC_PRODUCTS.stream()
                .filter(p -> activeOnly == null || activeOnly.equals(p.getActive()))
                .filter(p -> category == null || category.isEmpty() || p.getCategory().equalsIgnoreCase(category))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        // Apply pagination
        int start = page * size;
        int end = Math.min(start + size, filteredProducts.size());
        
        List<ProductResponse> pagedContent = start < filteredProducts.size() 
                ? filteredProducts.subList(start, end) 
                : List.of();
        
        int totalElements = filteredProducts.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        return new PagedResponse<>(
                pagedContent,
                page,
                size,
                totalElements,
                totalPages
        );
    }
    
    /**
     * Get products by price range
     */
    public List<ProductResponse> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.info("Fetching static products by price range: {} - {}", minPrice, maxPrice);
        return STATIC_PRODUCTS.stream()
                .filter(p -> p.getPrice().compareTo(minPrice) >= 0 && p.getPrice().compareTo(maxPrice) <= 0)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all unique categories
     */
    public List<String> getAllCategories() {
        return STATIC_PRODUCTS.stream()
                .map(Product::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Get all unique brands
     */
    public List<String> getAllBrands() {
        return STATIC_PRODUCTS.stream()
                .map(Product::getBrand)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Count products by category
     */
    public long countByCategory(String category) {
        return STATIC_PRODUCTS.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .count();
    }
    
    /**
     * Count active products
     */
    public long countActiveProducts() {
        return STATIC_PRODUCTS.stream()
                .filter(Product::getActive)
                .count();
    }
    
    /**
     * Reset static data (useful for testing)
     */
    public void resetData() {
        log.info("Resetting static product data");
        nextId = 1L;
        initializeStaticData();
    }
    
    /**
     * Map Product entity to ProductResponse DTO
     */
    private ProductResponse mapToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setQuantity(product.getQuantity());
        response.setCategory(product.getCategory());
        response.setBrand(product.getBrand());
        response.setActive(product.getActive());
        response.setSearchScore(0);
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());
        return response;
    }
}
