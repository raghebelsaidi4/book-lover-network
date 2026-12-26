package com.ragheb.book.ratelimit;

import java.time.Duration;

public enum RateLimitPolicy {

    LOGIN(5, Duration.ofMinutes(1)),
    REGISTER(3, Duration.ofMinutes(1)),
    ACTIVATE_ACCOUNT(5, Duration.ofMinutes(1));

    private final int limit;
    private final Duration duration;

    RateLimitPolicy(int limit, Duration duration) {
        this.limit = limit;
        this.duration = duration;
    }

    public int getLimit() {
        return limit;
    }

    public Duration getDuration() {
        return duration;
    }
}
