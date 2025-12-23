# Low-Level Design (LLD) - Food Ordering System

## Document Overview
This document provides detailed design specifications for each service in the Food Ordering System.

---

## 1. Restaurant Service - Detailed Design

### 1.1 Entity Design

#### Restaurant Entity
```java
@Entity
@Table(name = "restaurants")
public class Restaurant extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String restaurantId;        // REST_xxxxxxxx
    
    @Column(nullable = false)
    private String name;                // e.g., "Pizza Palace"
    
    @Column(nullable = false)
    private String address;             // Full address
    
    @Column(nullable = false)
    private String phone;               // Contact number
    
    @Column(nullable = false)
    private String email;               // Email address
    
    @Column(nullable = false)
    private Boolean isActive;           // Soft delete flag
    
    private String description;         // Restaurant description
    
    private Double rating;              // Average rating (1-5)
    
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL)
    private List<Menu> menus;          // List of menus
}
```

#### Menu Entity
```java
@Entity
@Table(name = "menus")
public class Menu extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String menuId;              // MNU_xxxxxxxx
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;
    
    @Column(nullable = false)
    private String name;                // e.g., "Breakfast Menu"
    
    private String description;
    
    @Column(nullable = false)
    private Boolean isActive;           // Active/Inactive
    
    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL)
    private List<MenuItem> items;      // Menu items
}
```

#### MenuItem Entity
```java
@Entity
@Table(name = "menu_items")
public class MenuItem extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String itemId;              // ITM_xxxxxxxx
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id")
    private Menu menu;
    
    @Column(nullable = false)
    private String name;                // e.g., "Margherita Pizza"
    
    private String description;
    
    @Column(nullable = false)
    private Double price;               // Price in currency
    
    private String image;               // Image URL
    
    @Column(nullable = false)
    private Boolean isAvailable;        // Availability flag
    
    private Integer preparationTime;    // Preparation time in minutes
}
```

### 1.2 Repository Design

```java
@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    Optional<Restaurant> findByRestaurantId(String restaurantId);
    List<Restaurant> findByIsActiveTrue();
    List<Restaurant> findByNameContainingIgnoreCase(String name);
    List<Restaurant> findByRatingGreaterThanEqual(Double rating);
}

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    List<Menu> findByRestaurant_Id(Long restaurantId);
    Optional<Menu> findByMenuId(String menuId);
}

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByMenu_Id(Long menuId);
    Optional<MenuItem> findByItemId(String itemId);
    List<MenuItem> findByMenu_Restaurant_Id(Long restaurantId);
}
```

### 1.3 Service Layer

