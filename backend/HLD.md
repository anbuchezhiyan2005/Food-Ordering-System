# High-Level Design (HLD) - Food Ordering System

## Document Overview
This document describes the overall architecture and design of the Food Ordering System using a microservices approach.

---

## 1. System Architecture

### 1.1 Architecture Pattern: Microservices

The Food Ordering System follows a **microservices architecture** where independent services handle specific business domains:

```
┌─────────────────────────────────────────────────────────────┐
│                      CLIENT/FRONTEND                         │
│              (Web/Mobile Application)                        │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           │ HTTP/REST
                           ▼
        ┌──────────────────────────────────────┐
        │      API GATEWAY (Port 8080)          │
        │  • Request Routing                    │
        │  • Load Balancing                     │
        │  • Rate Limiting                      │
        │  • Authentication (Future)            │
        └────┬──────────────┬──────────────┬───┘
             │              │              │
    ┌────────▼────────┐ ┌───▼──────────┐ ┌▼──────────────┐
    │  Service 1      │ │  Service 2   │ │  Service 3   │
    │  (Restaurant)   │ │  (Order)     │ │  (Delivery)  │
    └────────┬────────┘ └───┬──────────┘ └▼──────────────┘
             │              │              │
    ┌────────▼────────┐ ┌───▼──────────┐ ┌▼──────────────┐
    │  Database 1     │ │  Database 2  │ │  Database 3  │
    │  (Restaurant)   │ │  (Order)     │ │  (Delivery)  │
    └─────────────────┘ └──────────────┘ └──────────────┘
             
    ┌─────────────────────────────────────────┐
    │  SERVICE 4: Notification (Async)        │
    │  • Event-driven Processing              │
    │  • Multi-channel Support                │
    └─────────────────────────────────────────┘
```

### 1.2 Key Principles

| Principle | Implementation |
|-----------|-----------------|
| **Loose Coupling** | Services communicate via REST APIs |
| **High Cohesion** | Each service handles one business domain |
| **Independent Deployment** | Services can be deployed independently |
| **Data Isolation** | Each service has its own database |
| **Scalability** | Services can be scaled independently |

---

## 2. Service Breakdown

### 2.1 Restaurant Service
**Port:** 8081
**Purpose:** Manage restaurant information and menus

**Key Responsibilities:**
- Restaurant Registration & Management
- Menu Creation & Updates
- Menu Item Management
- Availability Status Tracking

**Database Schema:**
```
RESTAURANTS
├── id (PK)
├── restaurant_id (UK)
├── name
├── address
├── phone
├── email
├── is_active
├── description
├── rating
├── created_at
└── updated_at

MENUS
├── id (PK)
├── menu_id (UK)
├── restaurant_id (FK)
├── name
├── description
├── is_active
├── created_at
└── updated_at

MENU_ITEMS
├── id (PK)
├── item_id (UK)
├── menu_id (FK)
├── name
├── description
├── price
├── image
├── is_available
├── preparation_time
├── created_at
└── updated_at
```

---

### 2.2 Order Service
**Port:** 8082
**Purpose:** Handle order lifecycle management

**Key Responsibilities:**
- Order Creation
- Order Status Management (State Machine)
- Order Item Tracking
- Order History

**Order State Machine:**
```
CREATED → CONFIRMED → PREPARING → OUT_FOR_DELIVERY → DELIVERED
                                      ↓
                                  CANCELLED (from any state)
```

**Database Schema:**
```
ORDERS
├── id (PK)
├── order_id (UK)
├── user_id
├── restaurant_id
├── status (ENUM)
├── total_amount
├── delivery_address
├── delivery_partner
├── estimated_delivery_time
├── actual_delivery_time
├── notes
├── created_at
└── updated_at

ORDER_ITEMS
├── id (PK)
├── order_id (FK)
├── item_id
├── item_name
├── quantity
├── price
├── special_instructions
├── created_at
└── updated_at
```

