#!/bin/bash

echo "🚀 Starting Spring Boot Application..."
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check Java version
echo "📋 Checking Java version..."
java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$java_version" -ge 17 ]; then
    echo -e "${GREEN}✅ Java version OK: $(java -version 2>&1 | head -n 1)${NC}"
else
    echo -e "${RED}❌ Java 17+ required. Current version: $(java -version 2>&1 | head -n 1)${NC}"
    exit 1
fi
echo ""

# Check if port 8080 is available
echo "🔍 Checking if port 8080 is available..."
if lsof -Pi :8080 -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${YELLOW}⚠️  Port 8080 is already in use${NC}"
    echo "Do you want to kill the process? (y/n)"
    read -r response
    if [[ "$response" =~ ^([yY][eE][sS]|[yY])$ ]]; then
        lsof -ti:8080 | xargs kill -9
        echo -e "${GREEN}✅ Port 8080 freed${NC}"
    else
        echo -e "${RED}❌ Cannot start application on port 8080${NC}"
        exit 1
    fi
else
    echo -e "${GREEN}✅ Port 8080 is available${NC}"
fi
echo ""

# Ask which profile to use
echo "📊 Which database do you want to use?"
echo "1) H2 In-Memory (no installation required)"
echo "2) MySQL (requires Docker or local MySQL)"
read -p "Enter choice (1 or 2): " db_choice

if [ "$db_choice" = "1" ]; then
    PROFILE="h2"
    echo -e "${GREEN}✅ Using H2 in-memory database${NC}"
    echo "💡 H2 Console will be available at: http://localhost:8080/h2-console"
    echo "   JDBC URL: jdbc:h2:mem:demo_db"
    echo "   Username: sa"
    echo "   Password: (leave empty)"
elif [ "$db_choice" = "2" ]; then
    PROFILE="default"
    echo -e "${GREEN}✅ Using MySQL database${NC}"
    
    # Check if MySQL is running
    if docker ps | grep -q demo_mysql; then
        echo -e "${GREEN}✅ MySQL container is running${NC}"
    else
        echo -e "${YELLOW}⚠️  MySQL container not running${NC}"
        echo "Do you want to start MySQL with Docker? (y/n)"
        read -r response
        if [[ "$response" =~ ^([yY][eE][sS]|[yY])$ ]]; then
            echo "Starting MySQL..."
            docker-compose up -d
            echo "Waiting for MySQL to be ready..."
            sleep 5
            echo -e "${GREEN}✅ MySQL started${NC}"
        else
            echo -e "${YELLOW}⚠️  Make sure MySQL is running before starting the app${NC}"
        fi
    fi
else
    echo -e "${RED}❌ Invalid choice${NC}"
    exit 1
fi
echo ""

# Build the application
echo "🔨 Building application..."
./mvnw clean package -DskipTests -q
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Build successful${NC}"
else
    echo -e "${RED}❌ Build failed${NC}"
    exit 1
fi
echo ""

# Start the application
echo "🚀 Starting application with profile: $PROFILE"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

./mvnw spring-boot:run -Dspring-boot.run.profiles=$PROFILE