```java
@Service
@Transactional
public class RestaurantService {
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    // Register new restaurant
    public Restaurant registerRestaurant(Restaurant restaurant) {
        restaurant.setRestaurantId(IdGenerator.generateRestaurantId());
        restaurant.setIsActive(true);
        restaurant.setRating(0.0);
        return restaurantRepository.save(restaurant);
    }
    
    // Get restaurant by ID
    public Optional<Restaurant> getRestaurantById(String restaurantId) {
        return restaurantRepository.findByRestaurantId(restaurantId);
    }
    
    // List all active restaurants with pagination
    public List<Restaurant> getAllActiveRestaurants(
            int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, 
                Sort.by("rating").descending());
        return restaurantRepository.findByIsActiveTrue();
    }
    
    // Search restaurants by name
    public List<Restaurant> searchRestaurants(String query) {
        return restaurantRepository
                .findByNameContainingIgnoreCase(query);
    }
    
    // Update restaurant details
    public Restaurant updateRestaurant(
            String restaurantId, 
            Restaurant updatedRestaurant) {
        return restaurantRepository.findByRestaurantId(restaurantId)
            .map(restaurant -> {
                restaurant.setName(updatedRestaurant.getName());
                restaurant.setAddress(updatedRestaurant.getAddress());
                restaurant.setPhone(updatedRestaurant.getPhone());
                restaurant.setEmail(updatedRestaurant.getEmail());
                restaurant.setDescription(updatedRestaurant.getDescription());
                return restaurantRepository.save(restaurant);
            })
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Restaurant not found: " + restaurantId));
    }
    
    // Soft delete restaurant
    public void deleteRestaurant(String restaurantId) {
        restaurantRepository.findByRestaurantId(restaurantId)
            .ifPresent(restaurant -> {
                restaurant.setIsActive(false);
                restaurantRepository.save(restaurant);
            });
    }
}

@Service
@Transactional
public class MenuService {
    
    @Autowired
    private MenuRepository menuRepository;
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    // Create menu for restaurant
    public Menu createMenu(String restaurantId, Menu menu) {
        Restaurant restaurant = restaurantRepository
                .findByRestaurantId(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Restaurant not found"));
        
        menu.setMenuId(IdGenerator.generateId("MNU"));
        menu.setRestaurant(restaurant);
        menu.setIsActive(true);
        return menuRepository.save(menu);
    }
    
    // Get menu by ID
    public Optional<Menu> getMenuById(String menuId) {
        return menuRepository.findByMenuId(menuId);
    }
    
    // Get restaurant menus
    public List<Menu> getRestaurantMenus(String restaurantId) {
        Restaurant restaurant = restaurantRepository
                .findByRestaurantId(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Restaurant not found"));
        return menuRepository.findByRestaurant_Id(restaurant.getId());
    }
    
    // Update menu
    public Menu updateMenu(String menuId, Menu updatedMenu) {
        return menuRepository.findByMenuId(menuId)
            .map(menu -> {
                menu.setName(updatedMenu.getName());
                menu.setDescription(updatedMenu.getDescription());
                menu.setIsActive(updatedMenu.getIsActive());
                return menuRepository.save(menu);
            })
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Menu not found"));
    }
}
```

### 1.4 Controller Layer

```java
@RestController
@RequestMapping("/api/v1/restaurants")
public class RestaurantController {
    
    @Autowired
    private RestaurantService restaurantService;
    @Autowired
    private MenuService menuService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Restaurant>> createRestaurant(
            @Valid @RequestBody Restaurant restaurant) {
        Restaurant created = restaurantService.registerRestaurant(restaurant);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(created, 
                    "Restaurant registered successfully"));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Restaurant>>> listRestaurants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        List<Restaurant> restaurants = restaurantService
                .getAllActiveRestaurants(page, pageSize);
        return ResponseEntity.ok(
            ApiResponse.success(restaurants, 
                    "Restaurants retrieved successfully"));
    }
    
    @GetMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<Restaurant>> getRestaurant(
            @PathVariable String restaurantId) {
        return restaurantService.getRestaurantById(restaurantId)
            .map(restaurant -> ResponseEntity.ok(
                    ApiResponse.success(restaurant, 
                            "Restaurant retrieved successfully")))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<Restaurant>> updateRestaurant(
            @PathVariable String restaurantId,
            @Valid @RequestBody Restaurant restaurant) {
        Restaurant updated = restaurantService
                .updateRestaurant(restaurantId, restaurant);
        return ResponseEntity.ok(ApiResponse.success(updated, 
                "Restaurant updated successfully"));
    }
    
    @DeleteMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<Void>> deleteRestaurant(
            @PathVariable String restaurantId) {
        restaurantService.deleteRestaurant(restaurantId);
        return ResponseEntity.ok(
            ApiResponse.success(null, 
                    "Restaurant deleted successfully"));
    }
}
```

### 1.5 API Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/restaurants` | Register new restaurant |
| GET | `/api/v1/restaurants` | List all active restaurants |
| GET | `/api/v1/restaurants/{id}` | Get restaurant details |
| PUT | `/api/v1/restaurants/{id}` | Update restaurant |
| DELETE | `/api/v1/restaurants/{id}` | Delete restaurant (soft) |

---

## 2. Order Service - Detailed Design

### 2.1 Enums

```java
public enum OrderStatus {
    CREATED,              // Order created
    CONFIRMED,            // Restaurant confirmed
    PREPARING,            // Being prepared
    OUT_FOR_DELIVERY,     // With delivery partner
    DELIVERED,            // Delivered successfully
    CANCELLED             // Cancelled
}
```

