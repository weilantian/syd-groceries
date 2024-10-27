package com.practice09group04.backend.deliveryco.service;

import com.practice09group04.backend.deliveryco.entity.DeliveryRequest;
import com.practice09group04.backend.shared.JsonParser;
import com.practice09group04.backend.shared.model.DELIVERY_STATUS;
import com.practice09group04.backend.deliveryco.repository.DeliveryRepository;
import com.practice09group04.backend.shared.RabbitMqConfiguration;
import com.practice09group04.backend.shared.dto.DeliveryRequestDto;

import static com.practice09group04.backend.deliveryco.utils.DeliveryDtoConversion.convertToDeliveryRequestDto;
import static com.practice09group04.backend.shared.EnumToStringConverter.convertToString;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;


@Service
public class DeliveryService {

    @Value("${delivery.lost-rate}")
    private double lostRate;

    private final DeliveryRepository deliveryRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    public DeliveryService(RabbitTemplate rabbitTemplate, DeliveryRepository deliveryRepository) {
        this.rabbitTemplate = rabbitTemplate;
        this.deliveryRepository = deliveryRepository;
    }

    @RabbitListener(queues = RabbitMqConfiguration.DELIVERY_REQUEST_QUEUE)
    public void handleDeliveryRequest(String deliveryRequestDtoJson) throws InterruptedException {
        // Convert queue message to delivery request
        DeliveryRequestDto deliveryRequestDto = JsonParser.mapToObject(deliveryRequestDtoJson, DeliveryRequestDto.class);
        DeliveryRequest deliveryRequest = new DeliveryRequest();
        deliveryRequest.setUserEmail(deliveryRequestDto.getUserEmail());
        deliveryRequest.setStatus(DELIVERY_STATUS.CONFIRMED);
        deliveryRequest.setOrderId(deliveryRequestDto.getOrderId());

        deliveryRequest.setDeliveries(deliveryRequestDto.getDeliveries());

        // Save delivery request to database
        deliveryRepository.save(deliveryRequest);

        // Confirm delivery request has been received
        DeliveryRequestDto deliveryDto = convertToDeliveryRequestDto(deliveryRequest);
        String deliveryJson = JsonParser.mapToJson(deliveryDto);
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_EXCHANGE, "delivery-status", deliveryJson);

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
            deliveryRequest.setStatus(DELIVERY_STATUS.LOST);
            deliveryRepository.save(deliveryRequest);
            sendLostNotification(deliveryRequest);
        }
        if(!isLost && !shouldLost()){
            processStage(DELIVERY_STATUS.DELIVERING, deliveryRequest);
        } else {
            // update package status to lost
            isLost = true;
            deliveryRequest.setStatus(DELIVERY_STATUS.LOST);
            deliveryRepository.save(deliveryRequest);
            sendLostNotification(deliveryRequest);
        }
        if(!isLost && !shouldLost()){
            processStage(DELIVERY_STATUS.DELIVERED, deliveryRequest);
        } else {
            // update package status to lost
            deliveryRequest.setStatus(DELIVERY_STATUS.LOST);
            deliveryRepository.save(deliveryRequest);
            sendLostNotification(deliveryRequest);
        }
        }


    private void processStage(DELIVERY_STATUS status, DeliveryRequest deliveryRequest) throws InterruptedException {


        // Wait for 5 seconds
        Thread.sleep(5000);

        // Update delivery status in the database
        deliveryRequest.setStatus(status);
        deliveryRepository.save(deliveryRequest);

        // Send update to shop
        DeliveryRequestDto deliveryRequestDto = convertToDeliveryRequestDto(deliveryRequest);
        String deliveryJson = JsonParser.mapToJson(deliveryRequestDto);
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_EXCHANGE, "delivery-status", deliveryJson);

        // Send notification to EmailService
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_EXCHANGE, "email-notification",deliveryJson);
    }

    // simulate 5% chance of failure at each delivery stage
    private boolean shouldLost(){
        System.out.println("The lost rate has been configured to" + lostRate);
        return random.nextDouble() < lostRate;
    }

    public void sendLostNotification(DeliveryRequest delivery){

        // Send package lost notification to store
        DeliveryRequestDto deliveryRequestDto = convertToDeliveryRequestDto(delivery);
        String deliveryJson = JsonParser.mapToJson(deliveryRequestDto);
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_EXCHANGE, "delivery-lost", deliveryJson);

        // Send package lost notification to EmailService
        rabbitTemplate.convertAndSend(RabbitMqConfiguration.DELIVERY_EXCHANGE, "email-notification", deliveryJson);
    }
}
