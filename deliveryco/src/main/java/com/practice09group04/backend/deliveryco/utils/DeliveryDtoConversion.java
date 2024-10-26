package com.practice09group04.backend.deliveryco.utils;

import com.practice09group04.backend.deliveryco.entity.DeliveryRequest;
import com.practice09group04.backend.shared.dto.DeliveryRequestDto;

public class DeliveryDtoConversion {

    public static DeliveryRequestDto convertToDeliveryRequestDto(DeliveryRequest deliveryRequest) {
        DeliveryRequestDto deliveryRequestDto = new DeliveryRequestDto();
        deliveryRequestDto.setOrderId(deliveryRequest.getOrderId());
        deliveryRequestDto.setUserEmail(deliveryRequest.getUserEmail());
        deliveryRequestDto.setStatus(deliveryRequest.getStatus());
        return deliveryRequestDto;
    }

    public static DeliveryRequest convertToDeliveryRequest(DeliveryRequestDto deliveryRequestDto) {
        DeliveryRequest deliveryRequest = new DeliveryRequest();
        deliveryRequest.setOrderId(deliveryRequestDto.getOrderId());
        deliveryRequest.setUserEmail(deliveryRequestDto.getUserEmail());
        deliveryRequest.setStatus(deliveryRequestDto.getStatus());
        return deliveryRequest;
    }
}