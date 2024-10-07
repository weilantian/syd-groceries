package com.practice09group04.backend.bank.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PaymentDto {
    private long transactionId;
    private int account_number;
    private int pin;

    public PaymentDto(long transactionId) {
        this.transactionId = transactionId;
    }
}
