package com.practice09group04.backend.shared;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceCreateResponseDto {
    private String invoicePaymentURL;
    private boolean success;
}
