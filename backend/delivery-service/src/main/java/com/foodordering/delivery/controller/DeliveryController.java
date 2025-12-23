package com.foodordering.delivery.controller;

import com.foodordering.common.dto.ApiResponse;
import com.foodordering.delivery.model.Delivery;
import com.foodordering.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping
    public ResponseEntity<ApiResponse<Delivery>> createDelivery(@RequestBody Delivery delivery) {
        Delivery created = deliveryService.createDelivery(delivery);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Delivery created successfully"));
    }

    @GetMapping("/{deliveryId}")
    public ResponseEntity<ApiResponse<Delivery>> getDelivery(@PathVariable String deliveryId) {
        return deliveryService.getDeliveryById(deliveryId)
                .map(delivery -> ResponseEntity.ok(ApiResponse.success(delivery, "Delivery retrieved successfully")))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<Delivery>> getDeliveryByOrder(@PathVariable String orderId) {
        return deliveryService.getDeliveryByOrderId(orderId)
                .map(delivery -> ResponseEntity.ok(ApiResponse.success(delivery, "Delivery retrieved successfully")))
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{deliveryId}/assign-partner")
    public ResponseEntity<ApiResponse<Delivery>> assignDeliveryPartner(
            @PathVariable String deliveryId,
            @RequestParam String partnerId) {
        Delivery assigned = deliveryService.assignDeliveryPartner(deliveryId, partnerId);
        return ResponseEntity.ok(ApiResponse.success(assigned, "Delivery partner assigned successfully"));
    }

    @PatchMapping("/{deliveryId}/status")
    public ResponseEntity<ApiResponse<Delivery>> updateDeliveryStatus(
            @PathVariable String deliveryId,
            @RequestParam String status) {
        Delivery updated = deliveryService.updateDeliveryStatus(deliveryId, status);
        return ResponseEntity.ok(ApiResponse.success(updated, "Delivery status updated successfully"));
    }

    @PostMapping("/{deliveryId}/simulate-update")
    public ResponseEntity<ApiResponse<Delivery>> simulateDeliveryUpdate(@PathVariable String deliveryId) {
        Delivery updated = deliveryService.simulateDeliveryUpdate(deliveryId);
        return ResponseEntity.ok(ApiResponse.success(updated, "Delivery update simulated successfully"));
    }
}
