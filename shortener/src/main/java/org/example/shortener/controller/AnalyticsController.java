package org.example.shortener.controller;

import lombok.RequiredArgsConstructor;
import org.example.shortener.dto.AnalyticsResponse;
import org.example.shortener.dto.SummaryResponse;
import org.example.shortener.service.AnalyticsService;
import org.example.shortener.service.UrlService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/analytics") @RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analytics;
    private final UrlService urlService;

    @GetMapping("/summary")
    public SummaryResponse summary(Principal p) {
        return urlService.summary(p.getName());
    }

    @GetMapping("/{id}")
    public AnalyticsResponse get(@PathVariable Long id, Principal p) {
        return analytics.get(id, p.getName());
    }
}
