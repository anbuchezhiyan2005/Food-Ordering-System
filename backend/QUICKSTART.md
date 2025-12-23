# 🚀 Quick Start Guide - Food Ordering System

## Overview
This is a complete microservices-based Food Ordering System with 5 independent Spring Boot services.

**Services Running On:**
- API Gateway: `http://localhost:8080`
- Restaurant Service: `http://localhost:8081`
- Order Service: `http://localhost:8082`
- Delivery Service: `http://localhost:8083`
- Notification Service: `http://localhost:8084`

---

## Prerequisites

1. **Java 17+**
   ```bash
   java -version
   ```

2. **Maven 3.6+**
   ```bash
   mvn -version
   ```

3. **Docker & Docker Compose** (Optional, for containerization)
   ```bash
   docker --version
   docker-compose --version
   ```

---

## Quick Start (Local Development)

### Option 1: Run All Services at Once (Windows)

```bash
cd backend
startup.bat
```

### Option 2: Run All Services at Once (Linux/macOS)

```bash
cd backend
chmod +x startup.sh
./startup.sh
```

### Option 3: Run Services Individually

**Terminal 1 - Build all modules:**
```bash
cd backend
mvn clean install -DskipTests
```

**Terminal 2 - Start Restaurant Service:**
```bash
cd backend/restaurant-service
mvn spring-boot:run
```

**Terminal 3 - Start Order Service:**
```bash
cd backend/order-service
mvn spring-boot:run
```

**Terminal 4 - Start Delivery Service:**
```bash
cd backend/delivery-service
mvn spring-boot:run
```

**Terminal 5 - Start Notification Service:**
```bash
cd backend/notification-service
mvn spring-boot:run
```

**Terminal 6 - Start API Gateway:**
```bash
cd backend/api-gateway
mvn spring-boot:run
```

---

## Docker Deployment

### Build and Run with Docker Compose

```bash
cd backend

# Build and start all services
docker-compose up --build

# Run in background
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Clean up (remove containers and volumes)
docker-compose down -v
```

---

## Testing the APIs

### Using cURL

**1. Register a Restaurant (with Menu Items)**
```powershell
curl.exe -X POST http://localhost:8080/api/v1/restaurants `
  -H "Content-Type: application/json" `
  -d '{
  "name":"Pizza Palace",
  "address":"123 Main Street",
  "phone":"9876543210",
  "email":"info@pizzapalace.com",
  "description":"Best pizza in town",
  "menuItems":[
    {
      "name":"Margherita Pizza",
      "description":"Classic cheese pizza with fresh basil",
      "price":250.0,
      "isAvailable":true
    },
    {
      "name":"Pepperoni Pizza",
      "description":"Delicious pizza with pepperoni toppings",
      "price":300.0,
      "isAvailable":true
    },
    {
      "name":"Garlic Bread",
      "description":"Crispy bread with garlic butter",
      "price":100.0,
      "isAvailable":true
    }
  ]
}'
```

**2. Get All Restaurants**
```powershell
curl.exe http://localhost:8080/api/v1/restaurants
```

**3. Create an Order**
```powershell
curl.exe -X POST http://localhost:8080/api/v1/orders `
  -H "Content-Type: application/json" `
  -d '{"userId":"USER_001","restaurantId":"REST_xxxxx","totalAmount":500.0,"deliveryAddress":"456 Oak Avenue","items":[{"itemId":"ITEM_001","itemName":"Margherita Pizza","quantity":2,"price":250.0}]}'
```

**4. Get Order Status**
```powershell
curl.exe http://localhost:8080/api/v1/orders/ORD_xxxxx
```

**5. Update Order Status**
```powershell
curl.exe -X PATCH "http://localhost:8080/api/v1/orders/ORD_xxxxx/status?status=CONFIRMED"
```

**6. Create Delivery**
```powershell
curl.exe -X POST http://localhost:8080/api/v1/deliveries `
  -H "Content-Type: application/json" `
  -d '{"orderId":"ORD_xxxxx","pickupAddress":"123 Main Street","deliveryAddress":"456 Oak Avenue"}'
```

**7. Send Notification**
```powershell
curl.exe -X POST http://localhost:8080/api/v1/notifications `
  -H "Content-Type: application/json" `
  -d '{"userId":"USER_001","type":"ORDER_CREATED","subject":"Order Confirmation","message":"Your order has been created","channel":"EMAIL","recipient":"user@example.com"}'
```

