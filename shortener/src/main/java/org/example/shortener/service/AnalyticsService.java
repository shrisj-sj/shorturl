package org.example.shortener.service;


import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.shortener.dto.AnalyticsResponse;
import org.example.shortener.dto.ClickData;
import org.example.shortener.entity.ClickEvent;
import org.example.shortener.entity.ShortUrl;
import org.example.shortener.repository.ClickEventRepository;
import org.example.shortener.repository.ShortUrlRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ClickEventRepository clicks;
    private final ShortUrlRepository urls;

    private final ClickRecorder recorder;

    public void record(Long urlId, HttpServletRequest req) {
        String ua = Optional.ofNullable(req.getHeader("User-Agent")).orElse("");
        ClickData data = new ClickData(
                urlId,                                   // was url.getId()
                LocalDateTime.now(),
                clientIp(req),
                ua.length() > 500 ? ua.substring(0, 500) : ua,
                req.getHeader("Referer"),
                detectDevice(ua),
                detectBrowser(ua));
        recorder.save(data);
    }

//    // Runs on the request thread: only copies data, no DB work
//    public void record(ShortUrl url, HttpServletRequest req) {
//        String ua = Optional.ofNullable(req.getHeader("User-Agent")).orElse("");
//        ClickData data = new ClickData(
//                url.getId(),
//                LocalDateTime.now(),
//                clientIp(req),
//                ua.length() > 500 ? ua.substring(0, 500) : ua,
//                req.getHeader("Referer"),
//                detectDevice(ua),
//                detectBrowser(ua));
//        recorder.save(data);                       // returns immediately; runs on "click-" thread
//    }

//    @Transactional
//    public void record(ShortUrl url, HttpServletRequest req) {
//        String ua = Optional.ofNullable(req.getHeader("User-Agent")).orElse("");
//        ClickEvent e = new ClickEvent();
//        e.setShortUrl(url);
//        e.setIpAddress(clientIp(req));
//        e.setUserAgent(ua.length() > 500 ? ua.substring(0, 500) : ua);
//        e.setReferrer(req.getHeader("Referer"));
//        e.setDevice(detectDevice(ua));
//        e.setBrowser(detectBrowser(ua));
//        clicks.save(e);
//        urls.incrementClicks(url.getId());
//    }

    public AnalyticsResponse get(Long urlId, String email) {
        ShortUrl s = urls.findByIdAndOwnerEmail(urlId, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new AnalyticsResponse(s.getClickCount(),
                clicks.clicksPerDay(urlId, LocalDateTime.now().minusDays(30)),
                clicks.byDevice(urlId), clicks.byBrowser(urlId), clicks.byReferrer(urlId));
    }

    private String clientIp(HttpServletRequest r) {
        String xff = r.getHeader("X-Forwarded-For");
        return (xff != null && !xff.isBlank()) ? xff.split(",")[0].trim() : r.getRemoteAddr();
    }

    private String detectDevice(String ua) {
        String u = ua.toLowerCase();
        if (u.contains("ipad") || u.contains("tablet")) return "Tablet";
        if (u.contains("mobi") || u.contains("android") || u.contains("iphone")) return "Mobile";
        return "Desktop";
    }

    private String detectBrowser(String ua) {
        if (ua.contains("Edg/")) return "Edge";
        if (ua.contains("OPR/") || ua.contains("Opera")) return "Opera";
        if (ua.contains("Chrome/")) return "Chrome";
        if (ua.contains("Firefox/")) return "Firefox";
        if (ua.contains("Safari/")) return "Safari";
        return "Other";
    }
}
