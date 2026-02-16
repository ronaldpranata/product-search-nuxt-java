-- Add indexes for search optimization

-- Index on name column for faster LIKE searches
CREATE INDEX idx_product_name ON products(name);

-- Index on description column
CREATE INDEX idx_product_description ON products(description);

-- Composite index for common queries
CREATE INDEX idx_product_active_category ON products(active, category);

-- Full-text index for better search performance (MySQL specific)
-- Uncomment if using MySQL 5.6+
-- ALTER TABLE products ADD FULLTEXT INDEX idx_fulltext_search (name, description);
