package com.example.demo.service;

import com.example.demo.entity.Product;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SearchScoringService {
    
    /**
     * Calculate search score for a product based on keyword match
     * 
     * Scoring rules:
     * - Exact name match: +10 points
     * - Partial name match: +5 points
     * - Category match: +2 points
     * - Brand match: +3 points
     * 
     * @param product The product to score
     * @param keyword The search keyword
     * @return The calculated score
     */
    public int calculateScore(Product product, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return 0;
        }
        
        int score = 0;
        String searchKeyword = keyword.toLowerCase().trim();
        String[] searchWords = searchKeyword.split("\\s+"); // Split into words
        
        // Check name
        if (product.getName() != null) {
            String productName = product.getName().toLowerCase();
            
            // Exact match: +10 points
            if (productName.equals(searchKeyword)) {
                score += 10;
                log.debug("Exact name match for '{}': +10 points", product.getName());
            }
            // Partial match: +5 points
            // Checks: full keyword in name, full name in keyword, OR word-level match
            else if (productName.contains(searchKeyword) || 
                     searchKeyword.contains(productName) ||
                     containsAnyWord(productName, searchWords)) {
                score += 5;
                log.debug("Partial name match for '{}': +5 points", product.getName());
            }
        }
        
        // Check category: +2 points
        if (product.getCategory() != null) {
            String productCategory = product.getCategory().toLowerCase();
            
            // Check if category matches any word in search or full keyword
            if (productCategory.equals(searchKeyword) || 
                searchKeyword.equals(productCategory) ||
                productCategory.contains(searchKeyword) || 
                searchKeyword.contains(productCategory) ||
                containsAnyWord(productCategory, searchWords)) {
                score += 2;
                log.debug("Category match for '{}': +2 points", product.getCategory());
            }
        }
        
        // Check brand: +3 points
        if (product.getBrand() != null) {
            String productBrand = product.getBrand().toLowerCase();
            
            // Hybrid matching approach to reduce false positives:
            // 1. Exact match: "dior" == "dior"
            // 2. Brand starts with keyword: "dior" starts with "dio" (autocomplete-style)
            // 3. Keyword starts with brand: "lg laptop" starts with "lg" (for short brands)
            // 4. Word-level match: multi-word searches
            if (productBrand.equals(searchKeyword) || 
                productBrand.startsWith(searchKeyword) ||
                searchKeyword.startsWith(productBrand) ||
                containsAnyWord(productBrand, searchWords)) {
                score += 3;
                log.debug("Brand match for '{}': +3 points", product.getBrand());
            }
        }
        
        // Check description for additional context (bonus +1 point)
        if (score == 0 && product.getDescription() != null) {
            String productDescription = product.getDescription().toLowerCase();
            if (productDescription.contains(searchKeyword)) {
                score += 1;
                log.debug("Description match: +1 point");
            }
        }
        
        log.debug("Total score for product '{}': {}", product.getName(), score);
        return score;
    }
    
    /**
     * Check if any word in the search matches the field value
     * 
     * Minimum word length is 3 to avoid false matches with common short words like:
     * - "a", "an", "at", "be", "by", "do", "go", "in", "is", "it", "of", "on", "or", "to", "up"
     * 
     * Examples of false matches with length < 3:
     * - Search "a laptop" would match brand "Camera" (contains "a")
     * - Search "go pro" would match brand "Logo" (contains "go")
     * - Search "in stock" would match category "Printing" (contains "in")
     * 
     * @param fieldValue The product field value (brand, category, etc.)
     * @param searchWords Array of words from search keyword
     * @return true if any word matches
     */
    private boolean containsAnyWord(String fieldValue, String[] searchWords) {
        // Minimum word length to check (3 characters)
        // Can be adjusted based on your needs:
        // - 1: Matches everything (too many false positives)
        // - 2: Still many false matches with common words
        // - 3: Good balance (recommended)
        // - 4: Very strict (might miss valid short brands like "BMW", "KFC")
        final int MIN_WORD_LENGTH = 3;
        
        for (String word : searchWords) {
            if (word.length() >= MIN_WORD_LENGTH && fieldValue.contains(word)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Calculate relevance percentage based on score
     * 
     * @param score The calculated score
     * @return Relevance percentage (0-100)
     */
    public int calculateRelevancePercentage(int score) {
        // Maximum possible score is 20 (10 + 5 + 2 + 3)
        // But we'll use 15 as max for better distribution
        int maxScore = 15;
        int percentage = (int) Math.min(100, (score * 100.0 / maxScore));
        return percentage;
    }
}
