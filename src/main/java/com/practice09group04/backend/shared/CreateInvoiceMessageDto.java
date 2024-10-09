package com.practice09group04.backend.shared;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateInvoiceMessageDto {
    private long toAccountId;
    private long orderId;
    private String memo;
    private double amount;

}
