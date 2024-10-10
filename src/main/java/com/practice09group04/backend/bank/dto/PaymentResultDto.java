package com.practice09group04.backend.bank.dto;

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
}
