package com.practice09group04.backend.bank.dto;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter

public class PaymentDto {
    private long invoiceId;
    private long account_number;
    private String redirect_url;
    private String pin;

    public PaymentDto(long invoiceId,String redirect_url) {
        this.invoiceId = invoiceId;
        this.redirect_url = redirect_url;
    }

}
