package org.example.shortener.service;

import lombok.RequiredArgsConstructor;
import org.example.shortener.dto.AuthResponse;
import org.example.shortener.dto.LoginRequest;
import org.example.shortener.dto.RegisterRequest;
import org.example.shortener.entity.User;
import org.example.shortener.repository.UserRepository;
import org.example.shortener.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public AuthResponse register(RegisterRequest r) {
        if (users.existsByEmail(r.email().toLowerCase()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User u = new User();
        u.setName(r.name());
        u.setEmail(r.email().toLowerCase());
        u.setPassword(encoder.encode(r.password()));
        users.save(u);
        return new AuthResponse(jwt.generate(u.getEmail()), u.getName(), u.getEmail());
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().toLowerCase())
                .filter(x -> encoder.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return new AuthResponse(jwt.generate(u.getEmail()), u.getName(), u.getEmail());
    }
}
