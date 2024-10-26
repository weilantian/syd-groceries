package com.practice09group04.backend.shop.restful.controller;

import com.practice09group04.backend.shop.restful.dto.AuthRequestDto;
import com.practice09group04.backend.shop.restful.dto.AuthenticationResponse;
import com.practice09group04.backend.shop.restful.dto.RegisterRequestDto;
import com.practice09group04.backend.shop.restful.dto.UserInfoDto;
import com.practice09group04.backend.shop.restful.entity.User;
import com.practice09group04.backend.shop.restful.service.AuthenticationService;
import com.practice09group04.backend.shop.restful.service.JWTService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController()
@RequestMapping("/auth")
public class AuthController {

    private final JWTService jwtService;
    private final AuthenticationService authenticationService;

    public AuthController(JWTService jwtService, AuthenticationService authenticationService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthenticationResponse> register(
            @RequestBody RegisterRequestDto registerRequestDto) {
        User registeredUser = authenticationService.signup(registerRequestDto);

        String token = jwtService.generateToken(registeredUser);

        return ResponseEntity.ok(new AuthenticationResponse(token));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(
            @RequestBody AuthRequestDto authRequestDto
    ) {
        User user = authenticationService.login(authRequestDto);
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new AuthenticationResponse(token));
    }

    @GetMapping("/info")
    public ResponseEntity<UserInfoDto> getCurrentUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String username = userDetails.getUsername();
        System.out.println(username);

        UserInfoDto info = new UserInfoDto(username);

        return ResponseEntity.ok(info);
    }

}
