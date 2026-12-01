package org.example.shortener.service;

import lombok.RequiredArgsConstructor;
import org.example.shortener.dto.CachedLink;
import org.example.shortener.dto.CreateUrlRequest;
import org.example.shortener.dto.SummaryResponse;
import org.example.shortener.dto.UrlResponse;
import org.example.shortener.entity.ShortUrl;
import org.example.shortener.repository.ClickEventRepository;
import org.example.shortener.repository.ShortUrlRepository;
import org.example.shortener.repository.UserRepository;
import org.example.shortener.util.Base62;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
//public class UrlService {
//
//    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
//    private static final SecureRandom RANDOM = new SecureRandom();
//
//    private final ShortUrlRepository urls;
//    private final UserRepository users;
//    private final ClickEventRepository clickEvents;
//
//    private final LinkLookup linkLookup;
//
//    @Value("${app.base-url}")
//    private String baseUrl;
//
//    public UrlResponse create(CreateUrlRequest req, String email) {
//        if (req.expiresAt() != null && req.expiresAt().isBefore(LocalDateTime.now()))
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expiry must be in the future");
//
//        String code = (req.customAlias() != null && !req.customAlias().isBlank())
//                ? req.customAlias() : generateCode();
//        if (urls.existsByShortCode(code))
//            throw new ResponseStatusException(HttpStatus.CONFLICT, "Short code already taken");
//
//        ShortUrl s = new ShortUrl();
//        s.setShortCode(code);
//        s.setOriginalUrl(req.originalUrl());
//        s.setExpiresAt(req.expiresAt());
//        s.setOwner(users.findByEmail(email).orElseThrow());
//        return toDto(urls.save(s));
//    }
//
//    public List<UrlResponse> list(String email) {
//        return urls.findByOwnerEmailOrderByCreatedAtDesc(email).stream().map(this::toDto).toList();
//    }
//
//    @Transactional
//    public void delete(Long id, String email) {
//        ShortUrl url = urls.findByIdAndOwnerEmail(id, email)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
//        clickEvents.deleteAllByShortUrlId(url.getId());   // children first
//        urls.delete(url);
//        linkLookup.evict(url.getShortCode());  // a deleted link must stop redirecting immediately
//    }
//
////    public ShortUrl resolve(String code) {
////        ShortUrl s = urls.findByShortCode(code)
////                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found"));
////        if (!s.isActive() || (s.getExpiresAt() != null && s.getExpiresAt().isBefore(LocalDateTime.now())))
////            throw new ResponseStatusException(HttpStatus.GONE, "Link expired");
////        return s;
////    }
//
//    public CachedLink resolve(String code) {
//        CachedLink link = linkLookup.find(code);
//        if (link == null)
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found");
//
//        // checked on every request, even for cached entries
//        boolean expired = link.expiresAt() != null && link.expiresAt().isBefore(LocalDateTime.now());
//        if (!link.active() || expired)
//            throw new ResponseStatusException(HttpStatus.GONE, "Link expired");
//        return link;
//    }
//
//    public SummaryResponse summary(String email) {
//        return new SummaryResponse(urls.countByOwnerEmail(email), urls.totalClicks(email));
//    }
//
//    private String generateCode() {
//        String code;
//        do {
//            StringBuilder sb = new StringBuilder();
//            for (int i = 0; i < 7; i++) sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
//            code = sb.toString();
//        } while (urls.existsByShortCode(code));
//        return code;
//    }
//
//    private UrlResponse toDto(ShortUrl s) {
//        boolean expired = s.getExpiresAt() != null && s.getExpiresAt().isBefore(LocalDateTime.now());
//        return new UrlResponse(s.getId(), s.getShortCode(), baseUrl + "/r/" + s.getShortCode(),
//                s.getOriginalUrl(), s.getCreatedAt(), s.getExpiresAt(), s.getClickCount(), s.isActive(), expired);
//    }
//}


public class UrlService {

    private final ShortUrlRepository urls;
    private final UserRepository users;
    private final ClickEventRepository clickEvents;
    private final LinkLookup linkLookup;
    private final UniqueIdGenerator idGenerator;
    private final CodeScrambler codeScrambler;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlResponse create(CreateUrlRequest req, String email) {
        if (req.expiresAt() != null && req.expiresAt().isBefore(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expiry must be in the future");

        String code;
        if (req.customAlias() != null && !req.customAlias().isBlank()) {
            code = req.customAlias();
            if (urls.existsByShortCode(code))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Short code already taken");
        } else {
            code = nextFreeCode();
        }

        ShortUrl s = new ShortUrl();
        s.setShortCode(code);
        s.setOriginalUrl(req.originalUrl());
        s.setExpiresAt(req.expiresAt());
        s.setOwner(users.findByEmail(email).orElseThrow());
        return toDto(urls.save(s));
    }

    public List<UrlResponse> list(String email) {
        return urls.findByOwnerEmailOrderByCreatedAtDesc(email).stream().map(this::toDto).toList();
    }

    @Transactional
    public void delete(Long id, String email) {
        ShortUrl url = urls.findByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        clickEvents.deleteAllByShortUrlId(url.getId());   // children first (foreign key)
        urls.delete(url);
        linkLookup.evict(url.getShortCode());             // a deleted link must stop redirecting immediately
    }

    public CachedLink resolve(String code) {
        CachedLink link = linkLookup.find(code);
        if (link == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found");

        // checked on every request, even for cached entries
        boolean expired = link.expiresAt() != null && link.expiresAt().isBefore(LocalDateTime.now());
        if (!link.active() || expired)
            throw new ResponseStatusException(HttpStatus.GONE, "Link expired");
        return link;
    }

    public SummaryResponse summary(String email) {
        return new SummaryResponse(urls.countByOwnerEmail(email), urls.totalClicks(email));
    }

    // Generate a unique ID, scramble it with the secret key, then convert it to Base62
    private String nextFreeCode() {
        String code;
        do {
            long id = idGenerator.nextId();
            code = Base62.encode(codeScrambler.scramble(id), 7);
        } while (urls.existsByShortCode(code));   // skip any code already taken (custom alias, older link)
        return code;
    }

    private UrlResponse toDto(ShortUrl s) {
        boolean expired = s.getExpiresAt() != null && s.getExpiresAt().isBefore(LocalDateTime.now());
        return new UrlResponse(s.getId(), s.getShortCode(), baseUrl + "/r/" + s.getShortCode(),
                s.getOriginalUrl(), s.getCreatedAt(), s.getExpiresAt(), s.getClickCount(), s.isActive(), expired);
    }
}
