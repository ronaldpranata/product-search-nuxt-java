<template>
  <div>
    <!-- Search Box -->
    <div class="card mb-8">
      <div class="relative mb-4">
        <input
          v-model="store.searchKeyword"
          type="text"
          placeholder="Search products (min 3 characters)..."
          class="w-full px-4 py-3 pr-12 text-lg border-2 border-gray-300 rounded-lg focus:outline-none focus:border-purple-600 focus:ring-2 focus:ring-purple-200 transition-all"
        />
        <span class="absolute right-4 top-1/2 -translate-y-1/2 text-2xl">
          🔍
        </span>
      </div>

      <!-- Search Info -->
      <div
        class="flex flex-wrap justify-between items-center gap-4 text-sm text-gray-600 mb-4"
      >
        <span :class="store.searchHintClass">
          {{ store.searchHint }}
        </span>
        <div class="flex gap-4">
          <span class="px-3 py-1 bg-gray-100 rounded-lg">
            📊 Total: {{ store.totalElements }}
          </span>
          <span class="px-3 py-1 bg-gray-100 rounded-lg">
            ⏱️ Debounce: 300ms
          </span>
        </div>
      </div>

      <!-- Filters -->
      <div class="flex flex-wrap gap-2">
        <button
          v-for="cat in categories"
          :key="cat.value"
          :class="[
            'px-4 py-2 rounded-lg border-2 transition-all',
            store.selectedCategory === cat.value
              ? 'bg-purple-600 text-white border-purple-600'
              : 'border-gray-300 hover:border-purple-600 hover:text-purple-600',
          ]"
          @click="store.setCategory(cat.value)"
        >
          {{ cat.label }}
        </button>
        <button
          :class="[
            'px-4 py-2 rounded-lg border-2 transition-all',
            store.activeOnly
              ? 'bg-purple-600 text-white border-purple-600'
              : 'border-gray-300 hover:border-purple-600 hover:text-purple-600',
          ]"
          @click="store.toggleActive()"
        >
          {{ store.activeOnly ? "✓ Active Only" : "Active Only" }}
        </button>

        <!-- Refresh Button -->
        <button
          class="px-4 py-2 rounded-lg border-2 border-gray-300 hover:border-green-600 hover:text-green-600 transition-all flex items-center gap-2"
          @click="store.fetchProducts()"
          :disabled="store.loading"
        >
          <span :class="{ 'animate-spin': store.loading }">🔄</span>
          <span>Refresh</span>
        </button>

        <!-- Reset Filters -->
        <button
          class="px-4 py-2 rounded-lg border-2 border-gray-300 hover:border-red-600 hover:text-red-600 transition-all"
          @click="store.resetFilters()"
        >
          Reset
        </button>
      </div>
    </div>

    <!-- Error Message -->
    <div
      v-if="store.error"
      class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 rounded-lg mb-8"
    >
      <p class="font-bold">❌ Error</p>
      <p>{{ store.error }}</p>
    </div>

    <!-- Loading State -->
    <div v-if="store.loading" class="text-center py-20">
      <div
        class="inline-block w-16 h-16 border-4 border-purple-600 border-t-transparent rounded-full animate-spin mb-4"
      ></div>
      <p class="text-gray-700 text-xl">Loading products...</p>
    </div>

    <!-- Search Results Summary -->
    <div
      v-if="
        store.searchKeyword &&
        store.searchKeyword.length >= 3 &&
        store.hasProducts
      "
      class="card mb-6"
    >
      <div class="flex items-center justify-between">
        <div>
          <h3 class="text-lg font-bold text-gray-800">
            🔍 Search Results for "{{ store.searchKeyword }}"
          </h3>
          <p class="text-sm text-gray-600 mt-1">
            Found {{ store.totalElements }} products sorted by relevance
          </p>
        </div>
        <div class="text-right">
          <p class="text-xs text-gray-500">Scoring:</p>
          <p class="text-xs text-gray-600">
            ⭐ Exact: 10 | Partial: 5 | Category: 2 | Brand: 3
          </p>
        </div>
      </div>
    </div>

    <!-- Products Grid -->
    <div
      v-if="!store.loading && store.hasProducts"
      class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6 mb-8"
    >
      <ProductCard
        v-for="product in store.products"
        :key="product.id"
        :product="product"
      />
    </div>

    <!-- Empty State -->
    <div
      v-else-if="!store.loading && !store.hasProducts"
      class="card text-center py-20"
    >
      <div class="text-6xl mb-4 opacity-30">📦</div>
      <h3 class="text-2xl font-bold text-gray-800 mb-2">No products found</h3>
      <p class="text-gray-600">Try adjusting your search or filters</p>
    </div>

    <!-- Pagination -->
    <Pagination
      v-if="store.totalPages > 1"
      :current-page="store.currentPage"
      :total-pages="store.totalPages"
      @page-change="handlePageChange"
    />
  </div>
</template>

<script setup>
// Use Pinia store
const store = useProductStore();
const { debounce } = useDebounce();

// SEO
useHead({
  title: "Product Search - Home",
  meta: [
    {
      name: "description",
      content:
        "Search and browse products with advanced filtering and pagination",
    },
  ],
});

// Categories
const categories = [
  { label: "All Products", value: null },
  { label: "Electronics", value: "Electronics" },
  { label: "Furniture", value: "Furniture" },
  { label: "Stationery", value: "Stationery" },
];

// Watch search keyword with debounce
watch(
  () => store.searchKeyword,
  () => {
    debounce(() => {
      if (store.searchKeyword.length === 0 || store.searchKeyword.length >= 3) {
        store.fetchProducts();
      }
    }, 300);
  },
);

// Watch filters without debounce
watch([() => store.selectedCategory, () => store.activeOnly], () => {
  store.fetchProducts();
});

// Methods
const handlePageChange = (page) => {
  store.setPage(page);
  store.fetchProducts();
  window.scrollTo({ top: 0, behavior: "smooth" });
};

// Initial load
onMounted(() => {
  store.fetchProducts();
});
</script>
