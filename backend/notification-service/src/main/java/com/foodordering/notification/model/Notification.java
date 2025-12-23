package com.foodordering.notification.model;

import com.foodordering.common.models.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String notificationId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String type; // ORDER_CREATED, ORDER_CONFIRMED, DELIVERY_ASSIGNED, DELIVERED, CANCELLED

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(nullable = false)
    private String channel; // EMAIL, SMS, PUSH, IN_APP

    @Column(nullable = false)
    private String status; // PENDING, SENT, FAILED

    @Column(nullable = false)
    private String recipient; // email/phone/device_token

    private Integer retryCount = 0;

    private String failureReason;

    private String relatedOrderId;
}
