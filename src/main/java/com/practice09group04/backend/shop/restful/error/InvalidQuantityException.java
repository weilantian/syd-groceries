package com.practice09group04.backend.shop.restful.error;

public class InvalidQuantityException extends RuntimeException {
    public InvalidQuantityException() {
        super(
                "Invalid quantity provided"
        );
    }
}
