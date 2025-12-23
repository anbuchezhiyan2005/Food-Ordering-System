package com.foodordering.delivery.repository;

import com.foodordering.delivery.model.DeliveryPartner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    Optional<DeliveryPartner> findByPartnerId(String partnerId);
    List<DeliveryPartner> findByIsAvailableTrue();
    List<DeliveryPartner> findByIsActiveTrue();
}
