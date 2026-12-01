package org.example.shortener.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.shortener.dto.AuthResponse;
import org.example.shortener.dto.LoginRequest;
import org.example.shortener.dto.RegisterRequest;
import org.example.shortener.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {

    private final AuthService auth;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest r) {
        return auth.register(r);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r);
    }
}
