package com.practice09group04.backend.shop.restful.dto;

public record RegisterRequestDto(
        String username,
        String password,
        String email
) {
}
