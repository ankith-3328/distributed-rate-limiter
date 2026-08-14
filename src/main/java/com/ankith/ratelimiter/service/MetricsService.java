package com.ankith.ratelimiter.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
public class MetricsService {
    private final AtomicLong allowed = new AtomicLong();
    private final AtomicLong rejected = new AtomicLong();

    public void recordAllowed() { allowed.incrementAndGet(); }
    public void recordRejected() { rejected.incrementAndGet(); }

    public long getAllowed() { return allowed.get(); }
    public long getRejected() { return rejected.get(); }
}