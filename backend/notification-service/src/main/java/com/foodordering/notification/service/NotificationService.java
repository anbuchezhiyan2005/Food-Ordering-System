package com.foodordering.notification.service;

import com.foodordering.common.utils.IdGenerator;
import com.foodordering.notification.model.Notification;
import com.foodordering.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationChannelService notificationChannelService;

    public Notification createNotification(Notification notification) {
        notification.setNotificationId(IdGenerator.generateNotificationId());
        notification.setStatus("PENDING");
        notification.setRetryCount(0);
        return notificationRepository.save(notification);
    }

    @Async
    public void sendNotificationAsync(String notificationId) {
        try {
            notificationRepository.findByNotificationId(notificationId).ifPresent(notification -> {
                try {
                    boolean sent = notificationChannelService.send(notification);
                    if (sent) {
                        notification.setStatus("SENT");
                    } else {
                        handleFailure(notification, "Failed to send notification");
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

    public Optional<Notification> getNotificationById(String notificationId) {
        return notificationRepository.findByNotificationId(notificationId);
    }

    public List<Notification> getNotificationsByUserId(String userId) {
        return notificationRepository.findByUserId(userId);
    }

    public List<Notification> getPendingNotifications() {
        return notificationRepository.findByStatus("PENDING");
    }

    public List<Notification> getNotificationsByOrderId(String orderId) {
        return notificationRepository.findByRelatedOrderId(orderId);
    }

    private void handleFailure(Notification notification, String reason) {
        notification.setFailureReason(reason);
        notification.setRetryCount(notification.getRetryCount() + 1);
        
        if (notification.getRetryCount() < 3) {
            notification.setStatus("PENDING");
            log.info("Notification marked for retry: " + notification.getNotificationId());
        } else {
            notification.setStatus("FAILED");
            log.error("Notification failed after 3 retries: " + notification.getNotificationId());
        }
    }
}
