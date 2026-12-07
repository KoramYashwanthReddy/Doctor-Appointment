package com.yashwanth.doctor.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Component
@ConfigurationProperties(prefix = "app.rate-limit")
public class RateLimitProperties {

    private boolean enabled = true;

    private int requestsPerMinute = 500;

    @DurationUnit(ChronoUnit.MINUTES)
    private Duration window = Duration.ofMinutes(1);

    @DurationUnit(ChronoUnit.MINUTES)
    private Duration firstBlockDuration = Duration.ofMinutes(15);

    @DurationUnit(ChronoUnit.MINUTES)
    private Duration repeatBlockDuration = Duration.ofMinutes(30);

    private int repeatThreshold = 3;

    private long stateTtlMinutes = 60L;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getRequestsPerMinute() {
        return requestsPerMinute;
    }

    public void setRequestsPerMinute(int requestsPerMinute) {
        this.requestsPerMinute = requestsPerMinute;
    }

    public Duration getWindow() {
        return window;
    }

    public void setWindow(Duration window) {
        this.window = window;
    }

    public Duration getFirstBlockDuration() {
        return firstBlockDuration;
    }

    public void setFirstBlockDuration(Duration firstBlockDuration) {
        this.firstBlockDuration = firstBlockDuration;
    }

    public Duration getRepeatBlockDuration() {
        return repeatBlockDuration;
    }

    public void setRepeatBlockDuration(Duration repeatBlockDuration) {
        this.repeatBlockDuration = repeatBlockDuration;
    }

    public int getRepeatThreshold() {
        return repeatThreshold;
    }

    public void setRepeatThreshold(int repeatThreshold) {
        this.repeatThreshold = repeatThreshold;
    }

    public long getStateTtlMinutes() {
        return stateTtlMinutes;
    }

    public void setStateTtlMinutes(long stateTtlMinutes) {
        this.stateTtlMinutes = stateTtlMinutes;
    }
}
