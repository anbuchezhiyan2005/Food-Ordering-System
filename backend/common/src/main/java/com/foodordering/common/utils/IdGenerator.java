package com.foodordering.common.utils;

import java.util.UUID;

public class IdGenerator {
    
    public static String generateId(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    public static String generateRestaurantId() {
        return generateId("REST");
    }

    public static String generateOrderId() {
        return generateId("ORD");
    }

    public static String generateDeliveryId() {
        return generateId("DEL");
    }

    public static String generateNotificationId() {
        return generateId("NOTIF");
    }

    public static String generateUserId() {
        return generateId("USER");
    }
}
