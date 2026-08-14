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
class FixedWindowRateLimiterTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RateLimiterProperties properties;

    private FixedWindowRateLimiter limiter;
    private String userId;

    @BeforeEach
    void setUp() {
        limiter = new FixedWindowRateLimiter(redisTemplate, properties);
        userId = "test-user-" + UUID.randomUUID();
        properties.getFixedWindow().setLimit(5);
        properties.getFixedWindow().setWindowSeconds(60);
    }

    @Test
    void shouldAllowRequestsBelowLimit() {
        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.allowRequest(userId), "request " + i + " should be allowed");
        }
    }

    @Test
    void shouldRejectWhenLimitExceeded() {
        for (int i = 0; i < 5; i++) {
            limiter.allowRequest(userId);
        }
        assertFalse(limiter.allowRequest(userId), "6th request should be rejected");
    }

    @Test
    void shouldTrackDifferentUsersIndependently() {
        for (int i = 0; i < 5; i++) {
            limiter.allowRequest(userId);
        }
        String otherUser = "test-user-" + UUID.randomUUID();
        assertTrue(limiter.allowRequest(otherUser), "a different user should have their own quota");
    }
}