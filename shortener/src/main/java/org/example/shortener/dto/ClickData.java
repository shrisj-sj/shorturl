package org.example.shortener.dto;

import java.time.LocalDateTime;

public record ClickData(
        Long urlId,
        LocalDateTime clickedAt,
        String ipAddress,
        String userAgent,
        String referrer,
        String device,
        String browser
) { }
