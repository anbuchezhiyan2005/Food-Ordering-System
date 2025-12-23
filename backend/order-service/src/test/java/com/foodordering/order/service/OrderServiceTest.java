package com.foodordering.order.service;

import com.foodordering.order.enums.OrderStatus;
import com.foodordering.order.model.Order;
import com.foodordering.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateOrder() {
        // Arrange
        Order order = Order.builder()
                .userId("USER_001")
                .restaurantId("REST_xxxxx")
                .totalAmount(500.0)
                .deliveryAddress("456 Oak Avenue")
                .status(OrderStatus.CREATED) // Ensure status is set during test setup
                .build();

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setOrderId("ORD_12345");
            return savedOrder;
        });

        // Act
        Order createdOrder = orderService.createOrder(order);

        // Assert
        assertNotNull(createdOrder);
        assertEquals("USER_001", createdOrder.getUserId());
        assertEquals("REST_xxxxx", createdOrder.getRestaurantId());
        assertEquals(500.0, createdOrder.getTotalAmount());
        assertEquals("456 Oak Avenue", createdOrder.getDeliveryAddress());
        assertEquals(OrderStatus.CREATED, createdOrder.getStatus());
        assertNotNull(createdOrder.getOrderId());
    }
}