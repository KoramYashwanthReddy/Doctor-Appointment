package com.yashwanth.doctor.ratelimit;

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private final RateLimitProperties properties;
    private final Map<String, RateLimitState> states = new ConcurrentHashMap<>();

    public RateLimitService(RateLimitProperties properties) {
        this.properties = properties;
    }

    public RateLimitDecision check(HttpServletRequest request) {
        if (!properties.isEnabled()) {
            return RateLimitDecision.allowed(properties.getRequestsPerMinute());
        }

        String key = resolveKey(request);
        Instant now = Instant.now();

        RateLimitState state = states.computeIfAbsent(key, ignored -> new RateLimitState());
        RateLimitDecision decision = state.tryConsume(properties, now);

        cleanupExpiredStates(now);

        return decision;
    }

    public String resolveKey(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)
                && authentication.getName() != null
                && !authentication.getName().isBlank()) {
            return "user:" + authentication.getName().toLowerCase();
        }

        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return "ip:" + forwardedFor.split(",")[0].trim();
        }

        return "ip:" + request.getRemoteAddr();
    }

    private void cleanupExpiredStates(Instant now) {
        long ttl = properties.getStateTtlMinutes();
        states.forEach((key, state) -> {
            if (state.isExpired(now, ttl)) {
                states.remove(key, state);
            }
        });
    }
}
