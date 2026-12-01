package org.example.shortener.config;

import lombok.extern.slf4j.Slf4j;
import org.example.shortener.dto.CachedLink;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@Configuration
@EnableCaching
@Slf4j
public class CacheConfig implements CachingConfigurer {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory cf,
                                          @Value("${app.cache.link-ttl-minutes:10}") long ttlMinutes) {

//        ObjectMapper mapper = JsonMapper.builder()
//                .addModule(new JavaTimeModule())
//                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
//                .build();

        ObjectMapper mapper = JsonMapper.builder().build();

        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(ttlMinutes))
                .disableCachingNullValues()
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new JacksonJsonRedisSerializer<>(mapper, CachedLink.class)));

        return RedisCacheManager.builder(cf).cacheDefaults(config).build();
    }

    // If Redis is down, log and fall back to the database instead of failing the request
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override public void handleCacheGetError(RuntimeException e, Cache c, Object key) {
                log.warn("Cache GET failed ({}): {}", key, e.getMessage());
            }
            @Override public void handleCachePutError(RuntimeException e, Cache c, Object key, Object v) {
                log.warn("Cache PUT failed ({}): {}", key, e.getMessage());
            }
            @Override public void handleCacheEvictError(RuntimeException e, Cache c, Object key) {
                log.warn("Cache EVICT failed ({}): {}", key, e.getMessage());
            }
            @Override public void handleCacheClearError(RuntimeException e, Cache c) {
                log.warn("Cache CLEAR failed: {}", e.getMessage());
            }
        };
    }
}
