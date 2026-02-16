<template>
  <div class="container-web">
    <!-- Header -->
    <header>
      <div class="header-area">
        <NuxtLink to="/">
          <h1>🛍️ Product Search</h1>
          <p>Nuxt 4 with Composition API, Debouncing & Pagination</p>
        </NuxtLink>
      </div>
    </header>

    <!-- Main Content -->
    <main>
      <div class="main-area">
        <slot />
      </div>
    </main>

    <!-- Footer -->
    <footer class="bg-gray-800 text-white py-6 px-4 mt-12">
      <div class="max-w-7xl mx-auto text-center">
        <p class="text-sm opacity-75">
          Built with ❤️ using Nuxt 4 & Spring Boot
        </p>
        <div class="mt-2 flex justify-center gap-4 text-xs">
          <NuxtLink to="/" class="hover:text-purple-400 transition-colors">
            Home
          </NuxtLink>
          <NuxtLink to="/about" class="hover:text-purple-400 transition-colors">
            About
          </NuxtLink>
          <a
            :href="config.public.githubUrl"
            target="_blank"
            class="hover:text-purple-400 transition-colors"
          >
            GitHub
          </a>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
const config = useRuntimeConfig();
</script>

<style scoped>
.container-web {
  min-height: 100vh;
}
.header-area {
  display: flex;
  justify-content: center;
  align-items: center;
  text-align: center;
  padding: 1rem;
  font-size: 1.3rem;
  color: #fff;
}
.main-area {
  padding: 1rem 2rem;
}
</style>
