package com.ankith.ratelimiter.controller;

import com.ankith.ratelimiter.exception.RateLimitExceededException;
import com.ankith.ratelimiter.service.MetricsService;
import com.ankith.ratelimiter.service.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class DemoController {

    private final RateLimiter rateLimiter;
    private final MetricsService metricsService;

    @GetMapping("/api/test")
    public Map<String, String> test(@RequestHeader("X-User-Id") String userId) {
        boolean allowed = rateLimiter.allowRequest(userId);

        if (!allowed) {
            metricsService.recordRejected();
            throw new RateLimitExceededException(
                    "Rate limit exceeded for user: " + userId);
        }

        metricsService.recordAllowed();
        return Map.of("status", "Request allowed", "user", userId);
    }
}