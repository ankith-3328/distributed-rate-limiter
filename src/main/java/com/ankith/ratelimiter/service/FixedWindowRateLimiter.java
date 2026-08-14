package com.ankith.ratelimiter.service;

import com.ankith.ratelimiter.config.RateLimiterProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class FixedWindowRateLimiter implements RateLimiter {

    private final StringRedisTemplate redisTemplate;
    private final RateLimiterProperties properties;

    private static final String KEY_PREFIX = "rate_limit:fixed:";

    @Override
    public boolean allowRequest(String userId) {
        String key = KEY_PREFIX + userId;
        int limit = properties.getFixedWindow().getLimit();
        int windowSeconds = properties.getFixedWindow().getWindowSeconds();

        // INCR is atomic in Redis - no race condition even with concurrent requests
        Long count = redisTemplate.opsForValue().increment(key);

        if (count != null && count == 1L) {
            // first request in this window -> start the TTL clock
            redisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
        }

        return count != null && count <= limit;
    }
}