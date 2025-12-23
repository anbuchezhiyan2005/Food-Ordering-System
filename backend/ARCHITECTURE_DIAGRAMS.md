# System Architecture Diagrams

## 1. Overall System Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                              │
│                  (Web / Mobile Application)                       │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         │ HTTP/REST Requests
                         ▼
        ┌────────────────────────────────────┐
        │        API GATEWAY (8080)           │
        │  Spring Cloud Gateway               │
        │  • Request Routing                  │
        │  • Load Balancing                   │
        │  • Rate Limiting (Future)           │
        │  • Authentication (Future)          │
        └────┬──────────────┬──────────────┬──┘
             │              │              │
    ┌────────▼────────┐  ┌─▼────────────┐ │  ┌──────────────┐
    │ Restaurant      │  │ Order        │ │  │ Delivery     │
    │ Service (8081)  │  │ Service(8082)│ │  │ Service(8083)│
    └────────┬────────┘  └─┬────────────┘ │  └──────┬───────┘
             │              │              │         │
    ┌────────▼────────┐  ┌─▼────────────┐ │  ┌──────▼───────┐
    │ JPA/Hibernate   │  │ JPA/Hibernate│ │  │ JPA/Hibernate│
    └────────┬────────┘  └─┬────────────┘ │  └──────┬───────┘
             │              │              │         │
    ┌────────▼────────┐  ┌─▼────────────┐ │  ┌──────▼───────┐
    │ H2 Database     │  │ H2 Database  │ │  │ H2 Database  │
    │ (Restaurant)    │  │ (Order)      │ │  │ (Delivery)   │
    └─────────────────┘  └──────────────┘ │  └──────────────┘
                                           │
                                           │
                        ┌──────────────────▼─────────────┐
                        │ Notification Service (8084)     │
                        │ • Async Processing              │
                        │ • Multi-channel Support         │
                        │ • Email, SMS, Push, In-App      │
                        └──────────────────┬──────────────┘
                                           │
                        ┌──────────────────▼─────────────┐
                        │ H2 Database (Notification)      │
                        └───────────────────────────────┘
```

---

## 2. Request Flow Diagram

```
Client Request
     │
     ▼
