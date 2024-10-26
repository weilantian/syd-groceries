package com.practice09group04.backend.deliveryco.entity;

import com.practice09group04.backend.shared.model.DELIVERY_STATUS;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryRequest {

    @Id
    private long orderId;

    private String userEmail;
    private DELIVERY_STATUS status;
    private String deliveries;
}