package org.example.shortener.dto;

import java.time.LocalDateTime;

public record UrlResponse(
        Long id,
        String shortCode,
        String shortUrl,
        String originalUrl,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        long clickCount,
        boolean active,
        boolean expired
) { }
