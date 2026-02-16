package com.example.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.PagedResponse;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/products")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
@Slf4j
public class ProductController {
    
    private final ProductService productService;
    
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        log.info("REST request to create product: {}", request.getName());
        ProductResponse response = productService.createProduct(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        log.info("REST request to get product by ID: {}", id);
        ProductResponse response = productService.getProductById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "false") Boolean activeOnly) {
        
        log.info("REST request to get all products - category: {}, search: {}, activeOnly: {}", 
                category, search, activeOnly);
        
        List<ProductResponse> responses;
        
        if (search != null && !search.isEmpty()) {
            responses = productService.searchProducts(search);
        } else if (category != null && !category.isEmpty()) {
            responses = productService.getProductsByCategory(category);
        } else if (activeOnly) {
            responses = productService.getActiveProducts();
        } else {
            responses = productService.getAllProducts();
        }
        
        return ResponseEntity.ok(responses);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        
        log.info("REST request to update product with ID: {}", id);
        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        log.info("REST request to delete product with ID: {}", id);
        productService.deleteProduct(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product deleted successfully");
        response.put("id", id.toString());
        
        return ResponseEntity.ok(response);
    }
    
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ProductResponse> deactivateProduct(@PathVariable Long id) {
        log.info("REST request to deactivate product with ID: {}", id);
        ProductResponse response = productService.deactivateProduct(id);
        return ResponseEntity.ok(response);
    }
    
    // Paginated endpoints
    @GetMapping("/paged")
    public ResponseEntity<PagedResponse<ProductResponse>> getAllProductsPaged(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "false") Boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {
        
        log.info("REST request to get products paged - page: {}, size: {}, sortBy: {}, sortDir: {}, category: {}, search: {}, activeOnly: {}", 
                page, size, sortBy, sortDir, category, search, activeOnly);
        
        PagedResponse<ProductResponse> response;
        
        // Require minimum 3 characters for search  
        if (search != null && !search.isEmpty()) {
            if (search.length() < 3) {
                log.warn("Search keyword too short: {}", search);
                throw new com.example.demo.exception.BadRequestException("Search keyword must be at least 3 characters");
            }
            response = productService.searchProductsPaged(search, page, size, sortBy, sortDir);
        } else if (category != null && !category.isEmpty()) {
            response = productService.getProductsByCategoryPaged(category, page, size, sortBy, sortDir);
        } else if (activeOnly) {
            response = productService.getActiveProductsPaged(page, size, sortBy, sortDir);
        } else {
            response = productService.getAllProductsPaged(page, size, sortBy, sortDir);
        }
        
        return ResponseEntity.ok(response);
    }
}
