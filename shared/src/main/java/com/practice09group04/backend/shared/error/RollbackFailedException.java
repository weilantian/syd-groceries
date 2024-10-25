package com.practice09group04.backend.shared.error;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(
        value = HttpStatus.NOT_FOUND,
        reason = "Can not find the specific order or its related data.")
public class RollbackFailedException extends RuntimeException {
}