---

### 2.3 Delivery Service
**Port:** 8083
**Purpose:** Manage delivery operations (mock allowed)

**Key Responsibilities:**
- Delivery Partner Management
- Order Assignment to Delivery Partners
- Live Tracking Simulation
- OTP Generation for Delivery Confirmation
- Delivery Status Updates

**Database Schema:**
```
DELIVERY_PARTNERS
├── id (PK)
├── partner_id (UK)
├── name
├── phone (UK)
├── email
├── vehicle_type
├── vehicle_number
├── is_active
├── is_available
├── current_location
├── rating
├── created_at
└── updated_at

DELIVERIES
├── id (PK)
├── delivery_id (UK)
├── order_id
├── delivery_partner_id (FK)
├── pickup_address
├── delivery_address
├── status
├── pickup_time
├── estimated_delivery_time
├── actual_delivery_time
├── distance
├── estimated_duration
├── current_location
├── otp
├── created_at
└── updated_at
```

---

### 2.4 Notification Service
**Port:** 8084
**Purpose:** Send notifications asynchronously

**Key Responsibilities:**
- Multi-channel Notification (Email, SMS, Push, In-App)
- Asynchronous Processing
- Retry Mechanism
- Notification Status Tracking

**Notification Flow:**
```
Order Event → Notification Service → Queue
                                      ↓
                          Channel Selection
                          ↙    ↓    ↘     ↓
                      EMAIL  SMS  PUSH  IN-APP
                          ↓    ↓    ↓     ↓
                    (Send via Mock/Provider)
                          ↓    ↓    ↓     ↓
                    Update Status (SENT/FAILED)
                          ↓
                      Retry on Failure (Max 3)
```

**Database Schema:**
```
NOTIFICATIONS
├── id (PK)
├── notification_id (UK)
├── user_id
├── type
├── subject
├── message
├── channel
├── status
├── recipient
├── retry_count
├── failure_reason
├── related_order_id
├── created_at
└── updated_at
```

---

### 2.5 API Gateway
**Port:** 8080
**Purpose:** Single entry point for all client requests

**Key Responsibilities:**
- Request Routing
- Request/Response Transformation
- Load Balancing
- Centralized Logging & Monitoring (Future)
- Rate Limiting (Future)

**Route Configuration:**
```
/api/v1/restaurants/** → Restaurant Service (8081)
/api/v1/orders/**      → Order Service (8082)
/api/v1/deliveries/**  → Delivery Service (8083)
/api/v1/notifications/** → Notification Service (8084)
```

---

## 3. Data Flow Diagrams

### 3.1 Order Creation Flow

```
Client
  ↓ (POST /api/v1/orders)
API Gateway
  ↓
Order Service
  ├→ Create Order (CREATED)
  ├→ Validate Restaurant
  └→ Return Order Response
  ↓
Notification Service (Async)
  ├→ Send "ORDER_CREATED" notification
  └→ Update Status to SENT/FAILED
```

### 3.2 Order to Delivery Flow

```
Order Service
  ├→ Update Status: CONFIRMED
  ├→ Assign Restaurant
  └→ Trigger Event
  ↓
Notification Service (Async)
  ├→ Send "ORDER_CONFIRMED" to User
  └→ Send "NEW_ORDER" to Restaurant
  ↓
Delivery Service (When Ready)
  ├→ Create Delivery Record
  ├→ Find Available Partner
  └→ Assign Partner
  ↓
Notification Service
  ├→ Send "DELIVERY_ASSIGNED" to User
  └→ Send "DELIVERY_READY" to Partner
  ↓
Track Delivery Status
  ├→ PICKED_UP
  ├→ IN_TRANSIT
  └→ DELIVERED
```

---

## 4. Communication Patterns

### 4.1 Synchronous Communication
- **Client ↔ API Gateway**: REST APIs over HTTP
- **API Gateway ↔ Services**: REST APIs over HTTP
- **Service ↔ Service**: REST APIs (if needed)

