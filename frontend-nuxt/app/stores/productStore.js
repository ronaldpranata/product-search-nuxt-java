import { defineStore } from "pinia";

export const useProductStore = defineStore(
  "products",
  () => {
    const config = useRuntimeConfig();
    const apiBase = config.public.apiBase;

    // State
    const products = ref([]);
    const currentProduct = ref(null);
    const loading = ref(false);
    const error = ref(null);

    // Pagination state
    const currentPage = ref(0);
    const pageSize = ref(12);
    const totalElements = ref(0);
    const totalPages = ref(0);

    // Filter state
    const searchKeyword = ref("");
    const selectedCategory = ref(null);
    const activeOnly = ref(false);
    const lastUpdate = ref(null);

    // Getters (computed)
    const hasProducts = computed(() => products.value.length > 0);
    const activeProducts = computed(() =>
      products.value.filter((p) => p.active),
    );
    const productCount = computed(() => products.value.length);

    const searchHint = computed(() => {
      if (searchKeyword.value.length > 0 && searchKeyword.value.length < 3) {
        return "⚠️ Please enter at least 3 characters";
      }
      return "💡 Tip: Search is debounced (300ms delay)";
    });

    const searchHintClass = computed(() => {
      if (searchKeyword.value.length > 0 && searchKeyword.value.length < 3) {
        return "text-orange-600 font-medium";
      }
      return "text-gray-500";
    });

    // Actions
    const fetchProducts = async () => {
      loading.value = true;
      error.value = null;

      try {
        const params = new URLSearchParams({
          page: currentPage.value,
          size: pageSize.value,
          sortBy: "name",
          sortDir: "ASC",
        });

        if (searchKeyword.value && searchKeyword.value.length >= 3) {
          params.append("search", searchKeyword.value);
        }

        if (selectedCategory.value) {
          params.append("category", selectedCategory.value);
        }

        if (activeOnly.value) {
          params.append("activeOnly", "true");
        }

        const response = await $fetch(`${apiBase}/products/paged?${params}`);

        products.value = response.content;
        totalElements.value = response.totalElements;
        totalPages.value = response.totalPages;
        currentPage.value = response.pageNumber;
      } catch (err) {
        error.value = err.message || "Failed to fetch products";
        console.error("Error fetching products:", err);
      } finally {
        loading.value = false;
      }
    };

    const fetchProductById = async (id) => {
      //only loading if not find cache
      if (!currentProduct.value || currentProduct.value?.id !== id)
        loading.value = true;
      error.value = null;

      try {
        const response = await $fetch(`${apiBase}/products/${id}`);
        if (JSON.stringify(currentProduct.value) !== JSON.stringify(response)) {
          currentProduct.value = response;
        }

        return response;
      } catch (err) {
        error.value = err.message || "Failed to fetch product";
        console.error("Error fetching product:", err);
        throw err;
      } finally {
        loading.value = false;
      }
    };

    const createProduct = async (productData) => {
      loading.value = true;
      error.value = null;

      try {
        const response = await $fetch(`${apiBase}/products`, {
          method: "POST",
          body: productData,
        });

        // Refresh products list
        await fetchProducts();

        return response;
      } catch (err) {
        error.value = err.message || "Failed to create product";
        console.error("Error creating product:", err);
        throw err;
      } finally {
        loading.value = false;
      }
    };

    const updateProduct = async (id, productData) => {
      loading.value = true;
      error.value = null;

      try {
        const response = await $fetch(`${apiBase}/products/${id}`, {
          method: "PUT",
          body: productData,
        });

        // Refresh products list
        await fetchProducts();

        return response;
      } catch (err) {
        error.value = err.message || "Failed to update product";
        console.error("Error updating product:", err);
        throw err;
      } finally {
        loading.value = false;
      }
    };

    const deleteProduct = async (id) => {
      loading.value = true;
      error.value = null;

      try {
        await $fetch(`${apiBase}/products/${id}`, {
          method: "DELETE",
        });

        // Refresh products list
        await fetchProducts();
      } catch (err) {
        error.value = err.message || "Failed to delete product";
        console.error("Error deleting product:", err);
        throw err;
      } finally {
        loading.value = false;
      }
    };

    // Filter actions
    const setSearchKeyword = (keyword) => {
      searchKeyword.value = keyword;
      currentPage.value = 0;
    };

    const setCategory = (category) => {
      selectedCategory.value = category;
      currentPage.value = 0;
    };

    const toggleActive = () => {
      activeOnly.value = !activeOnly.value;
      currentPage.value = 0;
    };

    const setPage = (page) => {
      currentPage.value = page;
    };

    const resetFilters = () => {
      searchKeyword.value = "";
      selectedCategory.value = null;
      activeOnly.value = false;
      currentPage.value = 0;
    };

    return {
      // State
      products,
      currentProduct,
      loading,
      error,
      currentPage,
      pageSize,
      totalElements,
      totalPages,
      searchKeyword,
      selectedCategory,
      activeOnly,

      // Getters
      hasProducts,
      activeProducts,
      productCount,
      searchHint,
      searchHintClass,

      // Actions
      fetchProducts,
      fetchProductById,
      createProduct,
      updateProduct,
      deleteProduct,
      setSearchKeyword,
      setCategory,
      toggleActive,
      setPage,
      resetFilters,
    };
  },
  { persist: true },
);
