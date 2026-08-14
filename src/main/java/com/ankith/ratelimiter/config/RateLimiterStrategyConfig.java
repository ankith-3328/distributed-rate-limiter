package com.ankith.ratelimiter.config;

import com.ankith.ratelimiter.service.FixedWindowRateLimiter;
import com.ankith.ratelimiter.service.RateLimiter;
import com.ankith.ratelimiter.service.TokenBucketRateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@RequiredArgsConstructor
public class RateLimiterStrategyConfig {

    private final RateLimiterProperties properties;
    private final FixedWindowRateLimiter fixedWindowRateLimiter;
    private final TokenBucketRateLimiter tokenBucketRateLimiter;

    @Bean
    @Primary
    public RateLimiter activeRateLimiter() {
        return "token-bucket".equalsIgnoreCase(properties.getAlgorithm())
                ? tokenBucketRateLimiter
                : fixedWindowRateLimiter;
    }
}