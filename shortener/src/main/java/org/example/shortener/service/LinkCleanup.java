package org.example.shortener.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.shortener.repository.ClickEventRepository;
import org.example.shortener.repository.ShortUrlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class LinkCleanup {

    private static final int BATCH_SIZE = 500;

    private final ShortUrlRepository urls;
    private final ClickEventRepository clicks;
    private final TransactionTemplate tx;

    @Value("${app.cleanup.retention-days:30}")
//    @Value("${app.cleanup.retention-days:1}")  // clean up after 1 day
    private int retentionDays;


    @Scheduled(cron = "${app.cleanup.deactivate-cron:0 */5 * * * *}") // every 5 mins
//    @Scheduled(cron = "${app.cleanup.deactivate-cron:*/10 * * * * *}") every 10 secs
    public void deactivateExpired() {
        Integer count = tx.execute(status -> urls.deactivateExpired(LocalDateTime.now()));
        if (count != null && count > 0) {
            log.info("Deactivated {} expired link(s)", count);
        }
    }


    @Scheduled(cron = "${app.cleanup.purge-cron:0 0 3 * * *}") // daily at 03:00
//    @Scheduled(cron = "${app.cleanup.purge-cron:*/10 * * * * *}") every 10 secs
    public void purgeOldExpired() {
        if (retentionDays <= 0) return;                       // purge disabled

        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        int purged = 0;

        while (true) {
            List<Long> ids = urls.findIdsExpiredBefore(cutoff, PageRequest.of(0, BATCH_SIZE));
            if (ids.isEmpty()) break;

            // each batch is its own short transaction: children first, then parents
            tx.executeWithoutResult(status -> {
                clicks.deleteByShortUrlIds(ids);
                urls.deleteByIdIn(ids);
            });
            purged += ids.size();
        }

        if (purged > 0) {
            log.info("Purged {} link(s) expired more than {} days ago", purged, retentionDays);
        }
    }
}
