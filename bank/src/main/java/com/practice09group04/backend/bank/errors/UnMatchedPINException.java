package com.practice09group04.backend.bank.errors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(
        value = HttpStatus.PRECONDITION_FAILED,
        reason = "The payment pin is unmatched.")
public class UnMatchedPINException extends RuntimeException {
    @Override
    public String getMessage() {
        return "The payment pin is unmatched";
    }
}