### 2.2 Entity Design

#### Order Entity
```java
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String orderId;             // ORD_xxxxxxxx
    
    @Column(nullable = false)
    private String userId;              // User who placed order
    
    @Column(nullable = false)
    private String restaurantId;        // Restaurant reference
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;         // Current status
    
    @Column(nullable = false)
    private Double totalAmount;         // Total order amount
    
    @Column(nullable = false)
    private String deliveryAddress;     // Delivery location
    
    private String deliveryPartner;     // Assigned delivery partner ID
    
    private LocalDateTime estimatedDeliveryTime;
    
    private LocalDateTime actualDeliveryTime;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> items;
    
    private String notes;               // Special instructions
}
```

#### OrderItem Entity
```java
@Entity
@Table(name = "order_items")
public class OrderItem extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(nullable = false)
    private String itemId;              // Menu item ID
    
    @Column(nullable = false)
    private String itemName;            // Item name snapshot
    
    @Column(nullable = false)
    private Integer quantity;           // Quantity ordered
    
    @Column(nullable = false)
    private Double price;               // Price at order time
    
    private String specialInstructions;  // Special requests
}
```

### 2.3 Repository Design

```java
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderId(String orderId);
    List<Order> findByUserId(String userId);
    List<Order> findByRestaurantId(String restaurantId);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrder_Id(Long orderId);
}
```

### 2.4 Service Layer

```java
@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    // Create new order
    public Order createOrder(Order order) {
        order.setOrderId(IdGenerator.generateOrderId());
        order.setStatus(OrderStatus.CREATED);
        
        // Calculate total from items
        double total = order.getItems().stream()
            .mapToDouble(item -> item.getPrice() * item.getQuantity())
            .sum();
        order.setTotalAmount(total);
        
        return orderRepository.save(order);
    }
    
    // Get order by ID
    public Optional<Order> getOrderById(String orderId) {
        return orderRepository.findByOrderId(orderId);
    }
    
    // Get user orders
    public List<Order> getOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId);
    }
    
    // Get restaurant orders
    public List<Order> getOrdersByRestaurantId(String restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }
    
    // Update order status (State Machine)
    public Order updateOrderStatus(String orderId, OrderStatus newStatus) {
        Order order = orderRepository.findByOrderId(orderId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Order not found: " + orderId));
        
        // Validate state transition
        if (!isValidStateTransition(order.getStatus(), newStatus)) {
            throw new InvalidStateTransitionException(
                    "Cannot transition from " + order.getStatus() + 
                    " to " + newStatus);
        }
        
        order.setStatus(newStatus);
        
        // Set delivery time if DELIVERED
        if (newStatus == OrderStatus.DELIVERED) {
            order.setActualDeliveryTime(LocalDateTime.now());
        }
        
        return orderRepository.save(order);
    }
    
    // State transition validation
    private boolean isValidStateTransition(
            OrderStatus from, OrderStatus to) {
        switch(from) {
            case CREATED:
                return to == OrderStatus.CONFIRMED || 
                       to == OrderStatus.CANCELLED;
            case CONFIRMED:
                return to == OrderStatus.PREPARING || 
                       to == OrderStatus.CANCELLED;
            case PREPARING:
                return to == OrderStatus.OUT_FOR_DELIVERY || 
                       to == OrderStatus.CANCELLED;
            case OUT_FOR_DELIVERY:
                return to == OrderStatus.DELIVERED;
            case DELIVERED:
            case CANCELLED:
                return false; // Terminal states
            default:
                return false;
        }
    }
    
    // Assign delivery partner
    public Order assignDeliveryPartner(String orderId, String partnerId) {
        Order order = orderRepository.findByOrderId(orderId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Order not found"));
        
        order.setDeliveryPartner(partnerId);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        return orderRepository.save(order);
    }
    
    // Cancel order
    public Order cancelOrder(String orderId) {
        Order order = orderRepository.findByOrderId(orderId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Order not found"));
        
        if (!canBeCancelled(order.getStatus())) {
            throw new InvalidOperationException(
                    "Order cannot be cancelled in " + 
                    order.getStatus() + " status");
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
    
    private boolean canBeCancelled(OrderStatus status) {
        return status == OrderStatus.CREATED || 
               status == OrderStatus.CONFIRMED;
    }
}
```

