/**
 * Product API Client - Vanilla JavaScript (Interview Ready)
 * 
 * Uses native fetch API - works in any JavaScript environment
 * No framework dependencies - perfect for interviews
 * 
 * Features:
 * - Simple and easy to understand
 * - Proper error handling
 * - Works with any framework (Vue, React, Angular, vanilla JS)
 * - RESTful API patterns
 */

const API_BASE = 'http://localhost:8080/api'

/**
 * GET all products with pagination and search
 * @param {Object} params - Query parameters
 * @returns {Promise<Object>} Paged response with products
 */
export async function getProducts(params = {}) {
  try {
    // Build query string from params
    const queryString = new URLSearchParams(params).toString()
    const url = `${API_BASE}/products/paged${queryString ? '?' + queryString : ''}`
    
    const response = await fetch(url)
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    return await response.json()
  } catch (error) {
    console.error('Error fetching products:', error)
    throw error
  }
}

/**
 * GET single product by ID
 * @param {number|string} id - Product ID
 * @returns {Promise<Object>} Product object
 */
export async function getProductById(id) {
  try {
    const response = await fetch(`${API_BASE}/products/${id}`)
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    return await response.json()
  } catch (error) {
    console.error('Error fetching product:', error)
    throw error
  }
}

/**
 * POST create new product
 * @param {Object} productData - Product data
 * @returns {Promise<Object>} Created product
 */
export async function createProduct(productData) {
  try {
    const response = await fetch(`${API_BASE}/products`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(productData)
    })
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    return await response.json()
  } catch (error) {
    console.error('Error creating product:', error)
    throw error
  }
}

/**
 * PUT update existing product
 * @param {number|string} id - Product ID
 * @param {Object} productData - Updated product data
 * @returns {Promise<Object>} Updated product
 */
export async function updateProduct(id, productData) {
  try {
    const response = await fetch(`${API_BASE}/products/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(productData)
    })
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    return await response.json()
  } catch (error) {
    console.error('Error updating product:', error)
    throw error
  }
}

/**
 * DELETE product
 * @param {number|string} id - Product ID
 * @returns {Promise<boolean>} Success status
 */
export async function deleteProduct(id) {
  try {
    const response = await fetch(`${API_BASE}/products/${id}`, {
      method: 'DELETE'
    })
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    return true
  } catch (error) {
    console.error('Error deleting product:', error)
    throw error
  }
}

/**
 * Search products (convenience method)
 * @param {string} query - Search query
 * @param {number} page - Page number
 * @param {number} size - Page size
 * @returns {Promise<Object>} Search results
 */
export async function searchProducts(query, page = 0, size = 10) {
  return getProducts({
    search: query,
    page,
    size
  })
}

// Example usage:
/*
// Get all products
const products = await getProducts({ page: 0, size: 10 })

// Search products
const results = await searchProducts('laptop', 0, 10)

// Get single product
const product = await getProductById(1)

// Create product
const newProduct = await createProduct({
  name: 'New Product',
  price: 99.99,
  quantity: 10
})

// Update product
const updated = await updateProduct(1, {
  name: 'Updated Name',
  price: 149.99
})

// Delete product
await deleteProduct(1)
*/
