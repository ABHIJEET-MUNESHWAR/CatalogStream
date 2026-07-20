package com.abhijeet.catalogstream.adapter.out.persistence.redis;

import com.abhijeet.catalogstream.application.port.out.ProductCache;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.github.benmanes.caffeine.cache.Cache;
import java.time.Duration;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Two-tier product cache: an in-process Caffeine L1 for microsecond reads, backed by a shared
 * Redis L2 so warm data survives instance restarts and is shared across the fleet. Redis is
 * treated as best-effort — any Redis failure is swallowed and the L1 tier keeps serving, so a
 * cache outage degrades latency, never availability.
 */
@Component
public class RedisProductCache implements ProductCache {

    private static final Logger log = LoggerFactory.getLogger(RedisProductCache.class);
    private static final String KEY_PREFIX = "cs:product:";
    private static final Duration TTL = Duration.ofSeconds(120);

    private final Cache<String, CanonicalProduct> l1;
    private final StringRedisTemplate redis;
    private final JsonMapper json;

    public RedisProductCache(Cache<String, CanonicalProduct> l1, StringRedisTemplate redis,
                             JsonMapper json) {
        this.l1 = l1;
        this.redis = redis;
        this.json = json;
    }

    @Override
    public Optional<CanonicalProduct> get(ProductId id) {
        CanonicalProduct local = l1.getIfPresent(id.value());
        if (local != null) {
            return Optional.of(local);
        }
        try {
            String payload = redis.opsForValue().get(key(id));
            if (payload == null) {
                return Optional.empty();
            }
            CanonicalProduct product = json.readValue(payload, CanonicalProduct.class);
            l1.put(id.value(), product);
            return Optional.of(product);
        } catch (RuntimeException ex) {
            log.warn("redis L2 read failed for {}, serving from L1 only: {}", id, ex.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void put(CanonicalProduct product) {
        l1.put(product.id().value(), product);
        try {
            redis.opsForValue().set(key(product.id()), json.writeValueAsString(product), TTL);
        } catch (RuntimeException ex) {
            log.warn("redis L2 write failed for {}: {}", product.id(), ex.getMessage());
        }
    }

    @Override
    public void evict(ProductId id) {
        l1.invalidate(id.value());
        try {
            redis.delete(key(id));
        } catch (RuntimeException ex) {
            log.warn("redis L2 evict failed for {}: {}", id, ex.getMessage());
        }
    }

    private static String key(ProductId id) {
        return KEY_PREFIX + id.value();
    }
}
