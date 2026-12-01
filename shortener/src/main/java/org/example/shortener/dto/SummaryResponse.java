package org.example.shortener.dto;

public record SummaryResponse(
        long totalLinks,
        long totalClicks
) { }
