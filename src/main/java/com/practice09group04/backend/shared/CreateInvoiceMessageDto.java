package com.practice09group04.backend.shared;

import lombok.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateInvoiceMessageDto {
    private long toAccountId;
    private long orderId;
    private String memo;
    private double amount;

}
