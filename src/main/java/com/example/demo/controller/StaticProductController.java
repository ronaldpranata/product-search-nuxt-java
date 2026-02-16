package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.PagedResponse;
import com.example.demo.dto.ProductResponse;
import com.example.demo.service.StaticProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Static Product Controller - Uses in-memory data instead of database
 * 
 * Endpoints:
 * - GET /api/static/products - Get all products
 * - GET /api/static/products/{id} - Get product by ID
 * - GET /api/static/products/active - Get active products only
 * - GET /api/static/products/category/{category} - Get products by category
 * - GET /api/static/products/brand/{brand} - Get products by brand
 * - GET /api/static/products/search - Search products
 * - GET /api/static/products/paged - Get products with pagination
 * - GET /api/static/products/price-range - Get products by price range
 * - GET /api/static/categories - Get all categories
 * - GET /api/static/brands - Get all brands
 * - POST /api/static/products/reset - Reset data to initial state
 */
@RestController
@RequestMapping("/api/static/products")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class StaticProductController {
    
    private final StaticProductService staticProductService;
    
    /**
     * Get all products
     * Example: GET /api/static/products
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
        log.info("GET /api/static/products - Fetching all static products");
        
        List<ProductResponse> products = staticProductService.getAllProducts();
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Products retrieved successfully from static data",
                products
            )
        );
    }
    
    /**
     * Get product by ID
     * Example: GET /api/static/products/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        log.info("GET /api/static/products/{} - Fetching product by ID", id);
        
        return staticProductService.getProductById(id)
                .map(product -> ResponseEntity.ok(
                    new ApiResponse<>(
                        true,
                        "Product found",
                        product
                    )
                ))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(
                        false,
                        "Product not found with ID: " + id,
                        null
                    ))
                );
    }
    
    /**
     * Get active products only
     * Example: GET /api/static/products/active
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getActiveProducts() {
        log.info("GET /api/static/products/active - Fetching active products");
        
        List<ProductResponse> products = staticProductService.getActiveProducts();
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Active products retrieved successfully",
                products
            )
        );
    }
    
    /**
     * Get products by category
     * Example: GET /api/static/products/category/Electronics
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(
            @PathVariable String category) {
        log.info("GET /api/static/products/category/{} - Fetching products by category", category);
        
        List<ProductResponse> products = staticProductService.getProductsByCategory(category);
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Products in category '" + category + "' retrieved successfully",
                products
            )
        );
    }
    
    /**
     * Get products by brand
     * Example: GET /api/static/products/brand/Apple
     */
    @GetMapping("/brand/{brand}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByBrand(
            @PathVariable String brand) {
        log.info("GET /api/static/products/brand/{} - Fetching products by brand", brand);
        
        List<ProductResponse> products = staticProductService.getProductsByBrand(brand);
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Products from brand '" + brand + "' retrieved successfully",
                products
            )
        );
    }
    
    /**
     * Search products
     * Example: GET /api/static/products/search?keyword=laptop
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> searchProducts(
            @RequestParam(required = false) String keyword) {
        log.info("GET /api/static/products/search?keyword={}", keyword);
        
        List<ProductResponse> products = staticProductService.searchProducts(keyword);
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Search completed successfully",
                products
            )
        );
    }
    
    /**
     * Get products with pagination and filters
     * Example: GET /api/static/products/paged?page=0&size=10&search=laptop&category=Electronics&activeOnly=true
     */
    @GetMapping("/paged")
    public ResponseEntity<PagedResponse<ProductResponse>> getProductsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean activeOnly) {
        
        log.info("GET /api/static/products/paged - page: {}, size: {}, search: {}, category: {}, activeOnly: {}", 
                page, size, search, category, activeOnly);
        
        PagedResponse<ProductResponse> response;
        
        if (search != null && !search.trim().isEmpty()) {
            // Search with pagination
            response = staticProductService.searchProductsPaged(search, page, size);
        } else {
            // Regular pagination with filters
            response = staticProductService.getProductsPaged(page, size, category, activeOnly);
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get products by price range
     * Example: GET /api/static/products/price-range?min=100&max=500
     */
    @GetMapping("/price-range")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        log.info("GET /api/static/products/price-range?min={}&max={}", min, max);
        
        List<ProductResponse> products = staticProductService.getProductsByPriceRange(min, max);
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Products in price range retrieved successfully",
                products
            )
        );
    }
    
    /**
     * Get all categories
     * Example: GET /api/static/categories
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getAllCategories() {
        log.info("GET /api/static/categories - Fetching all categories");
        
        List<String> categories = staticProductService.getAllCategories();
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Categories retrieved successfully",
                categories
            )
        );
    }
    
    /**
     * Get all brands
     * Example: GET /api/static/brands
     */
    @GetMapping("/brands")
    public ResponseEntity<ApiResponse<List<String>>> getAllBrands() {
        log.info("GET /api/static/brands - Fetching all brands");
        
        List<String> brands = staticProductService.getAllBrands();
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Brands retrieved successfully",
                brands
            )
        );
    }
    
    /**
     * Get statistics
     * Example: GET /api/static/products/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Object>> getStatistics() {
        log.info("GET /api/static/products/stats - Fetching statistics");
        
        long totalProducts = staticProductService.getAllProducts().size();
        long activeProducts = staticProductService.countActiveProducts();
        List<String> categories = staticProductService.getAllCategories();
        List<String> brands = staticProductService.getAllBrands();
        
        var stats = new java.util.HashMap<String, Object>();
        stats.put("totalProducts", totalProducts);
        stats.put("activeProducts", activeProducts);
        stats.put("inactiveProducts", totalProducts - activeProducts);
        stats.put("totalCategories", categories.size());
        stats.put("totalBrands", brands.size());
        stats.put("categories", categories);
        stats.put("brands", brands);
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Statistics retrieved successfully",
                stats
            )
        );
    }
    
    /**
     * Reset data to initial state
     * Example: POST /api/static/products/reset
     */
    @PostMapping("/reset")
    public ResponseEntity<ApiResponse<String>> resetData() {
        log.info("POST /api/static/products/reset - Resetting static data");
        
        staticProductService.resetData();
        
        return ResponseEntity.ok(
            new ApiResponse<>(
                true,
                "Static data has been reset to initial state",
                "Data reset successful"
            )
        );
    }
}
