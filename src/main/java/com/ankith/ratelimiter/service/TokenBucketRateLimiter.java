package com.ankith.ratelimiter.service;

import com.ankith.ratelimiter.config.RateLimiterProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class TokenBucketRateLimiter implements RateLimiter {

    private final StringRedisTemplate redisTemplate;
    private final RateLimiterProperties properties;

    private static final String KEY_PREFIX = "rate_limit:bucket:";
    private static final DefaultRedisScript<Long> SCRIPT = loadScript();

    private static DefaultRedisScript<Long> loadScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/token_bucket.lua"));
        script.setResultType(Long.class);
        return script;
    }

    @Override
    public boolean allowRequest(String userId) {
        String key = KEY_PREFIX + userId;
        var cfg = properties.getTokenBucket();
        long now = System.currentTimeMillis() / 1000;

        Long result = redisTemplate.execute(
                SCRIPT,
                Collections.singletonList(key),
                String.valueOf(cfg.getCapacity()),
                String.valueOf(cfg.getRefillTokens()),
                String.valueOf(cfg.getRefillPeriodSeconds()),
                String.valueOf(now)
        );

        return result != null && result == 1L;
    }
}