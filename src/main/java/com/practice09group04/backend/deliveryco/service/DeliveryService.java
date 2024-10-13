package com.practice09group04.backend.deliveryco.service;

import com.practice09group04.backend.shared.RabbitMqConfiguration;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class DeliveryService {

    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    public DeliveryService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMqConfiguration.DELIVERY_REQUEST_QUEUE)
    public void handleDeliveryRequest(String deliveryRequest) throws InterruptedException {

        // TODO: process deliveryRequest
        String orderID = "";

        // Confirm delivery request has been received
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_STATUS_QUEUE, "CONFIRMED:" +
                "delivery request received for order ID: ");

        // Simulate delivery stages with an interval of 5 seconds per stage
        String stage = "PICKED-UP";
        processStage(stage, deliveryRequest);

        boolean isLost = false;
        if(!shouldLost()){
            stage = "EN-ROUTE TO DEPOT";
            processStage(stage, deliveryRequest);
        } else {
            // update package status to lost
            isLost = true;
            sendLostNotification(orderID, stage);
        }
        if(!isLost && !shouldLost()){
            stage = "EN-ROUTE TO CUSTOMER";
            processStage(stage, deliveryRequest);
        } else {
            // update package status to lost
            isLost = true;
            sendLostNotification(orderID, stage);
        }
    }

    private void processStage(String stage, String deliveryRequest) throws InterruptedException {
        Thread.sleep(5000);
        String statusUpdate = "Delivery for order ID: " + "-" + stage;

        // Send update to shop
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_STATUS_QUEUE, statusUpdate);

        // Send notification to EmailService
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.EMAIL_NOTIFICATION_QUEUE, statusUpdate);
    }

    // simulate 5% chance of failure at each delivery stage
    private boolean shouldLost(){
        return random.nextDouble() < 0.05;
    }

    public void sendLostNotification(String OrderID, String stage){
        // Send package lost notification to store
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_LOST_QUEUE, "LOST NOTIFICATION: " +
                OrderID + "was lost during " + stage);

        // Send package lost notification to EmailService
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.EMAIL_NOTIFICATION_QUEUE, "LOST NOTIFICATION: " +
                OrderID + "was lost during " + stage);
    }


}
