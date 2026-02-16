<template>
  <div class="card">
    <div class="flex justify-center items-center gap-4">
      <button
        :disabled="currentPage === 0"
        :class="[
          'px-6 py-3 rounded-lg font-semibold transition-all',
          currentPage === 0
            ? 'bg-gray-200 text-gray-400 cursor-not-allowed'
            : 'bg-purple-600 text-white hover:bg-purple-700'
        ]"
        @click="$emit('page-change', currentPage - 1)"
      >
        ← Previous
      </button>
      
      <span class="text-gray-700 font-medium px-4">
        Page {{ currentPage + 1 }} of {{ totalPages }}
      </span>
      
      <button
        :disabled="currentPage === totalPages - 1"
        :class="[
          'px-6 py-3 rounded-lg font-semibold transition-all',
          currentPage === totalPages - 1
            ? 'bg-gray-200 text-gray-400 cursor-not-allowed'
            : 'bg-purple-600 text-white hover:bg-purple-700'
        ]"
        @click="$emit('page-change', currentPage + 1)"
      >
        Next →
      </button>
    </div>
  </div>
</template>

<script setup>
defineProps({
  currentPage: {
    type: Number,
    required: true
  },
  totalPages: {
    type: Number,
    required: true
  }
})

defineEmits(['page-change'])
</script>
