package com.example.demo.repository;

import com.example.demo.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Product entity.
 * Uses Spring Data JPA method name query derivation - no manual @Query needed!
 * 
 * Spring Data JPA automatically generates SQL from method names:
 * - findBy[Field] → WHERE field = ?
 * - findBy[Field]Containing → WHERE field LIKE %?%
 * - findBy[Field]IgnoreCase → WHERE LOWER(field) = LOWER(?)
 * - findBy[Field]And[Field2] → WHERE field1 = ? AND field2 = ?
 * - findBy[Field]Or[Field2] → WHERE field1 = ? OR field2 = ?
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // ============================================
    // Basic Queries (ORM auto-generates SQL!)
    // ============================================
    
    /**
     * Find all active products
     * Generated SQL: SELECT * FROM products WHERE active = true
     */
    List<Product> findByActiveTrue();
    
    /**
     * Find products by category
     * Generated SQL: SELECT * FROM products WHERE category = ?
     */
    List<Product> findByCategory(String category);
    
    /**
     * Find products by brand
     * Generated SQL: SELECT * FROM products WHERE brand = ?
     */
    List<Product> findByBrand(String brand);
    
    /**
     * Find active product by ID
     * Generated SQL: SELECT * FROM products WHERE id = ? AND active = true
     */
    Optional<Product> findByIdAndActiveTrue(Long id);
    
    // ============================================
    // Search Queries (No @Query annotation needed!)
    // ============================================
    
    /**
     * Search products by name (case-insensitive, partial match)
     * Generated SQL: SELECT * FROM products WHERE LOWER(name) LIKE LOWER('%?%')
     */
    List<Product> findByNameContainingIgnoreCase(String keyword);
    
    /**
     * Search products by description (case-insensitive, partial match)
     * Generated SQL: SELECT * FROM products WHERE LOWER(description) LIKE LOWER('%?%')
     */
    List<Product> findByDescriptionContainingIgnoreCase(String keyword);
    
    /**
     * Search products by brand (case-insensitive, partial match)
     * Generated SQL: SELECT * FROM products WHERE LOWER(brand) LIKE LOWER('%?%')
     */
    List<Product> findByBrandContainingIgnoreCase(String keyword);
    
    /**
     * Search products by category (case-insensitive, partial match)
     * Generated SQL: SELECT * FROM products WHERE LOWER(category) LIKE LOWER('%?%')
     */
    List<Product> findByCategoryContainingIgnoreCase(String keyword);
    
    /**
     * Search products across all text fields (name, description, brand, category)
     * Generated SQL: SELECT * FROM products WHERE 
     *                LOWER(name) LIKE LOWER('%?%') OR 
     *                LOWER(description) LIKE LOWER('%?%') OR
     *                LOWER(brand) LIKE LOWER('%?%') OR
     *                LOWER(category) LIKE LOWER('%?%')
     */
    List<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrBrandContainingIgnoreCaseOrCategoryContainingIgnoreCase(
            String name, String description, String brand, String category);
    
    // ============================================
    // Paginated Queries
    // ============================================
    
    /**
     * Find all active products with pagination
     * Generated SQL: SELECT * FROM products WHERE active = true LIMIT ? OFFSET ?
     */
    Page<Product> findByActiveTrue(Pageable pageable);
    
    /**
     * Find products by category with pagination
     * Generated SQL: SELECT * FROM products WHERE category = ? LIMIT ? OFFSET ?
     */
    Page<Product> findByCategory(String category, Pageable pageable);
    
    /**
     * Find products by brand with pagination
     * Generated SQL: SELECT * FROM products WHERE brand = ? LIMIT ? OFFSET ?
     */
    Page<Product> findByBrand(String brand, Pageable pageable);
    
    /**
     * Search products by name with pagination
     * Generated SQL: SELECT * FROM products WHERE LOWER(name) LIKE LOWER('%?%') LIMIT ? OFFSET ?
     */
    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
    
    // ============================================
    // Advanced Queries
    // ============================================
    
    /**
     * Find products by price range
     * Generated SQL: SELECT * FROM products WHERE price BETWEEN ? AND ?
     */
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Find products by brand and category
     * Generated SQL: SELECT * FROM products WHERE brand = ? AND category = ?
     */
    List<Product> findByBrandAndCategory(String brand, String category);
    
    /**
     * Find products by brand and active status
     * Generated SQL: SELECT * FROM products WHERE brand = ? AND active = ?
     */
    List<Product> findByBrandAndActive(String brand, Boolean active);
    
    /**
     * Find top 10 newest active products
     * Generated SQL: SELECT * FROM products WHERE active = true ORDER BY created_at DESC LIMIT 10
     */
    List<Product> findTop10ByActiveTrueOrderByCreatedAtDesc();
    
    /**
     * Find products by multiple brands
     * Generated SQL: SELECT * FROM products WHERE brand IN (?, ?, ...)
     */
    List<Product> findByBrandIn(List<String> brands);
    
    /**
     * Find products with price less than specified amount
     * Generated SQL: SELECT * FROM products WHERE price < ?
     */
    List<Product> findByPriceLessThan(BigDecimal price);
    
    /**
     * Find products with price greater than specified amount
     * Generated SQL: SELECT * FROM products WHERE price > ?
     */
    List<Product> findByPriceGreaterThan(BigDecimal price);
    
    /**
     * Find products by name starting with prefix
     * Generated SQL: SELECT * FROM products WHERE name LIKE '?%'
     */
    List<Product> findByNameStartingWithIgnoreCase(String prefix);
    
    // ============================================
    // Count Queries
    // ============================================
    
    /**
     * Count products by brand
     * Generated SQL: SELECT COUNT(*) FROM products WHERE brand = ?
     */
    long countByBrand(String brand);
    
    /**
     * Count products by category
     * Generated SQL: SELECT COUNT(*) FROM products WHERE category = ?
     */
    long countByCategory(String category);
    
    /**
     * Count active products
     * Generated SQL: SELECT COUNT(*) FROM products WHERE active = true
     */
    long countByActiveTrue();
    
    // ============================================
    // Exists Queries
    // ============================================
    
    /**
     * Check if product exists by name
     * Generated SQL: SELECT EXISTS(SELECT 1 FROM products WHERE name = ?)
     */
    boolean existsByName(String name);
    
    /**
     * Check if product exists by brand and name
     * Generated SQL: SELECT EXISTS(SELECT 1 FROM products WHERE brand = ? AND name = ?)
     */
    boolean existsByBrandAndName(String brand, String name);
    
    // ============================================
    // Delete Queries
    // ============================================
    
    /**
     * Delete products by brand
     * Generated SQL: DELETE FROM products WHERE brand = ?
     */
    void deleteByBrand(String brand);
    
    /**
     * Delete inactive products and return count
     * Generated SQL: DELETE FROM products WHERE active = false
     */
    long deleteByActiveFalse();
}