### 2.5 Controller Layer

```java
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Order>> createOrder(
            @Valid @RequestBody Order order) {
        Order created = orderService.createOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(created, 
                    "Order created successfully"));
    }
    
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<Order>> getOrder(
            @PathVariable String orderId) {
        return orderService.getOrderById(orderId)
            .map(order -> ResponseEntity.ok(
                    ApiResponse.success(order, 
                            "Order retrieved successfully")))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByUser(
            @PathVariable String userId) {
        List<Order> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(orders, 
                "Orders retrieved successfully"));
    }
    
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<Order>> updateOrderStatus(
            @PathVariable String orderId,
            @RequestParam OrderStatus status) {
        Order updated = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(ApiResponse.success(updated, 
                "Order status updated successfully"));
    }
    
    @DeleteMapping("/{orderId}")
    public ResponseEntity<ApiResponse<Order>> cancelOrder(
            @PathVariable String orderId) {
        Order cancelled = orderService.cancelOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success(cancelled, 
                "Order cancelled successfully"));
    }
}
```

---

## 3. Delivery Service - Detailed Design

### 3.1 Entity Design

#### DeliveryPartner Entity
```java
@Entity
@Table(name = "delivery_partners")
public class DeliveryPartner extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String partnerId;           // DEL_PARTNER_xxxxx
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String phone;
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String vehicleType;         // BIKE, CAR, SCOOTER
    
    @Column(nullable = false)
    private String vehicleNumber;
    
    @Column(nullable = false)
    private Boolean isActive;
    
    @Column(nullable = false)
    private Boolean isAvailable;
    
    private String currentLocation;
    
    private Double rating;
}
```

#### Delivery Entity
```java
@Entity
@Table(name = "deliveries")
public class Delivery extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String deliveryId;          // DEL_xxxxxxxx
    
    @Column(nullable = false)
    private String orderId;             // Reference to order
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_partner_id")
    private DeliveryPartner deliveryPartner;
    
    @Column(nullable = false)
    private String pickupAddress;
    
    @Column(nullable = false)
    private String deliveryAddress;
    
    @Column(nullable = false)
    private String status;              // PENDING, PICKED_UP, IN_TRANSIT, DELIVERED
    
    private LocalDateTime pickupTime;
    
    private LocalDateTime estimatedDeliveryTime;
    
    private LocalDateTime actualDeliveryTime;
    
    private Double distance;            // in kilometers
    
    private Integer estimatedDuration;  // in minutes
    
    private String currentLocation;     // for mock tracking
    
    @Column(length = 6)
    private String otp;                 // One-Time Password
}
```

### 3.2 Service Layer

