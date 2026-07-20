package com.abhijeet.catalogstream.infrastructure.config;

import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the in-process L1 product cache (Caffeine). Bounded in size and TTL so it stays hot
 * without unbounded memory growth; the shared Redis L2 provides cross-instance consistency.
 */
@Configuration
public class CacheConfig {

    @Bean
    public Cache<String, CanonicalProduct> productL1Cache(
            @Value("${catalogstream.cache.l1-max-size:100000}") long maxSize,
            @Value("${catalogstream.cache.l1-ttl-seconds:60}") long ttlSeconds) {
        return Caffeine.newBuilder()
                .maximumSize(maxSize)
                .expireAfterWrite(Duration.ofSeconds(ttlSeconds))
                .recordStats()
                .build();
    }
}
