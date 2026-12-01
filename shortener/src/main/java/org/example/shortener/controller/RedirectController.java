package org.example.shortener.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.shortener.dto.CachedLink;
import org.example.shortener.entity.ShortUrl;
import org.example.shortener.service.AnalyticsService;
import org.example.shortener.service.UrlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final UrlService urlService;
    private final AnalyticsService analytics;

//    @GetMapping("/r/{code}")
//    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest req) {
//        ShortUrl url = urlService.resolve(code);
//        analytics.record(url, req);
//        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url.getOriginalUrl())).build();
//    }

    @GetMapping("/r/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest req) {
        CachedLink link = urlService.resolve(code);
        analytics.record(link.id(), req);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(link.originalUrl())).build();
    }
}
