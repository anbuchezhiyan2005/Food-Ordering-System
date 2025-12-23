package com.foodordering.notification.repository;

import com.foodordering.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Optional<Notification> findByNotificationId(String notificationId);
    List<Notification> findByUserId(String userId);
    List<Notification> findByStatus(String status);
    List<Notification> findByRelatedOrderId(String orderId);
}
