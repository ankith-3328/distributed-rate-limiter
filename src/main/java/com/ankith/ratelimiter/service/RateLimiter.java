package com.ankith.ratelimiter.service;

public interface RateLimiter {
    boolean allowRequest(String userId);
}