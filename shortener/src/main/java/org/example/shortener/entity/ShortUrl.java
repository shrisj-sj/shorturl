package org.example.shortener.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "short_urls")
@Getter
@Setter
@NoArgsConstructor
public class ShortUrl {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false, length = 30)
    private String shortCode;
    @Column(nullable = false, length = 2048)
    private String originalUrl;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime expiresAt;      // null = never expires
    private boolean active = true;
    private long clickCount = 0;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User owner;
}
