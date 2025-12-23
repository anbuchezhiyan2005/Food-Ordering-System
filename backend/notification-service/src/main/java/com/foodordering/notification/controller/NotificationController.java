package com.foodordering.notification.controller;

import com.foodordering.common.dto.ApiResponse;
import com.foodordering.notification.model.Notification;
import com.foodordering.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<ApiResponse<Notification>> sendNotification(@RequestBody Notification notification) {
        Notification created = notificationService.createNotification(notification);
        // Send asynchronously
        notificationService.sendNotificationAsync(created.getNotificationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Notification sent successfully"));
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Notification>> getNotification(@PathVariable String notificationId) {
        return notificationService.getNotificationById(notificationId)
                .map(notification -> ResponseEntity.ok(ApiResponse.success(notification, "Notification retrieved successfully")))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationsByUser(@PathVariable String userId) {
        List<Notification> notifications = notificationService.getNotificationsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(notifications, "Notifications retrieved successfully"));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationsByOrder(@PathVariable String orderId) {
        List<Notification> notifications = notificationService.getNotificationsByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(notifications, "Notifications retrieved successfully"));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<Notification>>> getPendingNotifications() {
        List<Notification> notifications = notificationService.getPendingNotifications();
        return ResponseEntity.ok(ApiResponse.success(notifications, "Pending notifications retrieved successfully"));
    }
}
