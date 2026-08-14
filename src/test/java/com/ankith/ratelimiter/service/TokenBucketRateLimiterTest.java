package com.ankith.ratelimiter.service;

import com.ankith.ratelimiter.config.RateLimiterProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TokenBucketRateLimiterTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RateLimiterProperties properties;

    private TokenBucketRateLimiter limiter;
    private String userId;

    @BeforeEach
    void setUp() {
        limiter = new TokenBucketRateLimiter(redisTemplate, properties);
        userId = "test-user-" + UUID.randomUUID();
        properties.getTokenBucket().setCapacity(3);
        properties.getTokenBucket().setRefillTokens(1);
        properties.getTokenBucket().setRefillPeriodSeconds(1);
    }

    @Test
    void shouldAllowRequestsUpToCapacity() {
        assertTrue(limiter.allowRequest(userId));
        assertTrue(limiter.allowRequest(userId));
        assertTrue(limiter.allowRequest(userId));
    }

    @Test
    void shouldRejectWhenBucketEmpty() {
        for (int i = 0; i < 3; i++) {
            limiter.allowRequest(userId);
        }
        assertFalse(limiter.allowRequest(userId), "bucket should be empty on the 4th call");
    }

    @Test
    void shouldRefillTokensOverTime() throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            limiter.allowRequest(userId);
        }
        assertFalse(limiter.allowRequest(userId));

        Thread.sleep(1200); // wait for one refill period (1s configured above)

        assertTrue(limiter.allowRequest(userId), "should have refilled at least 1 token");
    }
}