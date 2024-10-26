package com.practice09group04.backend.shared.dto;


import jakarta.persistence.*;
import lombok.*;
import com.practice09group04.backend.shared.model.DELIVERY_STATUS;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryRequestDto {
    private long orderId;
    private String userEmail;
    private DELIVERY_STATUS status;
    private String deliveries;
}