package com.practice09group04.backend.deliveryco.service;

import com.practice09group04.backend.deliveryco.model.DELIVERY_STATUS;
import com.practice09group04.backend.deliveryco.repository.DeliveryRepository;
import com.practice09group04.backend.shared.RabbitMqConfiguration;
import com.practice09group04.backend.shared.dto.DeliveryRequest;
import static com.practice09group04.backend.shared.EnumToStringConverter.convertToString;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;


@Service
public class DeliveryService {

    private DeliveryRepository deliveryRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    public DeliveryService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMqConfiguration.DELIVERY_REQUEST_QUEUE)
    public void handleDeliveryRequest(DeliveryRequest deliveryRequest) throws InterruptedException {

        deliveryRequest.setDeliveryStatus(DELIVERY_STATUS.CONFIRMED);
        deliveryRepository.save(deliveryRequest);

        // Confirm delivery request has been received
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_STATUS_QUEUE, "CONFIRMED:" +
                "delivery request received for order ID: " + deliveryRequest.getOrderId());

        deliverySimulation(deliveryRequest);
    }

    public void deliverySimulation(DeliveryRequest deliveryRequest) throws InterruptedException {

            // Simulate delivery stages with an interval of 5 seconds per stage
            boolean isLost = false;
            if(!shouldLost()){
                processStage(DELIVERY_STATUS.COLLECTED, deliveryRequest);
            } else {
                // update package status to lost
                isLost = true;
                deliveryRequest.setDeliveryStatus(DELIVERY_STATUS.LOST);
                sendLostNotification(deliveryRequest);
            }
            if(!isLost && !shouldLost()){
                processStage(DELIVERY_STATUS.DELIVERING, deliveryRequest);
            } else {
                // update package status to lost
                isLost = true;
                deliveryRequest.setDeliveryStatus(DELIVERY_STATUS.LOST);
                sendLostNotification(deliveryRequest);
            }
            if(!isLost && !shouldLost()){
                processStage(DELIVERY_STATUS.DELIVERED, deliveryRequest);
            } else {
                // update package status to lost
                deliveryRequest.setDeliveryStatus(DELIVERY_STATUS.LOST);
                sendLostNotification(deliveryRequest);
            }
        }


    private void processStage(DELIVERY_STATUS status, DeliveryRequest deliveryRequest) throws InterruptedException {

        // Wait for 5 seconds
        Thread.sleep(5000);

        // Update delivery status in the database
        deliveryRequest.setDeliveryStatus(status);
        deliveryRepository.save(deliveryRequest);

        // Prepare status update message to send back to store
        String statusUpdate = "Delivery for order ID: " + deliveryRequest.getOrderId() + "is " + convertToString(status);

        // Send update to shop
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_STATUS_QUEUE, statusUpdate);

        // Send notification to EmailService
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.EMAIL_NOTIFICATION_QUEUE, deliveryRequest.getOrderId()
                + ", " + deliveryRequest.getDeliveryStatus());
    }

    // simulate 5% chance of failure at each delivery stage
    private boolean shouldLost(){
        return random.nextDouble() < 0.05;
    }

    public void sendLostNotification(DeliveryRequest delivery){

        // Send package lost notification to store
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_LOST_QUEUE, "LOST NOTIFICATION - " +
                delivery.getOrderId() + "was lost.");

        // Send package lost notification to EmailService
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.EMAIL_NOTIFICATION_QUEUE, delivery);
    }
}
