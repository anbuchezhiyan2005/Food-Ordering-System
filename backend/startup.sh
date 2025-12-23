#!/bin/bash

# Food Ordering System - Startup Script for Linux/macOS

echo ""
echo "========================================"
echo "Food Ordering System - Startup Script"
echo "========================================"
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven first"
    exit 1
fi

# Build all modules
echo "Building all modules..."
mvn clean install -DskipTests
if [ $? -ne 0 ]; then
    echo "ERROR: Build failed"
    exit 1
fi

echo ""
echo "Build successful!"
echo ""
echo "Starting services..."
echo ""

# Start services in background
cd restaurant-service && mvn spring-boot:run &
RESTAURANT_PID=$!
sleep 3

cd ../order-service && mvn spring-boot:run &
ORDER_PID=$!
sleep 3

cd ../delivery-service && mvn spring-boot:run &
DELIVERY_PID=$!
sleep 3

cd ../notification-service && mvn spring-boot:run &
NOTIFICATION_PID=$!
sleep 3

cd ../api-gateway && mvn spring-boot:run &
GATEWAY_PID=$!

echo ""
echo "All services are starting..."
echo ""
echo "API Gateway: http://localhost:8080"
echo "Restaurant Service: http://localhost:8081"
echo "Order Service: http://localhost:8082"
echo "Delivery Service: http://localhost:8083"
echo "Notification Service: http://localhost:8084"
echo ""
echo "PIDs: Gateway=$GATEWAY_PID, Restaurant=$RESTAURANT_PID, Order=$ORDER_PID, Delivery=$DELIVERY_PID, Notification=$NOTIFICATION_PID"
echo ""

# Wait for all processes
wait
