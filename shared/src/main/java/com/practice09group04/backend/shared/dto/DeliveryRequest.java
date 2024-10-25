package com.practice09group04.backend.shared.dto;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.practice09group04.backend.shared.model.DELIVERY_STATUS;

import java.io.Serializable;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryRequest implements Serializable {

    @Id
    private Long orderId;
    private String customerEmail;
    private String customerName;

    @Enumerated(EnumType.STRING)
    private DELIVERY_STATUS deliveryStatus;

    @OneToMany
    @JoinColumn
    private List<CollectionPoint> collectionPoints;
}