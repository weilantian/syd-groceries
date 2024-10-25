package com.practice09group04.backend.shop.restful.error;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(
        value = HttpStatus.PRECONDITION_FAILED,
        reason = "Store has insufficient stocks to complete the order.")
public class InsufficientInventoryException extends RuntimeException {
    public InsufficientInventoryException() {}
}