**8. Create a User**
```powershell
curl.exe -X POST http://localhost:8080/api/v1/users `
  -H "Content-Type: application/json" `
  -d '{"name":"John Doe","email":"john.doe@example.com","password":"password123","phoneNumber":"1234567890"}'
```

**9. Create a Menu Item**
```powershell
curl.exe -X POST http://localhost:8080/api/v1/menu-items `
  -H "Content-Type: application/json" `
  -d '{"itemId":"ITEM_001","name":"Margherita Pizza","description":"Classic cheese pizza","price":250.0,"isAvailable":true}'
```

### Using Postman

1. Import the collection (create a new request for each endpoint above)
2. Set base URL to `http://localhost:8080`
3. Test each service endpoint

---

## Project Structure

```
backend/
├── common/                    # Shared models & utilities
├── restaurant-service/        # Restaurant & Menu management
├── order-service/            # Order lifecycle management
├── delivery-service/         # Delivery tracking
├── notification-service/     # Async notifications
├── api-gateway/             # Request routing
├── pom.xml                  # Parent Maven configuration
├── docker-compose.yml       # Docker orchestration
├── README.md                # Full documentation
├── HLD.md                   # High-Level Design
├── LLD.md                   # Low-Level Design
├── startup.bat              # Windows startup script
└── startup.sh               # Linux/macOS startup script
```

---

## Key Features

### ✅ Restaurant Service
- Register restaurants
- Manage menus and menu items
- List restaurants with search
- Track availability

### ✅ Order Service
- Create orders with items
- Order status management
- State machine transitions
- Order history

### ✅ Delivery Service
- Register delivery partners
- Assign partners to orders
- Mock live tracking
- OTP generation

### ✅ Notification Service
- Multi-channel support (Email, SMS, Push, In-App)
- Asynchronous processing
- Automatic retry mechanism
- Notification history

### ✅ API Gateway
- Single entry point
- Request routing
- Centralized configuration

---

## Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| Port already in use | Change `server.port` in `application.properties` |
| Maven build fails | Run `mvn clean install` |
| H2 database error | Ensure H2 driver is in classpath |
| Services can't connect | Verify all services are running |
| Docker fails | Run `mvn clean package` locally first |

---

## Monitoring & Health Checks

**Check service health:**
```powershell
# Restaurant Service
curl.exe http://localhost:8081/actuator/health

# Order Service
curl.exe http://localhost:8082/actuator/health

# Delivery Service
curl.exe http://localhost:8083/actuator/health

# Notification Service
curl.exe http://localhost:8084/actuator/health

# API Gateway
curl.exe http://localhost:8080/actuator/health
```

---

## Development Tips

1. **Rebuild a specific service:**
   ```bash
   cd backend/order-service
   mvn clean package -DskipTests
   ```

2. **View Maven dependency tree:**
   ```bash
   mvn dependency:tree
   ```

3. **Enable debug logging:**
   Update `application.properties`:
   ```properties
   logging.level.com.foodordering=DEBUG
   logging.level.org.springframework.web=DEBUG
   ```

4. **Access H2 Console** (if enabled):
   - Restaurant: `http://localhost:8081/h2-console`
   - Order: `http://localhost:8082/h2-console`
   - Delivery: `http://localhost:8083/h2-console`
   - Notification: `http://localhost:8084/h2-console`

---

## Next Steps

1. **Implement Business Logic** - Add service implementations as needed
2. **Add Unit Tests** - Create JUnit tests for all services
3. **Integrate Message Queue** - Add Kafka/RabbitMQ for events
4. **Add Caching** - Integrate Redis for performance
5. **Implement Security** - Add JWT authentication
6. **Setup CI/CD** - Create Jenkins/GitHub Actions pipelines
7. **Monitoring** - Setup ELK Stack and Prometheus

---

## Documentation

- **Full README**: See [README.md](README.md)
- **High-Level Design**: See [HLD.md](HLD.md)
- **Low-Level Design**: See [LLD.md](LLD.md)

---

## Support

For issues or questions:
1. Check the logs: `docker-compose logs -f <service-name>`
2. Review the documentation
3. Check the test files for examples
4. Contact: support@foodordering.com

---

## License

MIT License - Food Ordering System

---

**Last Updated:** December 22, 2025
