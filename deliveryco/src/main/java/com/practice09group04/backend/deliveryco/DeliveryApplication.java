package com.practice09group04.backend.deliveryco;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.PropertySource;

@PropertySource("classpath:application-delivery.properties")
@SpringBootApplication(scanBasePackages = {"com.practice09group04.backend.deliveryco","com.practice09group04.backend.shared"})
@EntityScan("com.practice09group04.backend.deliveryco")
public class DeliveryApplication {
    public static void main(String[] args) {
        SpringApplication.run(DeliveryApplication.class, args);
    }
}
