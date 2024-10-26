package com.practice09group04.backend.emailservice.service;

import com.practice09group04.backend.shared.JsonParser;
import com.practice09group04.backend.shared.RabbitMqConfiguration;
import com.practice09group04.backend.shared.dto.DeliveryRequestDto;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import static com.practice09group04.backend.shared.EnumToStringConverter.convertToString;

@Service
public class EmailService {

    @RabbitListener(queues = RabbitMqConfiguration.EMAIL_NOTIFICATION_QUEUE)
    public void handleNotificationRequest(String deliveryRequestDtoJson) {

        DeliveryRequestDto deliveryRequestDto = JsonParser.mapToObject(deliveryRequestDtoJson, DeliveryRequestDto.class);
        String notification = String.format("Email sent to: %s - your parcel order #%s is %s.",
                deliveryRequestDto.getUserEmail(), deliveryRequestDto.getOrderId(),
                deliveryRequestDto.getStatus());

        System.out.println(notification);
    }
}