┌─────────────────────────────────────┐
│         API Gateway                  │
│    Receives HTTP Request             │
│    Validates & Routes                │
└────────┬────────────────────────────┘
         │
         ├─── /api/v1/restaurants/** ──→ Restaurant Service
         │
         ├─── /api/v1/orders/** ────────→ Order Service
         │
         ├─── /api/v1/deliveries/** ────→ Delivery Service
         │
         └─── /api/v1/notifications/** ─→ Notification Service
                                         │
                                         ▼
                              ┌──────────────────────┐
                              │ Service Handler      │
                              │ • Controller         │
                              │ • Service Layer      │
                              │ • Repository Layer   │
                              └──────────┬───────────┘
                                         │
                                         ▼
                              ┌──────────────────────┐
                              │ Data Persistence     │
                              │ • JPA/Hibernate      │
                              │ • H2 Database        │
                              └──────────┬───────────┘
                                         │
                                         ▼
                              ┌──────────────────────┐
                              │ API Response         │
                              │ JSON with Status     │
                              └──────────┬───────────┘
                                         │
                                         ▼
                              API Gateway (Response)
                                         │
                                         ▼
                                  Client Response
```

---

## 3. Order Lifecycle Flow

```
START
  │
  ▼
┌─────────────────────┐
│ CREATED             │
│ Order Created       │
│ Status: CREATED     │
└────────┬────────────┘
         │
         │ Order Confirmed by Restaurant
         ▼
┌─────────────────────┐
│ CONFIRMED           │
│ Restaurant Accepted │
│ Status: CONFIRMED   │
└────────┬────────────┘
         │
         │ Restaurant Starts Preparation
         ▼
┌─────────────────────┐
│ PREPARING           │
│ Being Prepared      │
│ Status: PREPARING   │
└────────┬────────────┘
         │
         │ Assign Delivery Partner
         ▼
┌─────────────────────────────────┐
│ OUT_FOR_DELIVERY                │
│ With Delivery Partner            │
│ Status: OUT_FOR_DELIVERY         │
└────────┬────────────────────────┘
         │
         │ Order Delivered
         ▼
┌─────────────────────┐
│ DELIVERED           │
│ Successfully Delivered│
│ Status: DELIVERED   │
└────────┬────────────┘
         │
         ▼
       END

Alternative Path:
  CREATED/CONFIRMED/PREPARING → CANCELLED (On User Request)
```

---

## 4. Notification Service Processing Flow

```
┌─────────────────────────────────────────────────────────────┐
│                  Notification Request                        │
│  POST /notifications with Notification Object               │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
         ┌─────────────────────────────┐
         │ Create Notification Record  │
         │ Status: PENDING             │
         │ RetryCount: 0               │
         └────────────┬────────────────┘
                      │
                      ▼
         ┌─────────────────────────────┐
         │ Send Asynchronously (@Async)│
         └────────────┬────────────────┘
                      │
                      ▼
         ┌─────────────────────────────┐
         │ Select Channel              │
         ├─────────────┬───────────────┤
         │ EMAIL │ SMS │ PUSH │ IN_APP │
         └──┬────────┬──────┬────┬─────┘
            │        │      │    │
            ▼        ▼      ▼    ▼
        [Mock]   [Mock]  [Mock] [Mock]
            │        │      │    │
            └────┬───┴──────┴────┘
                 │
                 ▼
      ┌─────────────────────────┐
      │ Update Notification     │
      │ Status: SENT / FAILED   │
      └────────────┬────────────┘
                   │
        ┌──────────┴──────────┐
        │                     │
        ▼                     ▼
     SUCCESS              FAILURE
                            │
                            ▼
                   ┌─────────────────────┐
                   │ RetryCount < 3?     │
                   └──────┬──────┬───────┘
                          │      │
                       YES│      │NO
                          ▼      ▼
                        RETRY   FAILED
```

---

## 5. Service Dependencies

```
                   ┌───────────────────┐
                   │   API Gateway     │
                   │    (Port 8080)    │
                   └─────────┬─────────┘
                             │
            ┌────────────────┼────────────────┐
            │                │                │
            ▼                ▼                ▼
    ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
    │ Restaurant   │  │ Order Service│  │ Delivery     │
    │ Service      │  │ (Port 8082)  │  │ Service      │
    │ (Port 8081)  │  │              │  │ (Port 8083)  │
    └──────┬───────┘  └──────┬───────┘  └──────┬───────┘
           │                 │                 │
           │                 └────────┬────────┘
           │                          │
           └──────────────┬───────────┘
                          │
                          ▼
        ┌─────────────────────────────┐
        │ Notification Service        │
        │      (Port 8084)            │
        │                             │
        │ Async Processing            │
        │ Multi-Channel Support       │
        └─────────────────────────────┘

Legend:
→ Calls / Requests
← Async Events (Future with Kafka)
```

---

## 6. Database Schema Relationships

```
RESTAURANTS
├── id (PK)
├── restaurant_id (UK)
├── name
├── address
├── phone
├── email
├── is_active
├── rating
└── created_at, updated_at
    │
    └────────────┐
                 │
                 ▼
            MENUS
            ├── id (PK)
            ├── menu_id (UK)
            ├── restaurant_id (FK)
            ├── name
            ├── is_active
            └── created_at, updated_at
                │
                └────────────┐
                             │
                             ▼
                        MENU_ITEMS
                        ├── id (PK)
                        ├── item_id (UK)
                        ├── menu_id (FK)
                        ├── name
                        ├── price
                        ├── is_available
                        └── created_at, updated_at


ORDERS
├── id (PK)
├── order_id (UK)
├── user_id
├── restaurant_id (FK to RESTAURANTS)
├── status (ENUM)
├── total_amount
├── delivery_address
├── delivery_partner
├── created_at, updated_at
│
└────────────────┐
                 │
                 ▼
            ORDER_ITEMS
            ├── id (PK)
            ├── order_id (FK)
            ├── item_id
            ├── item_name
            ├── quantity
            ├── price
            └── created_at, updated_at


DELIVERY_PARTNERS
├── id (PK)
├── partner_id (UK)
├── name
├── phone (UK)
├── email
├── vehicle_type
├── is_active
├── is_available
├── rating
└── created_at, updated_at
    │
    └────────────┐
                 │
                 ▼
            DELIVERIES
            ├── id (PK)
            ├── delivery_id (UK)
            ├── order_id
            ├── delivery_partner_id (FK)
            ├── status
            ├── pickup_address
            ├── delivery_address
            ├── otp
            └── created_at, updated_at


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
├── related_order_id
└── created_at, updated_at
```

---

## 7. Deployment Architecture - Docker

```
┌───────────────────────────────────────────────────────────────┐
│                   Docker Compose Network                      │
│              (food-ordering-network - bridge)                 │
│                                                               │
│  ┌────────────────┐  ┌────────────────┐  ┌──────────────┐   │
│  │ API Gateway    │  │ Restaurant     │  │ Order        │   │
│  │ :8080          │  │ Service :8081  │  │ Service :8082│  │
│  │                │  │                │  │              │   │
│  │ Container      │  │ Container      │  │ Container    │   │
│  │ spring:17-jre  │  │ spring:17-jre  │  │ spring:17-jre│  │
│  └────────┬───────┘  └────────┬───────┘  └──────┬───────┘   │
│           │                   │                 │            │
│  ┌────────▼────────┐  ┌───────▼────────┐  ┌────▼──────────┐ │
│  │ Delivery Service│  │ Notification   │  │ Health Checks │ │
│  │ :8083           │  │ Service :8084  │  │ (Polling)     │ │
│  │                 │  │                │  └───────────────┘ │
│  │ Container       │  │ Container      │                    │
│  │ spring:17-jre   │  │ spring:17-jre  │                    │
│  └─────────────────┘  └────────────────┘                    │
│                                                              │
└──────────────────────────────────────────────────────────────┘
         │
         ├─→ Exposed Ports: 8080-8084
         ├─→ Internal Communication: Service Name Resolution
         └─→ Network: food-ordering-network
```

---

## 8. Technology Stack Visualization

```
┌─────────────────────────────────────────────────────────────┐
│                    TECHNOLOGY STACK                         │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  RUNTIME       FRAMEWORK      DATABASE    ORCHESTRATION    │
│  ┌──────────┐  ┌────────────┐ ┌────────┐ ┌────────────┐   │
│  │ Java 17  │  │ Spring Boot│ │ H2     │ │ Docker     │   │
│  │ (LTS)    │  │ 3.2.1      │ │ (Dev)  │ │ Compose    │   │
│  └──────────┘  │            │ │        │ └────────────┘   │
│                │ Spring     │ └────────┘                   │
│  BUILD TOOL    │ Cloud      │ ┌────────┐ ┌────────────┐   │
│  ┌──────────┐  │ Gateway    │ │PgSQL   │ │ Kubernetes │  │
│  │ Maven    │  │            │ │(Prod)  │ │ (Future)   │   │
│  │ 3.9.4    │  └────────────┘ └────────┘ └────────────┘   │
│  └──────────┘                                              │
│                ORM            LOGGING    API FORMAT        │
│  CONTAINER     ┌──────────┐  ┌────────┐ ┌────────────┐   │
│  ┌──────────┐  │Hibernate │  │SLF4J   │ │ JSON/REST  │   │
│  │ Docker   │  │Spring    │  │Log4j2  │ │ HTTP 1.1   │   │
│  │& Compose │  │Data JPA  │  │(Config)│ └────────────┘   │
│  └──────────┘  └──────────┘  └────────┘                   │
│                                                            │
└────────────────────────────────────────────────────────────┘
```

---

## 9. Scaling Strategy

```
Current (Single Instance):
  ┌─────────────┐
  │ Restaurant  │ 1 Instance
  │ Service     │
  └─────────────┘

Horizontal Scaling (Multiple Instances):
  ┌─────────────────────────────────────┐
  │ Load Balancer / API Gateway         │
  └──────────┬──────────────┬───────────┘
             │              │
  ┌──────────▼──┐  ┌───────▼─────────┐
  │ Restaurant  │  │ Restaurant      │
  │ Service     │  │ Service         │
  │ Instance 1  │  │ Instance 2      │
  └─────────────┘  └─────────────────┘

Database Scaling:
  Per-Service Database (Prevents Bottleneck)
  ┌─────────────┐  ┌─────────────┐  ┌──────────────┐
  │ Restaurant  │  │ Order       │  │ Delivery     │
  │ DB          │  │ DB          │  │ DB           │
  └─────────────┘  └─────────────┘  └──────────────┘
```

---

## 10. Future Enhancement Architecture

```
Current State (Synchronous):
Order Service → Notification Service
(Blocking Call)

Future State (Event-Driven):
Order Service ──(Publish)──→ Kafka/RabbitMQ ←──(Subscribe)── Notification Service
                            │                  (Async, Non-Blocking)
                            │
                    Event: OrderCreated
                    Event: OrderDelivered
                    Event: OrderCancelled
                            
Caching Layer (Future):
┌──────────────┐
│ Redis        │
│ Cache        │
└──────────────┘
      ▲
      │ Cache
      │ Frequently
      │ Accessed Data
      │ (Restaurants,
      │  Menus)
      │
┌─────┴──────────┐
│ Restaurant DB  │
│ (Source of     │
│  Truth)        │
└────────────────┘
```

---

## Document Information

- **Created**: December 22, 2025
- **Version**: 1.0
- **Diagram Tools**: ASCII Art / Text-based
- **Last Updated**: December 22, 2025
