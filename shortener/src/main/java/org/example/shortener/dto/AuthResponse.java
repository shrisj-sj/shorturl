package org.example.shortener.dto;

public record AuthResponse(
        String token,
        String name,
        String email
) { }
