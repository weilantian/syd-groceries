package com.practice09group04.backend.emailservice.service;

import com.practice09group04.backend.shared.RabbitMqConfiguration;
import com.practice09group04.backend.shared.dto.DeliveryRequest;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import static com.practice09group04.backend.shared.EnumToStringConverter.convertToString;

@Service
public class EmailService {

    @RabbitListener(queues = RabbitMqConfiguration.EMAIL_NOTIFICATION_QUEUE)
    public void handleNotificationRequest(DeliveryRequest deliveryRequest) {

        // formatting email notification to send to customer
        String notification = String.format("Email sent to: %s - Dear %s, your parcel order #%s is %s.",
                deliveryRequest.getCustomerEmail(), deliveryRequest.getCustomerName(), deliveryRequest.getOrderId(),
                convertToString(deliveryRequest.getDeliveryStatus()));

        System.out.println(notification);
    }
}
