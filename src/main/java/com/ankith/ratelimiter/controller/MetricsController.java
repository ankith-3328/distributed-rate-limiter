package com.ankith.ratelimiter.controller;

import com.ankith.ratelimiter.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsService metricsService;

    @GetMapping("/metrics")
    public Map<String, Long> metrics() {
        return Map.of(
                "allowed", metricsService.getAllowed(),
                "rejected", metricsService.getRejected()
        );
    }
}