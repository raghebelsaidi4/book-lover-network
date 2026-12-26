package com.ragheb.book.ratelimit;

public record RateLimitResult(
        boolean allowed,
        int limit,
        long remaining,
        long retryAfterSeconds
) {
}
