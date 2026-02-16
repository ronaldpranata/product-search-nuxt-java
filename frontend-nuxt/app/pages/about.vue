<template>
  <div class="max-w-4xl mx-auto">
    <div class="card">
      <h1 class="text-3xl font-bold text-gray-800 mb-6">
        📚 About This Project
      </h1>

      <div class="prose prose-lg max-w-none">
        <section class="mb-8">
          <h2 class="text-2xl font-semibold text-gray-800 mb-4">
            🎯 What is This?
          </h2>
          <p class="text-gray-600 leading-relaxed">
            This is a comprehensive learning project for mastering Java, Spring Boot, and modern web development.
            It features a fully functional product search application with extensive learning materials.
          </p>
        </section>

        <section class="mb-8">
          <h2 class="text-2xl font-semibold text-gray-800 mb-4">
            🚀 Features
          </h2>
          <ul class="list-disc list-inside text-gray-600 space-y-2">
            <li>Real-time product search with debouncing</li>
            <li>Advanced filtering by category and status</li>
            <li>Pagination with smooth navigation</li>
            <li>Search relevance scoring</li>
            <li>Responsive design with Tailwind CSS</li>
            <li>RESTful API with Spring Boot</li>
          </ul>
        </section>

        <section class="mb-8">
          <h2 class="text-2xl font-semibold text-gray-800 mb-4">
            🛠️ Tech Stack
          </h2>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div class="bg-purple-50 p-4 rounded-lg">
              <h3 class="font-semibold text-purple-800 mb-2">Backend</h3>
              <ul class="text-sm text-gray-600 space-y-1">
                <li>• Java 17</li>
                <li>• Spring Boot 3.2</li>
                <li>• Spring Data JPA</li>
                <li>• H2 Database</li>
                <li>• Maven</li>
              </ul>
            </div>
            <div class="bg-indigo-50 p-4 rounded-lg">
              <h3 class="font-semibold text-indigo-800 mb-2">Frontend</h3>
              <ul class="text-sm text-gray-600 space-y-1">
                <li>• Nuxt 4</li>
                <li>• Vue 3 Composition API</li>
                <li>• Tailwind CSS</li>
                <li>• TypeScript</li>
              </ul>
            </div>
          </div>
        </section>

        <section class="mb-8">
          <h2 class="text-2xl font-semibold text-gray-800 mb-4">
            📖 Learning Materials
          </h2>
          <p class="text-gray-600 leading-relaxed mb-4">
            This project includes 10+ comprehensive guides covering:
          </p>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
            <div class="flex items-start gap-2">
              <span class="text-green-500 mt-1">✓</span>
              <span class="text-gray-600">Java Concepts (OOP, Generics, Lambda)</span>
            </div>
            <div class="flex items-start gap-2">
              <span class="text-green-500 mt-1">✓</span>
              <span class="text-gray-600">Stream API & Collectors</span>
            </div>
            <div class="flex items-start gap-2">
              <span class="text-green-500 mt-1">✓</span>
              <span class="text-gray-600">Spring Boot Annotations</span>
            </div>
            <div class="flex items-start gap-2">
              <span class="text-green-500 mt-1">✓</span>
              <span class="text-gray-600">Dependency Injection</span>
            </div>
            <div class="flex items-start gap-2">
              <span class="text-green-500 mt-1">✓</span>
              <span class="text-gray-600">Java vs JavaScript</span>
            </div>
            <div class="flex items-start gap-2">
              <span class="text-green-500 mt-1">✓</span>
              <span class="text-gray-600">Best Practices</span>
            </div>
          </div>
        </section>

        <section class="mb-8">
          <h2 class="text-2xl font-semibold text-gray-800 mb-4">
            🔗 Links
          </h2>
          <div class="flex flex-wrap gap-4">
            <a 
              href="https://github.com/ronaldpranata/product-search-learning" 
              target="_blank"
              class="inline-flex items-center gap-2 px-6 py-3 bg-gray-800 text-white rounded-lg hover:bg-gray-700 transition-colors"
            >
              <span>GitHub Repository</span>
              <span>→</span>
            </a>
            <NuxtLink 
              to="/"
              class="inline-flex items-center gap-2 px-6 py-3 bg-purple-600 text-white rounded-lg hover:bg-purple-700 transition-colors"
            >
              <span>Back to Search</span>
              <span>→</span>
            </NuxtLink>
          </div>
        </section>

        <section>
          <h2 class="text-2xl font-semibold text-gray-800 mb-4">
            👨‍💻 Author
          </h2>
          <p class="text-gray-600 leading-relaxed">
            Built with ❤️ for learning Java and Spring Boot.
            This project is open source and available for educational purposes.
          </p>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
// SEO
useHead({
  title: 'About - Product Search',
  meta: [
    { name: 'description', content: 'Learn about the Product Search learning project built with Java, Spring Boot, and Nuxt' }
  ]
})
</script>

<style scoped>
.prose {
  max-width: none;
}
</style>
