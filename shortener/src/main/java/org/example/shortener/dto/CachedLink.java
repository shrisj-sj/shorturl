package org.example.shortener.dto;

import java.time.LocalDateTime;

public record CachedLink(
        Long id,
        String originalUrl,
        LocalDateTime expiresAt,
        boolean active
) { }