```java
@Service
@Transactional
public class DeliveryService {
    
    @Autowired
    private DeliveryRepository deliveryRepository;
    @Autowired
    private DeliveryPartnerRepository partnerRepository;
    
    // Create delivery
    public Delivery createDelivery(Delivery delivery) {
        delivery.setDeliveryId(IdGenerator.generateDeliveryId());
        delivery.setStatus("PENDING");
        delivery.setOtp(generateOTP());
        return deliveryRepository.save(delivery);
    }
    
    // Assign delivery partner (find available or use specified)
    public Delivery assignDeliveryPartner(String deliveryId, String partnerId) {
        Delivery delivery = deliveryRepository.findByDeliveryId(deliveryId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Delivery not found"));
        
        DeliveryPartner partner = partnerRepository
                .findByPartnerId(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery partner not found"));
        
        if (!partner.getIsAvailable()) {
            throw new InvalidOperationException(
                    "Delivery partner is not available");
        }
        
        delivery.setDeliveryPartner(partner);
        delivery.setStatus("PICKED_UP");
        delivery.setPickupTime(LocalDateTime.now());
        delivery.setEstimatedDeliveryTime(
                LocalDateTime.now().plusMinutes(45));
        
        partner.setIsAvailable(false);
        partnerRepository.save(partner);
        
        return deliveryRepository.save(delivery);
    }
    
    // Get available partners (for auto-assignment)
    public List<DeliveryPartner> getAvailablePartners() {
        return partnerRepository.findByIsAvailableTrue();
    }
    
    // Update delivery status
    public Delivery updateDeliveryStatus(String deliveryId, String newStatus) {
        Delivery delivery = deliveryRepository.findByDeliveryId(deliveryId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Delivery not found"));
        
        delivery.setStatus(newStatus);
        
        // Mark partner as available when delivered
        if ("DELIVERED".equals(newStatus)) {
            delivery.setActualDeliveryTime(LocalDateTime.now());
            if (delivery.getDeliveryPartner() != null) {
                DeliveryPartner partner = delivery.getDeliveryPartner();
                partner.setIsAvailable(true);
                partnerRepository.save(partner);
            }
        }
        
        return deliveryRepository.save(delivery);
    }
    
    // Mock: Simulate live delivery updates
    public Delivery simulateDeliveryUpdate(String deliveryId) {
        Delivery delivery = deliveryRepository.findByDeliveryId(deliveryId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Delivery not found"));
        
        switch(delivery.getStatus()) {
            case "PENDING":
                delivery.setStatus("PICKED_UP");
                delivery.setPickupTime(LocalDateTime.now());
                break;
            case "PICKED_UP":
                delivery.setStatus("IN_TRANSIT");
                delivery.setCurrentLocation("On the way");
                break;
            case "IN_TRANSIT":
                delivery.setStatus("DELIVERED");
                delivery.setActualDeliveryTime(LocalDateTime.now());
                delivery.setCurrentLocation(delivery.getDeliveryAddress());
                
                // Mark partner as available
                if (delivery.getDeliveryPartner() != null) {
                    DeliveryPartner partner = delivery.getDeliveryPartner();
                    partner.setIsAvailable(true);
                    partnerRepository.save(partner);
                }
                break;
        }
        
        return deliveryRepository.save(delivery);
    }
    
    private String generateOTP() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(999999));
    }
}
```

---

## 4. Notification Service - Detailed Design

### 4.1 Entity Design

```java
@Entity
@Table(name = "notifications")
public class Notification extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String notificationId;      // NOTIF_xxxxx
    
    @Column(nullable = false)
    private String userId;              // Target user
    
    @Column(nullable = false)
    private String type;                // ORDER_CREATED, DELIVERED, etc.
    
    @Column(nullable = false)
    private String subject;             // Email subject or title
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;             // Notification message
    
    @Column(nullable = false)
    private String channel;             // EMAIL, SMS, PUSH, IN_APP
    
    @Column(nullable = false)
    private String status;              // PENDING, SENT, FAILED
    
    @Column(nullable = false)
    private String recipient;           // email/phone/token
    
    private Integer retryCount;         // Retry counter
    
    private String failureReason;
    
    private String relatedOrderId;      // Order reference
}
```

### 4.2 Service Layer

