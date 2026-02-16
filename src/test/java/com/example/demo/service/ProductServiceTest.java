package com.example.demo.service;

import com.example.demo.dto.PagedResponse;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.entity.Product;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SearchScoringService searchScoringService;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductRequest testProductRequest;

    @BeforeEach
    void setUp() {
        // Setup test product
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Laptop");
        testProduct.setDescription("A high-performance laptop");
        testProduct.setPrice(new BigDecimal("999.99"));
        testProduct.setQuantity(10);
        testProduct.setCategory("Electronics");
        testProduct.setBrand("TestBrand");
        testProduct.setActive(true);
        testProduct.setCreatedAt(LocalDateTime.now());
        testProduct.setUpdatedAt(LocalDateTime.now());

        // Setup test product request
        testProductRequest = new ProductRequest();
        testProductRequest.setName("Test Laptop");
        testProductRequest.setDescription("A high-performance laptop");
        testProductRequest.setPrice(new BigDecimal("999.99"));
        testProductRequest.setQuantity(10);
        testProductRequest.setCategory("Electronics");
        testProductRequest.setBrand("TestBrand");
        testProductRequest.setActive(true);
    }

    @Test
    @DisplayName("Should create a product successfully with valid request")
    void shouldCreateProductSuccessfully() {
        // Arrange
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        ProductResponse response = productService.createProduct(testProductRequest);

        // Assert - Response validation
        assertNotNull(response, "Response should not be null");
        assertEquals(testProduct.getId(), response.getId(), "Product ID should match");
        assertEquals(testProduct.getName(), response.getName(), "Product name should match");
        assertEquals(testProduct.getDescription(), response.getDescription(), "Description should match");
        assertEquals(testProduct.getPrice(), response.getPrice(), "Price should match");
        assertEquals(testProduct.getQuantity(), response.getQuantity(), "Quantity should match");
        assertEquals(testProduct.getCategory(), response.getCategory(), "Category should match");
        assertEquals(testProduct.getBrand(), response.getBrand(), "Brand should match");
        assertTrue(response.getActive(), "Product should be active");

        // Assert - Verify repository interaction with correct arguments
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, times(1)).save(productCaptor.capture());
        
        Product savedProduct = productCaptor.getValue();
        assertEquals(testProductRequest.getName(), savedProduct.getName(), "Saved product name should match request");
        assertEquals(testProductRequest.getDescription(), savedProduct.getDescription(), "Saved description should match request");
        assertEquals(testProductRequest.getPrice(), savedProduct.getPrice(), "Saved price should match request");
        assertEquals(testProductRequest.getQuantity(), savedProduct.getQuantity(), "Saved quantity should match request");
        assertEquals(testProductRequest.getCategory(), savedProduct.getCategory(), "Saved category should match request");
        assertEquals(testProductRequest.getBrand(), savedProduct.getBrand(), "Saved brand should match request");
        assertTrue(savedProduct.getActive(), "Saved product should be active");
        
        // Verify no other repository methods were called
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    @DisplayName("Should set active to true by default when creating product if not specified")
    void shouldSetActiveToTrueByDefault() {
        // Arrange
        testProductRequest.setActive(null); // Not specified
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        productService.createProduct(testProductRequest);

        // Assert
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(productCaptor.capture());
        Product savedProduct = productCaptor.getValue();
        assertTrue(savedProduct.getActive(), "Active should default to true when not specified");
    }

    @Test
    @DisplayName("Should retrieve product by ID successfully")
    void shouldGetProductByIdSuccessfully() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        ProductResponse response = productService.getProductById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(testProduct.getId(), response.getId());
        assertEquals(testProduct.getName(), response.getName());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when product ID does not exist")
    void shouldThrowExceptionWhenProductNotFound() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> productService.getProductById(999L)
        );

        assertTrue(exception.getMessage().contains("Product"));
        assertTrue(exception.getMessage().contains("999"));
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should update product successfully with valid data")
    void shouldUpdateProductSuccessfully() {
        // Arrange
        ProductRequest updateRequest = new ProductRequest();
        updateRequest.setName("Updated Laptop");
        updateRequest.setDescription("Updated description");
        updateRequest.setPrice(new BigDecimal("1299.99"));
        updateRequest.setQuantity(15);
        updateRequest.setCategory("Electronics");
        updateRequest.setBrand("UpdatedBrand");
        updateRequest.setActive(true);

        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setName("Updated Laptop");
        updatedProduct.setDescription("Updated description");
        updatedProduct.setPrice(new BigDecimal("1299.99"));
        updatedProduct.setQuantity(15);
        updatedProduct.setCategory("Electronics");
        updatedProduct.setBrand("UpdatedBrand");
        updatedProduct.setActive(true);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // Act
        ProductResponse response = productService.updateProduct(1L, updateRequest);

        // Assert - Response validation
        assertNotNull(response, "Response should not be null");
        assertEquals("Updated Laptop", response.getName(), "Name should be updated");
        assertEquals("Updated description", response.getDescription(), "Description should be updated");
        assertEquals(new BigDecimal("1299.99"), response.getPrice(), "Price should be updated");
        assertEquals(15, response.getQuantity(), "Quantity should be updated");
        assertEquals("UpdatedBrand", response.getBrand(), "Brand should be updated");
        
        // Assert - Verify repository interactions
        verify(productRepository, times(1)).findById(1L);
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, times(1)).save(productCaptor.capture());
        
        Product savedProduct = productCaptor.getValue();
        assertEquals(1L, savedProduct.getId(), "Product ID should remain unchanged");
        assertEquals("Updated Laptop", savedProduct.getName(), "Saved name should match update request");
        
        // Verify no other interactions
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    @DisplayName("Should deactivate product and set active to false")
    void shouldDeactivateProductSuccessfully() {
        // Arrange
        Product deactivatedProduct = new Product();
        deactivatedProduct.setId(1L);
        deactivatedProduct.setName("Test Laptop");
        deactivatedProduct.setActive(false);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(deactivatedProduct);

        // Act
        ProductResponse response = productService.deactivateProduct(1L);

        // Assert
        assertNotNull(response);
        assertFalse(response.getActive(), "Product should be deactivated");
        
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(productCaptor.capture());
        assertFalse(productCaptor.getValue().getActive());
    }

    @Test
    @DisplayName("Should delete product successfully when it exists")
    void shouldDeleteProductSuccessfully() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        doNothing().when(productRepository).delete(any(Product.class));

        // Act
        productService.deleteProduct(1L);

        // Assert
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).delete(testProduct);
    }

    @Test
    @DisplayName("Should search products and return scored results sorted by relevance")
    void shouldSearchProductsWithScoring() {
        // Arrange
        String keyword = "laptop";
        
        Product product1 = createProduct(1L, "Gaming Laptop", "Electronics", "BrandA");
        Product product2 = createProduct(2L, "Office Laptop", "Electronics", "BrandB");
        Product product3 = createProduct(3L, "Laptop Stand", "Accessories", "BrandC");
        
        List<Product> products = Arrays.asList(product1, product2, product3);
        
        when(productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrBrandContainingIgnoreCaseOrCategoryContainingIgnoreCase(
            keyword, keyword, keyword, keyword)).thenReturn(products);
        
        // Mock scoring service to return different scores
        when(searchScoringService.calculateScore(product1, keyword)).thenReturn(10);
        when(searchScoringService.calculateScore(product2, keyword)).thenReturn(8);
        when(searchScoringService.calculateScore(product3, keyword)).thenReturn(5);

        // Act
        PagedResponse<ProductResponse> response = productService.searchProductsPaged(keyword, 0, 10, "name", "asc");

        // Assert
        assertNotNull(response);
        assertEquals(3, response.getTotalElements());
        assertEquals(3, response.getContent().size());
        
        // Verify results are sorted by score (descending)
        List<ProductResponse> content = response.getContent();
        assertEquals(10, content.get(0).getSearchScore(), "First product should have highest score");
        assertEquals(8, content.get(1).getSearchScore(), "Second product should have middle score");
        assertEquals(5, content.get(2).getSearchScore(), "Third product should have lowest score");
        
        verify(searchScoringService, times(3)).calculateScore(any(Product.class), eq(keyword));
    }

    @Test
    @DisplayName("Should return paginated products with correct page metadata")
    void shouldReturnPaginatedProductsWithCorrectMetadata() {
        // Arrange
        List<Product> products = Arrays.asList(
            createProduct(1L, "Product 1", "Category1", "Brand1"),
            createProduct(2L, "Product 2", "Category1", "Brand1"),
            createProduct(3L, "Product 3", "Category1", "Brand1")
        );
        
        Page<Product> productPage = new PageImpl<>(products, PageRequest.of(0, 10), 3);
        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

        // Act
        PagedResponse<ProductResponse> response = productService.getAllProductsPaged(0, 10, "name", "asc");

        // Assert
        assertNotNull(response);
        assertEquals(3, response.getTotalElements(), "Total elements should be 3");
        assertEquals(1, response.getTotalPages(), "Total pages should be 1");
        assertEquals(0, response.getPageNumber(), "Current page should be 0");
        assertEquals(10, response.getPageSize(), "Page size should be 10");
        assertEquals(3, response.getContent().size(), "Content size should be 3");
        
        verify(productRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should filter products by category correctly")
    void shouldFilterProductsByCategory() {
        // Arrange
        String category = "Electronics";
        List<Product> electronicsProducts = Arrays.asList(
            createProduct(1L, "Laptop", "Electronics", "BrandA"),
            createProduct(2L, "Phone", "Electronics", "BrandB")
        );
        
        when(productRepository.findByCategory(category)).thenReturn(electronicsProducts);

        // Act
        List<ProductResponse> response = productService.getProductsByCategory(category);

        // Assert
        assertNotNull(response);
        assertEquals(2, response.size());
        response.forEach(product -> 
            assertEquals(category, product.getCategory(), "All products should be in Electronics category")
        );
        
        verify(productRepository, times(1)).findByCategory(category);
    }

    @Test
    @DisplayName("Should throw exception when creating product with null name")
    void shouldThrowExceptionWhenNameIsNull() {
        // Arrange
        testProductRequest.setName(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, 
            () -> productService.createProduct(testProductRequest),
            "Should throw exception for null product name"
        );
    }

    @Test
    @DisplayName("Should throw exception when creating product with empty name")
    void shouldThrowExceptionWhenNameIsEmpty() {
        // Arrange
        testProductRequest.setName("");

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> productService.createProduct(testProductRequest),
            "Should throw exception for empty product name"
        );
    }

    @Test
    @DisplayName("Should throw exception when creating product with negative price")
    void shouldThrowExceptionWhenPriceIsNegative() {
        // Arrange
        testProductRequest.setPrice(new BigDecimal("-10.00"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> productService.createProduct(testProductRequest),
            "Should throw exception for negative price"
        );
    }

    @Test
    @DisplayName("Should throw exception when creating product with null price")
    void shouldThrowExceptionWhenPriceIsNull() {
        // Arrange
        testProductRequest.setPrice(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> productService.createProduct(testProductRequest),
            "Should throw exception for null price"
        );
    }

    @Test
    @DisplayName("Should throw exception when creating product with negative quantity")
    void shouldThrowExceptionWhenQuantityIsNegative() {
        // Arrange
        testProductRequest.setQuantity(-5);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> productService.createProduct(testProductRequest),
            "Should throw exception for negative quantity"
        );
    }

    @Test
    @DisplayName("Should accept zero quantity for out of stock products")
    void shouldAcceptZeroQuantity() {
        // Arrange
        testProductRequest.setQuantity(0);
        testProduct.setQuantity(0);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        ProductResponse response = productService.createProduct(testProductRequest);

        // Assert
        assertNotNull(response);
        assertEquals(0, response.getQuantity(), "Should accept zero quantity");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    // Helper method to create test products
    private Product createProduct(Long id, String name, String category, String brand) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription("Description for " + name);
        product.setPrice(new BigDecimal("99.99"));
        product.setQuantity(10);
        product.setCategory(category);
        product.setBrand(brand);
        product.setActive(true);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return product;
    }
}
