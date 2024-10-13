package com.practice09group04.backend.emailservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

@PropertySource("classpath:application-bank.properties")
@SpringBootApplication(scanBasePackages = {"com.practice09group04.backend.bank","com.practice09group04.backend.shared"})
public class BankApplication {
    public static void main(String[] args) {
        System.out.println("Shop Application");
        SpringApplication.run(BankApplication.class, args);
    }
}
