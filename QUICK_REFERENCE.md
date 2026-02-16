# 🚀 Quick Reference Card

## Start the Application

### H2 In-Memory (No Database Installation!)
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```
✅ Fastest way to start  
✅ No setup required  
✅ Perfect for testing  

### MySQL (Production-Ready)
```bash
docker-compose up -d
./mvnw spring-boot:run
```
✅ Data persistence  
✅ Production-ready  
✅ Scalable  

## Access Points

| Service | URL | Credentials |
|---------|-----|-------------|
| **API** | http://localhost:8080 | - |
| **Health Check** | http://localhost:8080/actuator/health | - |
| **H2 Console** | http://localhost:8080/h2-console | URL: `jdbc:h2:mem:demo_db`<br>User: `sa`<br>Pass: (empty) |

## Quick API Tests

### Get All Products
```bash
curl http://localhost:8080/api/v1/products
```

### Create Product
```bash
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

### Get Product by ID
```bash
curl http://localhost:8080/api/v1/products/1
```

### Update Product
```bash
curl -X PUT http://localhost:8080/api/v1/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Laptop",
    "price": 1099.99,
    "quantity": 15,
    "category": "Electronics"
  }'
```

### Delete Product
```bash
curl -X DELETE http://localhost:8080/api/v1/products/1
```

### Search Products
```bash
curl "http://localhost:8080/api/v1/products?search=laptop"
```

### Filter by Category
```bash
curl "http://localhost:8080/api/v1/products?category=Electronics"
```

## All API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/products` | Create product |
| GET | `/api/v1/products` | Get all products |
| GET | `/api/v1/products/paged` | Get products (paginated) |
| GET | `/api/v1/products/{id}` | Get by ID |
| GET | `/api/v1/products?category=X` | Filter by category |
| GET | `/api/v1/products?search=X` | Search |
| GET | `/api/v1/products?activeOnly=true` | Active only |
| PUT | `/api/v1/products/{id}` | Update |
| PATCH | `/api/v1/products/{id}/deactivate` | Deactivate |
| DELETE | `/api/v1/products/{id}` | Delete |

## Pagination

### Get Paginated Products
```bash
curl "http://localhost:8080/api/v1/products/paged?page=0&size=10&sortBy=name&sortDir=ASC"
```

### Parameters
- `page` (default: 0) - Page number
- `size` (default: 10) - Items per page
- `sortBy` (default: id) - Sort field
- `sortDir` (default: ASC) - Sort direction
- `category` - Filter by category
- `search` - Search keyword
- `activeOnly` - Active products only

### Examples
```bash
# First page, 10 items
curl "http://localhost:8080/api/v1/products/paged"

# Second page, 20 items
curl "http://localhost:8080/api/v1/products/paged?page=1&size=20"

# Sort by price (high to low)
curl "http://localhost:8080/api/v1/products/paged?sortBy=price&sortDir=DESC"

# Filter Electronics, sorted by name
curl "http://localhost:8080/api/v1/products/paged?category=Electronics&sortBy=name"
```

## Switch Database

### Use H2
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

### Use MySQL
```bash
./mvnw spring-boot:run
```

### Use Production Config
```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## Build & Package

### Build
```bash
./mvnw clean package
```

### Build without tests
```bash
./mvnw clean package -DskipTests
```

### Run JAR
```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## Testing

### Run automated tests
```bash
./test-api.sh
```

### Run unit tests
```bash
./mvnw test
```

### Import Postman collection
```
Product_API.postman_collection.json
```

## Docker Commands

### Start MySQL
```bash
docker-compose up -d
```

### Stop MySQL
```bash
docker-compose down
```

### Stop and remove data
```bash
docker-compose down -v
```

### View logs
```bash
docker-compose logs -f
```

## Logs

### View application logs
```bash
tail -f logs/application.log
```

### View error logs
```bash
tail -f logs/error.log
```

## Troubleshooting

### Port 8080 in use
```yaml
# Edit application.yaml
server:
  port: 8081
```

### MySQL connection failed
```bash
# Check MySQL is running
docker ps

# Check credentials in application.yaml
```

### H2 console not accessible
```bash
# Ensure H2 profile is active
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2

# Access at: http://localhost:8080/h2-console
```

## Documentation

| File | Description |
|------|-------------|
| README.md | Main documentation |
| QUICKSTART.md | Quick setup guide |
| H2_SETUP.md | H2 complete guide |
| DATABASE_COMPARISON.md | MySQL vs H2 |
| IMPLEMENTATION_GUIDE.md | Implementation details |
| DEPLOYMENT.md | Production deployment |

## Sample Data

The application auto-loads 5 products:
1. Laptop - $999.99
2. Wireless Mouse - $29.99
3. Office Chair - $199.99
4. Desk Lamp - $39.99
5. Notebook - $9.99

## Environment Variables

```bash
export DATABASE_URL=jdbc:mysql://localhost:3306/demo_db
export DATABASE_USERNAME=root
export DATABASE_PASSWORD=password
export SERVER_PORT=8080
export SPRING_PROFILES_ACTIVE=h2
```

## Common Commands

```bash
# Start with H2
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2

# Start with MySQL
docker-compose up -d && ./mvnw spring-boot:run

# Build
./mvnw clean package -DskipTests

# Test
./test-api.sh

# View logs
tail -f logs/application.log

# Stop
Ctrl+C
```

## Quick Decision Guide

**Choose H2 if:**
- 🚀 Want to start immediately
- 🧪 Testing and development
- 💻 Local development only
- 🔄 Don't need persistence

**Choose MySQL if:**
- 🏭 Production deployment
- 💾 Need data persistence
- 📈 Scalability required
- 👥 Multiple users

---

**Fastest Start:**
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
curl http://localhost:8080/api/v1/products
```

**Production Start:**
```bash
docker-compose up -d
./mvnw spring-boot:run
```

---

Print this card and keep it handy! 📋
