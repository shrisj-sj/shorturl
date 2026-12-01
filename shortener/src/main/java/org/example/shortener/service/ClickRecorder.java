package org.example.shortener.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.shortener.dto.ClickData;
import org.example.shortener.entity.ClickEvent;
import org.example.shortener.repository.ClickEventRepository;
import org.example.shortener.repository.ShortUrlRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClickRecorder {

    private final ClickEventRepository clicks;
    private final ShortUrlRepository urls;

    @Async("clickExecutor")
    @Transactional
    public void save(ClickData d) {
        try {
            ClickEvent e = new ClickEvent();
            e.setShortUrl(urls.getReferenceById(d.urlId()));
            e.setClickedAt(d.clickedAt());
            e.setIpAddress(d.ipAddress());
            e.setUserAgent(d.userAgent());
            e.setReferrer(d.referrer());
            e.setDevice(d.device());
            e.setBrowser(d.browser());
            clicks.save(e);
            urls.incrementClicks(d.urlId());
            log.debug("Recorded click for url {}", d.urlId());
        } catch (Exception ex) {
            // Never let analytics failures surface anywhere; the user is already redirected.
            // (e.g. the link was deleted between the redirect and this write)
            log.warn("Could not record click for url {}: {}", d.urlId(), ex.getMessage());
        }
    }
}
