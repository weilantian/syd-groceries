package com.practice09group04.backend.shop.restful;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;


@PropertySource("classpath:application-shop.properties")
@SpringBootApplication(scanBasePackages = {"com.practice09group04.backend.shop.restful","com.practice09group04.backend.shared"})
public class ShopRestfulApplication {

    public static void main(String[] args) {
        System.out.println("Shop Application");
        SpringApplication.run(ShopRestfulApplication.class, args);
    }

}
