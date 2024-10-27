package com.practice09group04.backend.shop.restful.error;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(
        value = HttpStatus.PRECONDITION_FAILED,
        reason = "Can not cancel the order after the payment.")
public class CancelOrderAfterPaymentException extends RuntimeException {
    public CancelOrderAfterPaymentException() {}
}
