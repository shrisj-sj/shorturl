package org.example.shortener.repository;

import org.example.shortener.entity.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
    Optional<ShortUrl> findByShortCode(String code);
    boolean existsByShortCode(String code);
    List<ShortUrl> findByOwnerEmailOrderByCreatedAtDesc(String email);
    Optional<ShortUrl> findByIdAndOwnerEmail(Long id, String email);
    long countByOwnerEmail(String email);

    @Modifying
    @Query("update ShortUrl s set s.clickCount = s.clickCount + 1 where s.id = :id")
    void incrementClicks(@Param("id") Long id);

    @Query("select coalesce(sum(s.clickCount),0) from ShortUrl s where s.owner.email = :email")
    long totalClicks(@Param("email") String email);

    @Modifying
    @Query("update ShortUrl s set s.active = false where s.active = true and s.expiresAt is not null and s.expiresAt < :now")
    int deactivateExpired(@Param("now") LocalDateTime now);

    @Query("select s.id from ShortUrl s where s.expiresAt is not null and s.expiresAt < :cutoff")
    List<Long> findIdsExpiredBefore(@Param("cutoff") LocalDateTime cutoff, Pageable pageable);

    @Modifying
    @Query("delete from ShortUrl s where s.id in :ids")
    int deleteByIdIn(@Param("ids") Collection<Long> ids);
}
