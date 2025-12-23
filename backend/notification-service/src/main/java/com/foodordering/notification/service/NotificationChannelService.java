package com.foodordering.notification.service;

import com.foodordering.notification.model.Notification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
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
                    log.warn("Unknown notification channel: " + notification.getChannel());
                    return false;
            }
        } catch (Exception e) {
            log.error("Error sending notification via " + notification.getChannel(), e);
            return false;
        }
    }

    // Mock Email Implementation
    private boolean sendEmail(Notification notification) {
        log.info("Sending Email Notification to: " + notification.getRecipient());
        log.info("Subject: " + notification.getSubject());
        log.info("Message: " + notification.getMessage());
        // In production, integrate with SendGrid, AWS SES, etc.
        return true;
    }

    // Mock SMS Implementation
    private boolean sendSMS(Notification notification) {
        log.info("Sending SMS Notification to: " + notification.getRecipient());
        log.info("Message: " + notification.getMessage());
        // In production, integrate with Twilio, AWS SNS, etc.
        return true;
    }

    // Mock Push Notification Implementation
    private boolean sendPushNotification(Notification notification) {
        log.info("Sending Push Notification to device: " + notification.getRecipient());
        log.info("Title: " + notification.getSubject());
        log.info("Body: " + notification.getMessage());
        // In production, integrate with Firebase Cloud Messaging, AWS SNS, etc.
        return true;
    }

    // Mock In-App Notification Implementation
    private boolean sendInAppNotification(Notification notification) {
        log.info("Sending In-App Notification to user: " + notification.getUserId());
        log.info("Message: " + notification.getMessage());
        // In production, use WebSocket or Server-Sent Events
        return true;
    }
}