### 4.2 Asynchronous Communication (Future Enhancement)
- Message Queue: Kafka/RabbitMQ
- Event Publishing: OrderCreated, OrderDelivered, etc.
- Service Subscriptions: Notification Service subscribes to order events

---

## 5. Cross-Cutting Concerns

### 5.1 Logging & Monitoring
- **Framework**: Spring Logging (SLF4J)
- **Future**: ELK Stack, Prometheus, Grafana
- **Log Levels**: INFO, DEBUG, ERROR

### 5.2 Error Handling
- Global Exception Handler in each service
- Standardized Error Response Format
- HTTP Status Codes Compliance

### 5.3 API Response Format
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { /* Entity data */ },
  "timestamp": "2025-12-22T10:30:00"
}
```

### 5.4 API Error Response Format
```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": "2025-12-22T10:30:00"
}
```

---

## 6. Deployment Architecture

### 6.1 Local Development
- Maven build
- Individual service startup
- In-memory H2 database

### 6.2 Docker Deployment
- Docker containers for each service
- Docker Compose for orchestration
- Network: `food-ordering-network`
- Health checks for each service

### 6.3 Future: Kubernetes Deployment
- Service mesh: Istio
- Ingress controller
- Persistent volumes for databases
- Auto-scaling policies

---

## 7. Database Strategy

### 7.1 Current Approach
- **In-Memory H2 Database** for development/testing
- Separate database instance per service
- JPA/Hibernate ORM

### 7.2 Future Approach
- **PostgreSQL** for transactional data (Restaurant, Order, Delivery)
- **MongoDB** for semi-structured data (Menus, Menu Items)
- **Redis** for caching (frequently accessed data)
- **Elasticsearch** for search (restaurant search)

---

## 8. Scalability Considerations

| Service | Scalability Factor | Mitigation |
|---------|-------------------|-----------|
| Restaurant Service | Read-heavy | Caching, Database indexing |
| Order Service | Write-heavy | Database optimization, Sharding |
| Delivery Service | Medium | Load balancing |
| Notification Service | High | Async processing, Message queue |

---

## 9. Security (Future Enhancements)

- [ ] JWT-based Authentication
- [ ] OAuth2.0 Authorization
- [ ] API Rate Limiting
- [ ] CORS Configuration
- [ ] HTTPS/TLS
- [ ] Data Encryption
- [ ] SQL Injection Prevention (ORM handles this)

---

## 10. Performance Targets

| Metric | Target |
|--------|--------|
| API Response Time | < 200ms |
| Restaurant Listing | < 100ms (with caching) |
| Order Creation | < 500ms |
| Notification Delivery | < 5 seconds |
| System Availability | 99.5% |

---

## 11. Technology Stack Summary

| Layer | Technology |
|-------|-----------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.1 |
| **API Gateway** | Spring Cloud Gateway |
| **Database** | H2 (Dev), PostgreSQL/MongoDB (Prod) |
| **ORM** | Hibernate/Spring Data JPA |
| **Container** | Docker |
| **Orchestration** | Docker Compose (Dev), Kubernetes (Prod) |
| **Monitoring** | ELK Stack, Prometheus (Future) |

---

## 12. Future Enhancements

1. **Messaging**: Kafka/RabbitMQ for event-driven architecture
2. **Caching**: Redis for performance optimization
3. **Service Discovery**: Eureka/Consul
4. **Configuration Management**: Spring Cloud Config
5. **Distributed Tracing**: Zipkin/Jaeger
6. **Security**: Spring Security, OAuth2.0
7. **Testing**: Contract testing, Chaos engineering
8. **Monitoring**: Advanced observability with OpenTelemetry

---

## Document Version
- **Version**: 1.0
- **Date**: December 22, 2025
- **Author**: Architecture Team
