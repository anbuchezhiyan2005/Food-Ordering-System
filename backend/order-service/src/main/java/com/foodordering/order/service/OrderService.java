package com.foodordering.order.service;

import com.foodordering.common.utils.IdGenerator;
import com.foodordering.order.enums.OrderStatus;
import com.foodordering.order.model.Order;
import com.foodordering.order.model.OrderItem;
import com.foodordering.order.repository.OrderRepository;
import com.foodordering.order.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public Order createOrder(Order order) {
        // Generate and set the orderId
        if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
            order.setOrderId(IdGenerator.generateOrderId());
        }

        // Ensure the items list is not null
        if (order.getItems() == null) {
            order.setItems(new ArrayList<>());
        }

        // Ensure proper association between Order and OrderItem
        for (OrderItem item : order.getItems()) {
            item.setOrder(order);
        }

        // Save the order (cascading will handle saving items)
        return orderRepository.save(order);
    }

    public Optional<Order> getOrderById(String orderId) {
        return orderRepository.findByOrderId(orderId);
    }

    public List<Order> getOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getOrdersByRestaurantId(String restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public Order updateOrderStatus(String orderId, OrderStatus newStatus) {
        return orderRepository.findByOrderId(orderId)
                .map(order -> {
                    order.setStatus(newStatus);
                    return orderRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
    }

    public Order assignDeliveryPartner(String orderId, String deliveryPartnerId) {
        return orderRepository.findByOrderId(orderId)
                .map(order -> {
                    order.setDeliveryPartner(deliveryPartnerId);
                    order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
                    return orderRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
    }

    public Order cancelOrder(String orderId) {
        return orderRepository.findByOrderId(orderId)
                .map(order -> {
                    order.setStatus(OrderStatus.CANCELLED);
                    return orderRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
    }
}
