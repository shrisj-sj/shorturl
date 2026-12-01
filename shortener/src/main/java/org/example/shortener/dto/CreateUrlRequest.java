package org.example.shortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public record CreateUrlRequest(

        @NotBlank
        @Pattern(regexp = "^https?://.+", message = "URL must start with http:// or https://")
        String originalUrl,

        LocalDateTime expiresAt,

        @Pattern(regexp = "^[a-zA-Z0-9_-]{3,30}$", message = "Alias: 3-30 letters, digits, - or _")
        String customAlias
) { }
