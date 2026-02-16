package com.example.demo.service;

import com.example.demo.dto.PagedResponse;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.entity.Product;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    private final SearchScoringService searchScoringService;
    
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating new product: {}", request.getName());
        
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(request.getCategory());
        product.setBrand(request.getBrand());
        product.setActive(request.getActive() != null ? request.getActive() : true);
        
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        
        return mapToResponse(savedProduct);
    }
    
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with ID: {}", id);
                    return new ResourceNotFoundException("Product", "id", id);
                });
        
        log.info("Product found: {}", product.getName());
        return mapToResponse(product);
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        log.info("Fetching all products");
        
        List<Product> products = productRepository.findAll();
        log.info("Found {} products", products.size());
        
        return products.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> getActiveProducts() {
        log.info("Fetching active products");
        
        List<Product> products = productRepository.findByActiveTrue();
        log.info("Found {} active products", products.size());
        
        return products.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(String category) {
        log.info("Fetching products by category: {}", category);
        
        List<Product> products = productRepository.findByCategory(category);
        log.info("Found {} products in category: {}", products.size(), category);
        
        return products.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String keyword) {
        log.info("Searching products with keyword: {}", keyword);
        
        // Use optimized method name query - searches across all fields
        List<Product> products = productRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrBrandContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                        keyword, keyword, keyword, keyword);
        
        log.info("Found {} products matching keyword: {}", products.size(), keyword);
        
        return products.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        log.info("Updating product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with ID: {}", id);
                    return new ResourceNotFoundException("Product", "id", id);
                });
        
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(request.getCategory());
        if (request.getActive() != null) {
            product.setActive(request.getActive());
        }
        
        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully: {}", updatedProduct.getName());
        
        return mapToResponse(updatedProduct);
    }
    
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with ID: {}", id);
                    return new ResourceNotFoundException("Product", "id", id);
                });
        
        productRepository.delete(product);
        log.info("Product deleted successfully with ID: {}", id);
    }
    
    public ProductResponse deactivateProduct(Long id) {
        log.info("Deactivating product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with ID: {}", id);
                    return new ResourceNotFoundException("Product", "id", id);
                });
        
        product.setActive(false);
        Product deactivatedProduct = productRepository.save(product);
        log.info("Product deactivated successfully: {}", deactivatedProduct.getName());
        
        return mapToResponse(deactivatedProduct);
    }
    
    // Paginated methods
    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getAllProductsPaged(int page, int size, String sortBy, String sortDir) {
        log.info("Fetching products - page: {}, size: {}, sortBy: {}, sortDir: {}", page, size, sortBy, sortDir);
        
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findAll(pageable);
        
        log.info("Found {} products on page {} of {}", productPage.getNumberOfElements(), page, productPage.getTotalPages());
        
        return mapToPagedResponse(productPage);
    }
    
    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getActiveProductsPaged(int page, int size, String sortBy, String sortDir) {
        log.info("Fetching active products - page: {}, size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findByActiveTrue(pageable);
        
        log.info("Found {} active products on page {} of {}", productPage.getNumberOfElements(), page, productPage.getTotalPages());
        
        return mapToPagedResponse(productPage);
    }
    
    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getProductsByCategoryPaged(String category, int page, int size, String sortBy, String sortDir) {
        log.info("Fetching products by category: {} - page: {}, size: {}", category, page, size);
        
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findByCategory(category, pageable);
        
        log.info("Found {} products in category {} on page {} of {}", 
                productPage.getNumberOfElements(), category, page, productPage.getTotalPages());
        
        return mapToPagedResponse(productPage);
    }
    
    @Transactional(readOnly = true)
    @org.springframework.cache.annotation.Cacheable(value = "productSearch", key = "#keyword + '_' + #page + '_' + #size + '_' + #sortBy + '_' + #sortDir")
    public PagedResponse<ProductResponse> searchProductsPaged(String keyword, int page, int size, String sortBy, String sortDir) {
        log.info("Searching products with keyword: {} - page: {}, size: {}", keyword, page, size);
        
        // Fetch all matching products using optimized method name query
        List<Product> allProducts = productRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrBrandContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                        keyword, keyword, keyword, keyword);
        
        // Calculate scores for each product
        List<ProductResponse> scoredProducts = allProducts.stream()
                .map(product -> {
                    ProductResponse response = mapToResponse(product);
                    int score = searchScoringService.calculateScore(product, keyword);
                    response.setSearchScore(score);
                    return response;
                })
                .filter(response -> response.getSearchScore() > 0)  // Only include products with score > 0
                .sorted((a, b) -> Integer.compare(b.getSearchScore(), a.getSearchScore()))  // Sort by score DESC
                .collect(Collectors.toList());
        
        log.info("Found {} products matching keyword {} with scores", scoredProducts.size(), keyword);
        
        // Apply pagination manually
        int start = page * size;
        int end = Math.min(start + size, scoredProducts.size());
        
        List<ProductResponse> pagedContent = start < scoredProducts.size() 
                ? scoredProducts.subList(start, end) 
                : List.of();
        
        int totalElements = scoredProducts.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        return new PagedResponse<>(
                pagedContent,
                page,
                size,
                totalElements,
                totalPages
        );
    }
    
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
        response.setSearchScore(0);  // Default score
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());
        return response;
    }
    
    private PagedResponse<ProductResponse> mapToPagedResponse(Page<Product> productPage) {
        List<ProductResponse> content = productPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                content,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages()
        );
    }
}
