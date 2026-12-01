package org.example.shortener.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.shortener.dto.CreateUrlRequest;
import org.example.shortener.dto.UrlResponse;
import org.example.shortener.service.UrlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/urls") @RequiredArgsConstructor
public class UrlController {

    private final UrlService service;

    @PostMapping
    public UrlResponse create(@Valid @RequestBody CreateUrlRequest r, Principal p) {
        return service.create(r, p.getName());
    }

    @GetMapping
    public List<UrlResponse> list(Principal p) {
        return service.list(p.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal p) {
        service.delete(id, p.getName());
        return ResponseEntity.noContent().build();
    }
}
