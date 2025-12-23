# Food Ordering System - Microservices Architecture

A complete multi-service food ordering platform built with Java Spring Boot following microservices architecture principles.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway (Port 8080)                   │
│              Routes all requests to services                 │
└──────┬──────────────┬──────────────┬──────────────┬──────────┘
       │              │              │              │
       ▼              ▼              ▼              ▼
  ┌────────────┐  ┌────────────┐  ┌──────────┐  ┌──────────────┐
  │Restaurant  │  │   Order    │  │Delivery  │  │Notification │
  │  Service   │  │  Service   │  │ Service  │  │   Service    │
  │ (8081)     │  │  (8082)    │  │ (8083)   │  │   (8084)     │
  └────────────┘  └────────────┘  └──────────┘  └──────────────┘
       │              │              │              │
       ▼              ▼              ▼              ▼
  H2 Database   H2 Database    H2 Database    H2 Database
```

## Microservices

### 1. **Restaurant Service** (Port 8081)
**Responsibilities:**
- Restaurant registration and management
- Menu management (create, read, update, delete)
- Menu items management
- Restaurant listing and search (read-heavy)

**Entities:**
- `Restaurant` - Restaurant details with availability status
- `Menu` - Menu belongs to a restaurant
- `MenuItem` - Individual items in a menu

**Key APIs:**
- `POST /restaurants` - Register a restaurant
- `GET /restaurants` - List all active restaurants
- `GET /restaurants/{id}` - Get restaurant details
- `PUT /restaurants/{id}` - Update restaurant
- `DELETE /restaurants/{id}` - Soft delete restaurant

---

### 2. **Order Service** (Port 8082)
**Responsibilities:**
- Create orders
- Manage order lifecycle
- Persist order state and history
- Handle order cancellations

**Order States:**
- `CREATED` - Order is created but not yet confirmed
- `CONFIRMED` - Order confirmed by restaurant
- `PREPARING` - Restaurant is preparing the order
- `OUT_FOR_DELIVERY` - Order is with delivery partner
- `DELIVERED` - Order delivered successfully
- `CANCELLED` - Order cancelled

**Entities:**
- `Order` - Main order entity
- `OrderItem` - Individual items in an order

**Key APIs:**
- `POST /orders` - Create a new order
- `GET /orders/{id}` - Get order details
- `GET /orders/user/{userId}` - Get user's orders
- `PATCH /orders/{id}/status` - Update order status
- `DELETE /orders/{id}` - Cancel order

---

### 3. **Delivery Service** (Port 8083)
**Responsibilities:**
- Assign delivery partners to orders
- Track delivery status (mock implementation)
- Simulate live delivery updates
- Generate OTP for delivery confirmation

**Entities:**
- `DeliveryPartner` - Delivery partner details and availability
- `Delivery` - Delivery tracking information

**Delivery States:**
- `PENDING` - Waiting for delivery partner assignment
- `PICKED_UP` - Order picked up from restaurant
- `IN_TRANSIT` - Order is on the way
- `DELIVERED` - Order delivered
- `FAILED` - Delivery failed

**Key APIs:**
- `POST /deliveries` - Create delivery record
- `GET /deliveries/{id}` - Get delivery status
- `PATCH /deliveries/{id}/assign-partner` - Assign delivery partner
- `POST /deliveries/{id}/simulate-update` - Simulate live tracking (MOCK)

---

### 4. **Notification Service** (Port 8084)
**Responsibilities:**
- Send notifications asynchronously
- Support multiple channels (Email, SMS, Push, In-App)
- Handle notification retries
- Track notification status

**Notification Channels (Mock):**
- **EMAIL** - Via SendGrid/AWS SES (mocked with logs)
- **SMS** - Via Twilio/AWS SNS (mocked with logs)
- **PUSH** - Via Firebase/AWS SNS (mocked with logs)
- **IN_APP** - WebSocket/SSE (mocked with logs)

**Notification Types:**
- `ORDER_CREATED` - Order creation confirmation
- `ORDER_CONFIRMED` - Restaurant confirmed the order
- `DELIVERY_ASSIGNED` - Delivery partner assigned
- `DELIVERED` - Order delivered
- `CANCELLED` - Order cancelled

**Key APIs:**
- `POST /notifications` - Send notification (async)
- `GET /notifications/{id}` - Get notification status
- `GET /notifications/user/{userId}` - Get user notifications
- `GET /notifications/pending` - Get pending notifications

---

### 5. **API Gateway** (Port 8080)
**Responsibilities:**
- Route all requests to appropriate services
- Single entry point for the system
- Load balancing (can be extended)
- Centralized logging and authentication (can be added)

**Routes:**
- `/api/v1/restaurants/**` → Restaurant Service (8081)
- `/api/v1/orders/**` → Order Service (8082)
- `/api/v1/deliveries/**` → Delivery Service (8083)
- `/api/v1/notifications/**` → Notification Service (8084)

---

### 6. **Common Module**
**Shared Components:**
- `BaseEntity` - Base class for all entities
- `ApiResponse<T>` - Standardized API response wrapper
- `IdGenerator` - Unique ID generation utility

---

## Technology Stack

| Component | Technology |
|-----------|------------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.1 |
| **Cloud** | Spring Cloud 2023.0.0 |
| **API Gateway** | Spring Cloud Gateway |
| **Database** | H2 (In-Memory, can be replaced with PostgreSQL/MongoDB) |
| **Build Tool** | Maven 3.9.4 |
| **Container** | Docker & Docker Compose |
| **ORM** | Spring Data JPA/Hibernate |

---

## Project Structure

```
backend/
├── pom.xml                              # Parent POM
├── common/                              # Common module
│   ├── pom.xml
│   └── src/main/java/com/foodordering/common/
│       ├── models/                      # BaseEntity
│       ├── dto/                         # ApiResponse
│       └── utils/                       # IdGenerator
│
├── restaurant-service/                  # Restaurant Service
│   ├── pom.xml
│   ├── src/main/java/com/foodordering/restaurant/
│   │   ├── model/                       # Restaurant, Menu, MenuItem
│   │   ├── repository/                  # JPA Repositories
│   │   ├── service/                     # Business Logic
│   │   └── controller/                  # REST Endpoints
│   └── src/main/resources/
│       └── application.properties       # Configuration
│
├── order-service/                       # Order Service
│   ├── pom.xml
│   ├── src/main/java/com/foodordering/order/
│   │   ├── model/                       # Order, OrderItem
│   │   ├── enums/                       # OrderStatus
│   │   ├── repository/                  # JPA Repositories
│   │   ├── service/                     # Business Logic
│   │   └── controller/                  # REST Endpoints
│   └── src/main/resources/
│       └── application.properties
│
├── delivery-service/                    # Delivery Service
│   ├── pom.xml
│   ├── src/main/java/com/foodordering/delivery/
│   │   ├── model/                       # Delivery, DeliveryPartner
│   │   ├── repository/                  # JPA Repositories
│   │   ├── service/                     # Business Logic
│   │   └── controller/                  # REST Endpoints
│   └── src/main/resources/
│       └── application.properties
│
├── notification-service/                # Notification Service
│   ├── pom.xml
│   ├── src/main/java/com/foodordering/notification/
│   │   ├── model/                       # Notification
│   │   ├── repository/                  # JPA Repository
│   │   ├── service/                     # Business Logic & Channels
│   │   └── controller/                  # REST Endpoints
│   └── src/main/resources/
│       └── application.properties
│
├── api-gateway/                         # API Gateway
│   ├── pom.xml
│   ├── src/main/java/com/foodordering/gateway/
│   │   └── ApiGatewayApplication.java
│   └── src/main/resources/
│       └── application.properties
│
├── Dockerfile.restaurant                # Docker build files
├── Dockerfile.order
├── Dockerfile.delivery
├── Dockerfile.notification
├── Dockerfile.gateway
└── docker-compose.yml                   # Docker Compose orchestration
```

---

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Docker & Docker Compose (for containerization)

### Building Locally

1. **Clone/Navigate to the backend directory:**
   ```bash
   cd backend
   ```

2. **Build all modules:**
   ```bash
   mvn clean install
   ```

3. **Run individual services:**

   **Restaurant Service:**
   ```bash
   cd restaurant-service
   mvn spring-boot:run
   # Runs on http://localhost:8081
   ```

   **Order Service:**
   ```bash
   cd order-service
   mvn spring-boot:run
   # Runs on http://localhost:8082
   ```

   **Delivery Service:**
   ```bash
   cd delivery-service
   mvn spring-boot:run
   # Runs on http://localhost:8083
   ```

   **Notification Service:**
   ```bash
   cd notification-service
   mvn spring-boot:run
   # Runs on http://localhost:8084
   ```

   **API Gateway:**
   ```bash
   cd api-gateway
   mvn spring-boot:run
   # Runs on http://localhost:8080
   ```

### Running with Docker Compose

```bash
# Build and start all services
docker-compose up --build

# Run in detached mode
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down
```

---

## API Endpoints

### Via API Gateway (Recommended)
All endpoints are accessible through the API Gateway at `http://localhost:8080`

### Example Usage

**Create Restaurant:**
```bash
curl -X POST http://localhost:8080/api/v1/restaurants \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Pizza Palace",
    "address": "123 Main St",
    "phone": "9876543210",
    "email": "info@pizzapalace.com"
  }'
```

**Create Order:**
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER_001",
    "restaurantId": "REST_xxxxx",
    "totalAmount": 500.0,
    "deliveryAddress": "456 Oak Ave",
    "items": [
      {
        "itemId": "ITEM_001",
        "itemName": "Margherita Pizza",
        "quantity": 2,
        "price": 250.0
      }
    ]
  }'
```

---

## Features

### Restaurant Service
- ✅ Register restaurants
- ✅ Manage menus and menu items
- ✅ Track restaurant availability
- ✅ List restaurants with filtering

### Order Service
- ✅ Create orders with items
- ✅ Track order status through lifecycle
- ✅ Assign orders to restaurants
- ✅ Cancel orders

### Delivery Service
- ✅ Register delivery partners
- ✅ Assign delivery partners to orders
- ✅ Mock live tracking simulation
- ✅ Generate OTP for delivery confirmation

### Notification Service
- ✅ Send notifications asynchronously
- ✅ Support multiple channels (mock)
- ✅ Automatic retry on failure
- ✅ Track notification status

---

## Future Enhancements

1. **Event-Driven Architecture**
   - Integrate Kafka/RabbitMQ for inter-service communication
   - Publish order events for async processing

2. **Database**
   - Replace H2 with PostgreSQL (transactional) and MongoDB (menus)
   - Implement database migrations with Liquibase/Flyway

3. **Caching**
   - Add Redis for caching restaurant data
   - Cache menu items for read-heavy operations

4. **Real Notifications**
   - Integrate SendGrid for emails
   - Integrate Twilio for SMS
   - Integrate Firebase for push notifications

5. **Service Discovery & Load Balancing**
   - Add Eureka for service registration
   - Implement Ribbon/Zuul for dynamic routing

6. **Security**
   - JWT-based authentication
   - OAuth2.0 integration
   - API rate limiting

7. **Monitoring & Logging**
   - ELK Stack (Elasticsearch, Logstash, Kibana)
   - Prometheus & Grafana for metrics
   - Distributed tracing with Zipkin

8. **Testing**
   - Unit tests for all services
   - Integration tests
   - Contract testing for service boundaries

---

## Development Guidelines

### Adding a New Endpoint

1. Create a method in the Service layer
2. Add the corresponding Repository method
3. Create the REST endpoint in the Controller
4. Test via API Gateway

### Adding a New Entity

1. Create the entity class in `model/` package
2. Create corresponding Repository interface
3. Add Service methods for CRUD operations
4. Expose via REST controller

---

## Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| Port already in use | Change `server.port` in `application.properties` |
| Database connection error | Ensure H2 is properly configured |
| Services can't communicate | Check if all services are running and ports are correct |
| Docker build fails | Run `mvn clean package` locally first |

---

## Contributing

1. Create a new branch for features
2. Follow existing code structure
3. Add appropriate logging
4. Test locally before pushing

---

## License

MIT License - Food Ordering System

---

## Contact

For questions or support, contact: support@foodordering.com
