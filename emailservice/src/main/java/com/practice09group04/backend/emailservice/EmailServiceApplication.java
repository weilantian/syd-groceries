package com.practice09group04.backend.emailservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

@PropertySource("classpath:application-email.properties")
@SpringBootApplication(scanBasePackages = {"com.practice09group04.backend.emailservice", "com.practice09group04.backend.shared"})
public class EmailServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmailServiceApplication.class, args);
    }
}