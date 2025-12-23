package com.foodordering.order.controller;

import com.foodordering.common.dto.ApiResponse;
import com.foodordering.order.enums.OrderStatus;
import com.foodordering.order.model.Order;
import com.foodordering.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<Order>> createOrder(@RequestBody Order order) {
        Order createdOrder = orderService.createOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(createdOrder, "Order created successfully"));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<Order>> getOrder(@PathVariable String orderId) {
        return orderService.getOrderById(orderId)
                .map(order -> ResponseEntity.ok(ApiResponse.success(order, "Order retrieved successfully")))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByUser(@PathVariable String userId) {
        List<Order> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved successfully"));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByRestaurant(@PathVariable String restaurantId) {
        List<Order> orders = orderService.getOrdersByRestaurantId(restaurantId);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved successfully"));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<Order>> updateOrderStatus(
            @PathVariable String orderId,
            @RequestParam OrderStatus status) {
        Order updated = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(ApiResponse.success(updated, "Order status updated successfully"));
    }

    @PatchMapping("/{orderId}/delivery-partner")
    public ResponseEntity<ApiResponse<Order>> assignDeliveryPartner(
            @PathVariable String orderId,
            @RequestParam String deliveryPartnerId) {
        Order updated = orderService.assignDeliveryPartner(orderId, deliveryPartnerId);
        return ResponseEntity.ok(ApiResponse.success(updated, "Delivery partner assigned successfully"));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<ApiResponse<Order>> cancelOrder(@PathVariable String orderId) {
        Order cancelled = orderService.cancelOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success(cancelled, "Order cancelled successfully"));
    }
}
