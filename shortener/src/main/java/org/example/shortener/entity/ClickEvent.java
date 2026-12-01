package org.example.shortener.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "click_events", indexes = @Index(columnList = "short_url_id,clickedAt"))
@Getter
@Setter
@NoArgsConstructor
public class ClickEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ShortUrl shortUrl;
    private LocalDateTime clickedAt = LocalDateTime.now();
    private String ipAddress;
    @Column(length = 512) private String userAgent;
    @Column(length = 1024) private String referrer;
    private String device;
    private String browser;
}
