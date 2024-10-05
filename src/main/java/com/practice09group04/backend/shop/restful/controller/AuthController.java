package com.practice09group04.backend.shop.restful.controller;

import com.practice09group04.backend.shop.restful.service.AuthenticationService;
import com.practice09group04.backend.shop.restful.service.JWTService;
import org.apache.coyote.Response;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/auth")
public class AuthController {

    private final JWTService jwtService;
    private final AuthenticationService authenticationService;

    public AuthController(JWTService jwtService, AuthenticationService authenticationService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
    }




}
