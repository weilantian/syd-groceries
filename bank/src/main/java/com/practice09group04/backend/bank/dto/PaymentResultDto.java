package com.practice09group04.backend.bank.dto;

import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@NoArgsConstructor
public class PaymentResultDto {
    boolean success = false;
    String message = "";

    public PaymentResultDto(INVOICE_STATUS status) {
        switch (status) {
            case CANCELLED:
                success = false;
                message = "This payment has been cancelled.";
                break;
            case PAID:
                success = true;
                message = "The payment has been received";
        }
    }
}
