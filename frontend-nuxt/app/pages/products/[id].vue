<template>
  <div>
    <!-- Loading State -->
    <div v-if="pending" class="text-center py-20">
      <div class="inline-block w-16 h-16 border-4 border-purple-600 border-t-transparent rounded-full animate-spin mb-4"></div>
      <p class="text-gray-700 text-xl">Loading product...</p>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="card text-center py-20">
      <div class="text-6xl mb-4">❌</div>
      <h2 class="text-2xl font-bold text-gray-800 mb-2">Product Not Found</h2>
      <p class="text-gray-600 mb-6">{{ error.message || error }}</p>
      <NuxtLink 
        to="/"
        class="inline-flex items-center gap-2 px-6 py-3 bg-purple-600 text-white rounded-lg hover:bg-purple-700 transition-colors"
      >
        <span>← Back to Products</span>
      </NuxtLink>
    </div>

    <!-- Product Details -->
    <div v-else-if="product" class="max-w-4xl mx-auto">
      <!-- Breadcrumb -->
      <nav class="mb-6 text-sm">
        <ol class="flex items-center gap-2 text-gray-600">
          <li>
            <NuxtLink to="/" class="hover:text-purple-600 transition-colors">
              Home
            </NuxtLink>
          </li>
          <li>/</li>
          <li>
            <NuxtLink to="/" class="hover:text-purple-600 transition-colors">
              Products
            </NuxtLink>
          </li>
          <li>/</li>
          <li class="text-gray-800 font-medium">{{ product.name }}</li>
        </ol>
      </nav>

      <div class="card">
        <!-- Product Header -->
        <div class="flex items-start justify-between mb-6">
          <div>
            <h1 class="text-3xl font-bold text-gray-800 mb-2">
              {{ product.name }}
            </h1>
            <div class="flex items-center gap-3">
              <span class="px-3 py-1 bg-purple-100 text-purple-800 rounded-full text-sm font-medium">
                {{ product.category }}
              </span>
              <span 
                :class="[
                  'px-3 py-1 rounded-full text-sm font-medium',
                  product.active 
                    ? 'bg-green-100 text-green-800' 
                    : 'bg-gray-100 text-gray-800'
                ]"
              >
                {{ product.active ? '✓ Active' : 'Inactive' }}
              </span>
            </div>
          </div>
          <div class="text-right">
            <div class="text-3xl font-bold text-purple-600">
              ${{ product.price }}
            </div>
            <div class="text-sm text-gray-500 mt-1">
              {{ product.quantity }} in stock
            </div>
          </div>
        </div>

        <!-- Product Details -->
        <div class="border-t border-gray-200 pt-6">
          <h2 class="text-xl font-semibold text-gray-800 mb-4">Description</h2>
          <p class="text-gray-600 leading-relaxed mb-6">
            {{ product.description }}
          </p>

          <!-- Product Info Grid -->
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
            <div class="bg-gray-50 p-4 rounded-lg">
              <h3 class="text-sm font-semibold text-gray-500 mb-2">Product ID</h3>
              <p class="text-gray-800 font-mono">{{ product.id }}</p>
            </div>
            <div class="bg-gray-50 p-4 rounded-lg">
              <h3 class="text-sm font-semibold text-gray-500 mb-2">Brand</h3>
              <p class="text-gray-800">{{ product.brand || 'N/A' }}</p>
            </div>
            <div class="bg-gray-50 p-4 rounded-lg">
              <h3 class="text-sm font-semibold text-gray-500 mb-2">Created At</h3>
              <p class="text-gray-800">{{ formatDate(product.createdAt) }}</p>
            </div>
            <div class="bg-gray-50 p-4 rounded-lg">
              <h3 class="text-sm font-semibold text-gray-500 mb-2">Updated At</h3>
              <p class="text-gray-800">{{ formatDate(product.updatedAt) }}</p>
            </div>
          </div>

          <!-- Actions -->
          <div class="flex gap-4 pt-6 border-t border-gray-200">
            <button 
              class="flex-1 px-6 py-3 bg-purple-600 text-white rounded-lg hover:bg-purple-700 transition-colors font-medium"
              @click="addToCart"
            >
              Add to Cart
            </button>
            <NuxtLink 
              to="/"
              class="px-6 py-3 border-2 border-gray-300 text-gray-700 rounded-lg hover:border-purple-600 hover:text-purple-600 transition-colors font-medium"
            >
              Back to Products
            </NuxtLink>
          </div>
        </div>
      </div>

      <!-- Related Products Section (placeholder) -->
      <div class="mt-8">
        <h2 class="text-2xl font-bold text-gray-800 mb-4">
          Related Products
        </h2>
        <div class="card text-center py-12">
          <p class="text-gray-500">
            Related products feature coming soon...
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
const route = useRoute()

// Composables
const { getProductById } = useProductApi()

// Use useFetch with reactive product ID
const { data, pending, error } = await getProductById(route.params.id)

// Computed product from data
const product = computed(() => data.value)

// Format date
const formatDate = (dateString) => {
  if (!dateString) return 'N/A'
  const date = new Date(dateString)
  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// Add to cart (placeholder)
const addToCart = () => {
  alert(`Added "${product.value.name}" to cart!`)
}

// SEO
useHead(() => ({
  title: product.value ? `${product.value.name} - Product Search` : 'Loading...',
  meta: [
    { 
      name: 'description', 
      content: product.value?.description || 'Product details' 
    }
  ]
}))
</script>
