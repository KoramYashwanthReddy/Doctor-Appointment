package com.yashwanth.doctor.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yashwanth.doctor.exception.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class ApiRateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;
    private final RateLimitProperties properties;
    private final ObjectMapper objectMapper;

    public ApiRateLimitFilter(RateLimitService rateLimitService,
                              RateLimitProperties properties,
                              ObjectMapper objectMapper) {
        this.rateLimitService = rateLimitService;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        return !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        RateLimitDecision decision = rateLimitService.check(request);

        response.setHeader("X-RateLimit-Limit", String.valueOf(properties.getRequestsPerMinute()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(decision.getRemaining()));

        if (decision.isAllowed()) {
            filterChain.doFilter(request, response);
            return;
        }

        long retryAfterSeconds = Math.max(
                1,
                Duration.between(java.time.Instant.now(), decision.getBlockedUntil()).getSeconds()
        );

        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        response.setHeader("X-RateLimit-Reset", String.valueOf(retryAfterSeconds));
        response.setContentType("application/json");

        ApiError error = new ApiError(
                LocalDateTime.now(ZoneId.systemDefault()),
                HttpStatus.TOO_MANY_REQUESTS.value(),
                HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
                "Rate limit exceeded. Please wait " + formatDuration(decision.getBlockedUntil()) + " before retrying.",
                request.getRequestURI()
        );

        objectMapper.writeValue(response.getWriter(), error);
    }

    private String formatDuration(java.time.Instant blockedUntil) {
        Duration duration = Duration.between(java.time.Instant.now(), blockedUntil);
        long minutes = Math.max(0, duration.toMinutes());
        long seconds = Math.max(0, duration.minusMinutes(minutes).getSeconds());
        if (minutes > 0) {
            return minutes + " minute" + (minutes == 1 ? "" : "s") + " " + seconds + " second" + (seconds == 1 ? "" : "s");
        }
        return seconds + " second" + (seconds == 1 ? "" : "s");
    }
}
