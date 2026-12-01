package org.example.shortener.repository;

import org.example.shortener.entity.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

    interface DayCount {
        String getDay();
        long getTotal();
    }

    interface LabelCount {
        String getLabel();
        long getTotal();
    }

    @Query(value = """
        SELECT CAST(CAST(clicked_at AS date) AS text) AS day, COUNT(*) AS total
        FROM click_events
        WHERE short_url_id = :id AND clicked_at >= :since
        GROUP BY CAST(clicked_at AS date)
        ORDER BY CAST(clicked_at AS date)
        """, nativeQuery = true)
    List<DayCount> clicksPerDay(@Param("id") Long id, @Param("since") LocalDateTime since);

    @Query("select coalesce(c.device,'Unknown') as label, count(c) as total from ClickEvent c where c.shortUrl.id=:id group by c.device")
    List<LabelCount> byDevice(@Param("id") Long id);

    @Query("select coalesce(c.browser,'Unknown') as label, count(c) as total from ClickEvent c where c.shortUrl.id=:id group by c.browser")
    List<LabelCount> byBrowser(@Param("id") Long id);

    @Query("select coalesce(c.referrer,'Direct') as label, count(c) as total from ClickEvent c where c.shortUrl.id=:id group by c.referrer order by count(c) desc")
    List<LabelCount> byReferrer(@Param("id") Long id);

    @Modifying
    @Query("delete from ClickEvent c where c.shortUrl.id = :id")
    void deleteAllByShortUrlId(@Param("id") Long id);

    @Modifying
    @Query("delete from ClickEvent c where c.shortUrl.id in :ids")
    int deleteByShortUrlIds(@Param("ids") Collection<Long> ids);
}
