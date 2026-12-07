package com.yashwanth.doctor.ratelimit;

import java.time.Instant;

public class RateLimitDecision {

    private final boolean allowed;
    private final int remaining;
    private final Instant blockedUntil;
    private final int violationCount;

    private RateLimitDecision(boolean allowed, int remaining, Instant blockedUntil, int violationCount) {
        this.allowed = allowed;
        this.remaining = remaining;
        this.blockedUntil = blockedUntil;
        this.violationCount = violationCount;
    }

    public static RateLimitDecision allowed(int remaining) {
        return new RateLimitDecision(true, Math.max(remaining, 0), null, 0);
    }

    public static RateLimitDecision blocked(Instant blockedUntil, int remaining, int violationCount) {
        return new RateLimitDecision(false, Math.max(remaining, 0), blockedUntil, violationCount);
    }

    public boolean isAllowed() {
        return allowed;
    }

    public int getRemaining() {
        return remaining;
    }

    public Instant getBlockedUntil() {
        return blockedUntil;
    }

    public int getViolationCount() {
        return violationCount;
    }
}