```java
@Service
@Transactional
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private NotificationChannelService channelService;
    
    @Autowired
    private TaskExecutor taskExecutor; // For async processing
    
    // Create and send notification asynchronously
    public Notification sendNotification(Notification notification) {
        notification.setNotificationId(
                IdGenerator.generateNotificationId());
        notification.setStatus("PENDING");
        notification.setRetryCount(0);
        
        Notification saved = notificationRepository.save(notification);
        
        // Send asynchronously
        sendNotificationAsync(saved.getNotificationId());
        
        return saved;
    }
    
    @Async
    public void sendNotificationAsync(String notificationId) {
        try {
            notificationRepository.findByNotificationId(notificationId)
                .ifPresent(notification -> {
                    try {
                        boolean sent = channelService.send(notification);
                        
                        if (sent) {
                            notification.setStatus("SENT");
                        } else {
                            handleFailure(notification, 
                                    "Failed to send notification");
                        }
                        
                        notificationRepository.save(notification);
                    } catch (Exception e) {
                        handleFailure(notification, e.getMessage());
                    }
                });
        } catch (Exception e) {
            log.error("Error sending notification: " + notificationId, e);
        }
    }
    
    // Retry pending notifications
    @Scheduled(fixedDelay = 60000) // Every 60 seconds
    public void retryPendingNotifications() {
        List<Notification> pending = notificationRepository
                .findByStatus("PENDING");
        
        for (Notification notification : pending) {
            if (notification.getRetryCount() < 3) {
                sendNotificationAsync(notification.getNotificationId());
            }
        }
    }
    
    private void handleFailure(Notification notification, String reason) {
        notification.setFailureReason(reason);
        notification.setRetryCount(
                (notification.getRetryCount() != null ? 
                    notification.getRetryCount() : 0) + 1);
        
        if (notification.getRetryCount() >= 3) {
            notification.setStatus("FAILED");
            log.error("Notification failed after 3 retries: " + 
                    notification.getNotificationId());
        } else {
            notification.setStatus("PENDING");
        }
    }
}

@Service
public class NotificationChannelService {
    
    public boolean send(Notification notification) {
        try {
            switch (notification.getChannel().toUpperCase()) {
                case "EMAIL":
                    return sendEmail(notification);
                case "SMS":
                    return sendSMS(notification);
                case "PUSH":
                    return sendPushNotification(notification);
                case "IN_APP":
                    return sendInAppNotification(notification);
                default:
                    return false;
            }
        } catch (Exception e) {
            log.error("Error sending notification", e);
            return false;
        }
    }
    
    private boolean sendEmail(Notification notification) {
        // SendGrid/AWS SES integration
        log.info("Sending email to: " + notification.getRecipient());
        // Actual implementation would call email service
        return true;
    }
    
    private boolean sendSMS(Notification notification) {
        // Twilio/AWS SNS integration
        log.info("Sending SMS to: " + notification.getRecipient());
        // Actual implementation would call SMS service
        return true;
    }
    
    private boolean sendPushNotification(Notification notification) {
        // Firebase/AWS SNS integration
        log.info("Sending push to: " + notification.getRecipient());
        // Actual implementation would call push service
        return true;
    }
    
    private boolean sendInAppNotification(Notification notification) {
        // WebSocket/SSE implementation
        log.info("Sending in-app notification to: " + 
                notification.getUserId());
        // Actual implementation would broadcast via WebSocket
        return true;
    }
}
```

---

## 5. Cross-Cutting Concerns

### 5.1 Global Exception Handler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(
            ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidTransition(
            InvalidStateTransitionException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(ex.getMessage()));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(
            Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("An error occurred: " + ex.getMessage()));
    }
}
```

### 5.2 Custom Exceptions

```java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}

public class InvalidOperationException extends RuntimeException {
    public InvalidOperationException(String message) {
        super(message);
    }
}
```

---

## 6. Data Validation

### 6.1 Request Validation

```java
@Entity
public class Restaurant {
    @NotBlank(message = "Restaurant name is required")
    @Size(min = 2, max = 100)
    private String name;
    
    @NotBlank(message = "Address is required")
    private String address;
    
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\d{10}$")
    private String phone;
    
    @NotBlank(message = "Email is required")
    @Email
    private String email;
}
```

---

## 7. Testing Strategy

### 7.1 Unit Testing Example

```java
@SpringBootTest
public class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @InjectMocks
    private OrderService orderService;
    
    @Test
    public void testCreateOrder() {
        // Arrange
        Order order = new Order();
        order.setUserId("USER_001");
        order.setRestaurantId("REST_001");
        order.setTotalAmount(500.0);
        
        when(orderRepository.save(any(Order.class)))
            .thenReturn(order);
        
        // Act
        Order result = orderService.createOrder(order);
        
        // Assert
        assertNotNull(result.getOrderId());
        assertEquals(OrderStatus.CREATED, result.getStatus());
    }
}
```

---

## Document Version
- **Version**: 1.0
- **Date**: December 22, 2025
- **Author**: Development Team
