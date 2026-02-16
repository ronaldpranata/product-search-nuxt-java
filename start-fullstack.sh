#!/bin/bash

# Full Stack Startup Script
# Starts both backend and Nuxt 4 frontend

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${BLUE}🚀 Full Stack Startup - Backend + Nuxt 4 Frontend${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Check if we're in the right directory
if [ ! -f "pom.xml" ]; then
    echo -e "${RED}❌ Error: pom.xml not found. Please run from project root.${NC}"
    exit 1
fi

# Check Node.js
echo "📋 Checking Node.js..."
if command -v node &> /dev/null; then
    node_version=$(node -v)
    echo -e "${GREEN}✅ Node.js installed: $node_version${NC}"
else
    echo -e "${YELLOW}⚠️  Node.js not found. Installing frontend dependencies will fail.${NC}"
    echo "   Install from: https://nodejs.org/"
fi
echo ""

# Check if frontend dependencies are installed
if [ ! -d "frontend-nuxt/node_modules" ]; then
    echo "📦 Installing frontend dependencies..."
    cd frontend-nuxt
    npm install
    cd ..
    echo -e "${GREEN}✅ Frontend dependencies installed${NC}"
    echo ""
fi

# Start backend
echo "🔧 Starting Backend API..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Start backend in background
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2 > logs/backend.log 2>&1 &
BACKEND_PID=$!

echo -e "${BLUE}Backend starting... (PID: $BACKEND_PID)${NC}"
echo "Waiting for backend to be ready..."

# Wait for backend to start
for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✅ Backend is ready!${NC}"
        echo ""
        break
    fi
    echo -n "."
    sleep 1
done

# Check if backend started successfully
if ! curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo -e "${RED}❌ Backend failed to start. Check logs/backend.log${NC}"
    kill $BACKEND_PID 2>/dev/null
    exit 1
fi

# Show backend info
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${GREEN}Backend API:${NC}"
echo "  URL: http://localhost:8080"
echo "  Health: http://localhost:8080/actuator/health"
echo "  API: http://localhost:8080/api/v1/products"
echo "  H2 Console: http://localhost:8080/h2-console"
echo "  Logs: logs/backend.log"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Start frontend
echo "🎨 Starting Nuxt 4 Frontend..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

cd frontend-nuxt
npm run dev &
FRONTEND_PID=$!

echo -e "${BLUE}Frontend starting... (PID: $FRONTEND_PID)${NC}"
echo "Waiting for frontend to be ready..."

# Wait for frontend to start
for i in {1..30}; do
    if curl -s http://localhost:3000 > /dev/null 2>&1; then
        echo -e "${GREEN}✅ Frontend is ready!${NC}"
        echo ""
        break
    fi
    echo -n "."
    sleep 1
done

# Show frontend info
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${GREEN}Nuxt 4 Frontend:${NC}"
echo "  URL: http://localhost:3000"
echo "  DevTools: Shift + Alt + D"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Summary
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${GREEN}🎉 Full Stack is Running!${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "📱 Frontend: http://localhost:3000"
echo "🔧 Backend:  http://localhost:8080"
echo "🗄️  H2 Console: http://localhost:8080/h2-console"
echo ""
echo "Press Ctrl+C to stop both servers"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Open browser
sleep 2
if command -v open &> /dev/null; then
    open http://localhost:3000
elif command -v xdg-open &> /dev/null; then
    xdg-open http://localhost:3000
fi

# Wait for Ctrl+C
trap "echo ''; echo 'Stopping servers...'; kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; exit" INT
wait
