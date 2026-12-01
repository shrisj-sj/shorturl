package org.example.shortener.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.shortener.dto.CachedLink;
import org.example.shortener.repository.ShortUrlRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkLookup {

    private final ShortUrlRepository urls;

    @Cacheable(cacheNames = "links", key = "#code", unless = "#result == null")
    public CachedLink find(String code) {

//      to verify that cache works, like it only loads once from database it then prints this only once
//      log.info("Cache MISS for {} - loading from database", code);

        return urls.findByShortCode(code)
                .map(s -> new CachedLink(s.getId(), s.getOriginalUrl(), s.getExpiresAt(), s.isActive()))
                .orElse(null);
    }

    @CacheEvict(cacheNames = "links", key = "#code")
    public void evict(String code) {}
}
