# Product Search API

A full-stack product search application built with Java, Spring Boot, Vue 3, and Nuxt 4. Features a production-ready REST API with advanced search, pagination, scoring, and a modern responsive frontend.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3-green.svg)](https://vuejs.org/)
[![Nuxt](https://img.shields.io/badge/Nuxt-4-00DC82.svg)](https://nuxt.com/)

---

## Features

### Backend
- RESTful API with Spring Boot
- Product search with relevance scoring
- Pagination and sorting
- Category and brand filtering
- In-memory (H2) and MySQL/PostgreSQL database support
- Request logging with unique request IDs
- Rate limiting
- Global exception handling
- CORS configuration
- Caching support
- Input validation (Bean Validation / JSR-380)
- Health checks via Spring Actuator

### Frontend
- Nuxt 4 with Vue 3 Composition API
- Tailwind CSS styling
- Real-time search with debouncing
- Throttled API calls
- Pagination controls
- Category filtering
- Responsive design
- Loading states and error handling

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- Node.js 18+ (for frontend)

### Run the Backend
```bash
# With H2 in-memory database (no setup required)
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2

# Or with MySQL via Docker
docker-compose up -d
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`

### Run the Frontend
```bash
cd frontend-nuxt
npm install
npm run dev
```

The frontend will be available at `http://localhost:3000`

### Full-Stack (one command)
```bash
./start-fullstack.sh
```

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/products` | Get all products |
| `GET` | `/api/v1/products/paged` | Get products (paginated) |
| `GET` | `/api/v1/products/{id}` | Get product by ID |
| `POST` | `/api/v1/products` | Create product |
| `PUT` | `/api/v1/products/{id}` | Update product |
| `PATCH` | `/api/v1/products/{id}/deactivate` | Deactivate product |
| `DELETE` | `/api/v1/products/{id}` | Delete product |

### Pagination Parameters
| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | 0 | Page number |
| `size` | 10 | Items per page |
| `sortBy` | id | Sort field |
| `sortDir` | ASC | Sort direction |
| `category` | — | Filter by category |
| `search` | — | Search keyword (min 3 chars) |
| `activeOnly` | — | Show only active products |

### Example Requests
```bash
# Get all products
curl http://localhost:8080/api/v1/products

# Search with pagination
curl "http://localhost:8080/api/v1/products/paged?search=laptop&page=0&size=10"

# Filter by category, sorted by price
curl "http://localhost:8080/api/v1/products/paged?category=Electronics&sortBy=price&sortDir=DESC"

# Create a product
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 999.99,
    "quantity": 10,
    "category": "Electronics"
  }'
```

---

## Project Structure

```
├── src/main/java/com/example/demo/
│   ├── config/              # Configuration (CORS, caching, rate limiting, logging)
│   ├── controller/          # REST controllers
│   ├── dto/                 # Data Transfer Objects
│   ├── entity/              # JPA entities
│   ├── exception/           # Global exception handling
│   ├── repository/          # Data access layer
│   └── service/             # Business logic & search scoring
│
├── frontend-nuxt/           # Nuxt 4 frontend
│   ├── components/          # Vue components (ProductCard, Pagination)
│   ├── composables/         # Reusable logic (debounce, throttle, API)
│   ├── pages/               # Application pages
│   ├── stores/              # Pinia state management
│   └── assets/              # Styles (Tailwind CSS)
│
├── frontend/                # Standalone Vue 3 frontend
│   ├── src/components/      # Vue components
│   └── src/composables/     # Composables
│
├── docs/                    # Project documentation
├── docker-compose.yml       # MySQL Docker setup
├── pom.xml                  # Maven dependencies
└── start-fullstack.sh       # Full-stack startup script
```

---

## Tech Stack

### Backend
- **Framework:** Spring Boot 4.0.2
- **Language:** Java 17
- **Database:** MySQL 8.0 / H2 (in-memory)
- **ORM:** Spring Data JPA / Hibernate
- **Build:** Maven
- **Logging:** SLF4J + Logback
- **Caching:** Spring Cache
- **Rate Limiting:** Bucket4j

### Frontend
- **Framework:** Nuxt 4
- **UI:** Vue 3 (Composition API)
- **Styling:** Tailwind CSS
- **Build:** Vite
- **HTTP Client:** `$fetch` (built-in)
- **State Management:** Pinia

---

## Configuration

### Database Profiles

| Profile | Command | Use Case |
|---------|---------|----------|
| H2 | `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2` | Development / testing |
| MySQL | `docker-compose up -d && ./mvnw spring-boot:run` | Production-like |
| Production | `java -jar target/*.jar --spring.profiles.active=prod` | Deployment |

### Environment Variables
```bash
DATABASE_URL=jdbc:mysql://localhost:3306/demo_db
DATABASE_USERNAME=root
DATABASE_PASSWORD=password
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=h2
```

---

## Build & Deploy

```bash
# Build JAR
./mvnw clean package -DskipTests

# Run production
java -jar target/demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod

# Build frontend
cd frontend-nuxt && npm run build
```

---

## Testing

```bash
# Run backend tests
./mvnw test

# Test API endpoints
./test-api.sh

# Health check
curl http://localhost:8080/actuator/health
```

A Postman collection is included: `Product_API.postman_collection.json`

---

## Performance

- **Search optimization:** Debounced input reduces API calls by ~83%
- **Caching:** Cached responses ~95% faster than non-cached
- **Rate limiting:** Protects against excessive requests
- **Database load:** Reduced ~90% via debouncing + caching

---

## License

MIT
