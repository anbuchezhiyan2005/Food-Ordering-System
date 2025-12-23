package com.foodordering.delivery.repository;

import com.foodordering.delivery.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByDeliveryId(String deliveryId);
    Optional<Delivery> findByOrderId(String orderId);
    List<Delivery> findByStatus(String status);
    List<Delivery> findByDeliveryPartner_Id(Long partnerId);
}
