package com.job.api_gateway.filters;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRateLimiter {
    private final int replenishRatePerSecond;
    private final int burstCapacity;
    private final ConcurrentHashMap<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    public InMemoryRateLimiter(int replenishRatePerSecond, int burstCapacity) {
        this.replenishRatePerSecond = Math.max(1, replenishRatePerSecond);
        this.burstCapacity = Math.max(1, burstCapacity);
    }

    public boolean isAllowed(String key) {
        TokenBucket b = buckets.computeIfAbsent(key, k -> new TokenBucket(burstCapacity, Instant.now().getEpochSecond()));
        synchronized (b) {
            long now = Instant.now().getEpochSecond();
            long elapsed = now - b.lastRefillSecond;
            if (elapsed > 0) {
                long add = elapsed * replenishRatePerSecond;
                b.tokens = (int)Math.min(burstCapacity, b.tokens + add);
                b.lastRefillSecond = now;
            }
            if (b.tokens > 0) {
                b.tokens--;
                return true;
            }
            return false;
        }
    }

    static class TokenBucket {
        int tokens;
        long lastRefillSecond;
        TokenBucket(int tokens, long lastRefillSecond) { this.tokens = tokens; this.lastRefillSecond = lastRefillSecond; }
    }
}
