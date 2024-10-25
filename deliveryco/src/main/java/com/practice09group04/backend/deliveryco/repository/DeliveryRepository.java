package com.practice09group04.backend.deliveryco.repository;

import com.practice09group04.backend.shared.dto.DeliveryRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<DeliveryRequest, Long> {
}
