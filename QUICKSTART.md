# Quick Start Guide

## 🚀 Fastest Way to Start (No Database Installation!)

### Run with H2 In-Memory Database

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

**That's it!** The application is now running with:
- ✅ In-memory H2 database (no installation needed)
- ✅ 5 sample products pre-loaded
- ✅ API ready at http://localhost:8080
- ✅ H2 Console at http://localhost:8080/h2-console

**Test immediately:**
```bash
curl http://localhost:8080/api/v1/products
```

📖 **For complete H2 documentation, see [H2_SETUP.md](H2_SETUP.md)**

---

## Option 1: Using Docker with MySQL (Recommended for Production)

### 1. Start MySQL with Docker Compose
```bash
docker-compose up -d
```

This will start a MySQL container with:
- Port: 3306
- Database: demo_db
- Root password: password

### 2. Run the Application
```bash
./mvnw spring-boot:run
```

### 3. Test the API
```bash
# Check health
curl http://localhost:8080/actuator/health

# Get all products (sample data is auto-loaded)
curl http://localhost:8080/api/v1/products

# Create a new product
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Product",
    "description": "Test Description",
    "price": 99.99,
    "quantity": 10,
    "category": "Test"
  }'
```

## Option 2: Using Local MySQL

### 1. Install MySQL
- Download and install MySQL from https://dev.mysql.com/downloads/mysql/
- Start MySQL service

### 2. Configure Database
Update `src/main/resources/application.yaml` with your MySQL credentials:
```yaml
spring:
  datasource:
    username: your_username
    password: your_password
```

### 3. Run the Application
```bash
./mvnw spring-boot:run
```

## Testing with Postman

1. Import the Postman collection: `Product_API.postman_collection.json`
2. The collection includes all API endpoints
3. Start testing!

## Stopping the Application

### Stop Spring Boot
Press `Ctrl+C` in the terminal

### Stop Docker MySQL
```bash
docker-compose down
```

### Stop Docker MySQL and Remove Data
```bash
docker-compose down -v
```

## Viewing Logs

Logs are written to:
- Console output (real-time)
- File: `logs/application.log`

## Production Deployment

### 1. Build the JAR
```bash
./mvnw clean package -DskipTests
```

### 2. Run with Production Profile
```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

### 3. Set Environment Variables
```bash
export DATABASE_URL=jdbc:mysql://your-prod-db:3306/demo_db
export DATABASE_USERNAME=your_username
export DATABASE_PASSWORD=your_password
export SERVER_PORT=8080
```

## Troubleshooting

### MySQL Connection Issues
- Verify MySQL is running: `docker ps` or check MySQL service
- Check credentials in application.yaml
- Ensure port 3306 is not in use

### Application Won't Start
- Check Java version: `java -version` (requires Java 17+)
- Check Maven: `./mvnw -version`
- Review logs in console or `logs/application.log`

### Port Already in Use
Change the port in `application.yaml`:
```yaml
server:
  port: 8081
```

## Next Steps

1. Review the API documentation in README.md
2. Add authentication/authorization
3. Implement additional features
4. Set up CI/CD pipeline
