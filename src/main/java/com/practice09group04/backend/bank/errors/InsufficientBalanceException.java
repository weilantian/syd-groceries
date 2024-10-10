package com.practice09group04.backend.bank.errors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(
        value = HttpStatus.PRECONDITION_FAILED,
        reason = "Account has insufficient balance to perform the transaction.")
public class InsufficientBalanceException extends RuntimeException {
    @Override
    public String getMessage() {
        return "Account has insufficient balance to perform the transaction.";
    }
}
