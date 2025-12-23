package com.foodordering.delivery.service;

import com.foodordering.common.utils.IdGenerator;
import com.foodordering.delivery.model.Delivery;
import com.foodordering.delivery.model.DeliveryPartner;
import com.foodordering.delivery.repository.DeliveryRepository;
import com.foodordering.delivery.repository.DeliveryPartnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;

    public Delivery createDelivery(Delivery delivery) {
        delivery.setDeliveryId(IdGenerator.generateDeliveryId());
        delivery.setStatus("PENDING");
        delivery.setOtp(generateOTP());
        return deliveryRepository.save(delivery);
    }

    public Delivery assignDeliveryPartner(String deliveryId, String partnerId) {
        Delivery delivery = deliveryRepository.findByDeliveryId(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));

        DeliveryPartner partner = deliveryPartnerRepository.findByPartnerId(partnerId)
                .orElseThrow(() -> new RuntimeException("Delivery partner not found"));

        if (!partner.getIsAvailable()) {
            throw new RuntimeException("Delivery partner is not available");
        }

        delivery.setDeliveryPartner(partner);
        delivery.setStatus("PICKED_UP");
        delivery.setPickupTime(LocalDateTime.now());
        delivery.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(45));

        partner.setIsAvailable(false);
        deliveryPartnerRepository.save(partner);

        return deliveryRepository.save(delivery);
    }

    public Optional<Delivery> getDeliveryById(String deliveryId) {
        return deliveryRepository.findByDeliveryId(deliveryId);
    }

    public Optional<Delivery> getDeliveryByOrderId(String orderId) {
        return deliveryRepository.findByOrderId(orderId);
    }

    public List<Delivery> getDeliveriesByStatus(String status) {
        return deliveryRepository.findByStatus(status);
    }

    public Delivery updateDeliveryStatus(String deliveryId, String newStatus) {
        return deliveryRepository.findByDeliveryId(deliveryId)
                .map(delivery -> {
                    delivery.setStatus(newStatus);
                    if ("DELIVERED".equals(newStatus)) {
                        delivery.setActualDeliveryTime(LocalDateTime.now());
                        if (delivery.getDeliveryPartner() != null) {
                            DeliveryPartner partner = delivery.getDeliveryPartner();
                            partner.setIsAvailable(true);
                            deliveryPartnerRepository.save(partner);
                        }
                    }
                    return deliveryRepository.save(delivery);
                })
                .orElseThrow(() -> new RuntimeException("Delivery not found"));
    }

    // Mock tracking: simulate live updates
    public Delivery simulateDeliveryUpdate(String deliveryId) {
        return deliveryRepository.findByDeliveryId(deliveryId)
                .map(delivery -> {
                    if ("PICKED_UP".equals(delivery.getStatus())) {
                        delivery.setStatus("IN_TRANSIT");
                        delivery.setCurrentLocation("On the way to delivery address");
                    } else if ("IN_TRANSIT".equals(delivery.getStatus())) {
                        delivery.setStatus("DELIVERED");
                        delivery.setActualDeliveryTime(LocalDateTime.now());
                        delivery.setCurrentLocation(delivery.getDeliveryAddress());
                        if (delivery.getDeliveryPartner() != null) {
                            DeliveryPartner partner = delivery.getDeliveryPartner();
                            partner.setIsAvailable(true);
                            deliveryPartnerRepository.save(partner);
                        }
                    }
                    return deliveryRepository.save(delivery);
                })
                .orElseThrow(() -> new RuntimeException("Delivery not found"));
    }

    private String generateOTP() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(999999));
    }
}
