package com.yashwanth.doctor.ratelimit;

import java.time.Duration;
import java.time.Instant;

public class RateLimitState {

    private Instant windowStart = Instant.now();
    private int requestCount = 0;
    private Instant blockedUntil;
    private int violationCount = 0;
    private Instant lastSeen = Instant.now();

    public synchronized RateLimitDecision tryConsume(RateLimitProperties properties, Instant now) {
        lastSeen = now;

        if (blockedUntil != null) {
            if (now.isBefore(blockedUntil)) {
                return RateLimitDecision.blocked(blockedUntil, requestCount, violationCount);
            }

            blockedUntil = null;
            requestCount = 0;
            windowStart = now;
        }

        if (now.isAfter(windowStart.plus(properties.getWindow()))) {
            requestCount = 0;
            windowStart = now;
        }

        if (requestCount < properties.getRequestsPerMinute()) {
            requestCount++;
            return RateLimitDecision.allowed(properties.getRequestsPerMinute() - requestCount);
        }

        violationCount++;
        Duration blockDuration = violationCount >= properties.getRepeatThreshold()
                ? properties.getRepeatBlockDuration()
                : properties.getFirstBlockDuration();

        blockedUntil = now.plus(blockDuration);
        requestCount = 0;
        windowStart = now;

        return RateLimitDecision.blocked(blockedUntil, 0, violationCount);
    }

    public synchronized boolean isExpired(Instant now, long ttlMinutes) {
        return blockedUntil == null
                && requestCount == 0
                && Duration.between(lastSeen, now).toMinutes() >= ttlMinutes;
    }
}
