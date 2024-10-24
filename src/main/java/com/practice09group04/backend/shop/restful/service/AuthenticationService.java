package com.practice09group04.backend.shop.restful.service;


import com.practice09group04.backend.shop.restful.dto.AuthRequestDto;
import com.practice09group04.backend.shop.restful.dto.RegisterRequestDto;
import com.practice09group04.backend.shop.restful.entity.User;
import com.practice09group04.backend.shop.restful.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;


    public AuthenticationService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    public User signup(RegisterRequestDto dto) {

        User user = User.builder()
                .username(dto.username())
                .email(dto.email())
                .password(passwordEncoder.encode(dto.password())).build();
        return userRepository.save(user);

    }

    public User login(AuthRequestDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.username(),
                        dto.password()
                )
        );

        return userRepository.findByUsername(dto.username())
                .orElseThrow();
    }
}
