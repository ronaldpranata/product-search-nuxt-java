<script setup>
defineProps({
  product: {
    type: Object,
    required: true,
  },
  active: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["onPress"]);
const press = (data) => {
  emit("onPress", data);
};
const formatPrice = (price) => {
  return price.toFixed(2);
};
</script>

<template>
  <div :class="[{ 'is-active': active, 'product-card': true }]">
    <!-- Search Score Badge -->
    <div
      v-if="product.searchScore && product.searchScore > 0"
      class="product-score"
    >
      <span>⭐</span>
      <span>{{ product.searchScore }}</span>
    </div>

    <h3 class="product-name">
      {{ product.name }}
    </h3>

    <!-- Brand -->
    <p v-if="product.brand" class="product-brand">🏷️ {{ product.brand }}</p>

    <p class="product-description">
      {{ product.description }}
    </p>

    <div class="price-area">
      <span class="product-price"> ${{ formatPrice(product.price) }} </span>
      <span class="product-tqt"> Stock: {{ product.quantity }} </span>
    </div>

    <div class="cat-area">
      <span class="category">
        {{ product.category }}
      </span>
      <span
        :class="[
          'px-3 py-1 rounded-full text-xs font-medium',
          product.active
            ? 'bg-green-100 text-green-700'
            : 'bg-red-100 text-red-700',
        ]"
      >
        {{ product.active ? "Active" : "Inactive" }}
      </span>
    </div>

    <!-- View Details Button -->
    <div class="mt-4 pt-4 border-t border-gray-200 view-details">
      <span
        class="text-purple-600 text-sm font-medium hover:text-purple-700 flex items-center gap-2"
        @click="press(product)"
      >
        View Details
        <span>→</span>
      </span>
    </div>
  </div>
</template>

<style scoped>
.product-card {
  display: flex;
  flex-direction: column;
  background-color: #fff;
  border-radius: 10px;
  padding: 1rem;
  position: relative;
  gap: 10px;
}
.product-card.is-active {
  border: solid 2px red;
}
.product-card h3.product-name {
  font-size: 1.3rem;
  font-weight: bold;
}
.product-card .product-score {
  position: absolute;
  right: 10px;
  top: 10px;
}
.product-card .price-area {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.product-card .cat-area {
  display: flex;
  justify-content: space-between;
}
.product-card .view-details {
  display: flex;
  justify-content: flex-end;
  cursor: pointer;
}
</style>
