package com.ankith.ratelimiter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Data;

@Data
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterProperties {

    private String algorithm = "fixed-window";
    private FixedWindow fixedWindow = new FixedWindow();
    private TokenBucket tokenBucket = new TokenBucket();

    @Data
    public static class FixedWindow {
        private int limit = 10;
        private int windowSeconds = 60;
    }

    @Data
    public static class TokenBucket {
        private int capacity = 50;
        private int refillTokens = 10;
        private int refillPeriodSeconds = 1;
    }
}