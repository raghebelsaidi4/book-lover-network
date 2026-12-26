
package com.ragheb.book.ratelimit;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private static final DefaultRedisScript<List> RATE_LIMIT_SCRIPT =
            new DefaultRedisScript<>(
                    """
                            local current = redis.call('INCR', KEYS[1])
                            
                            if current == 1 then
                                redis.call('PEXPIRE', KEYS[1], ARGV[1])
                            end
                            
                            local ttl = redis.call('PTTL', KEYS[1])
                            
                            return {current, ttl}
                            """,
                    List.class
            );

    private final StringRedisTemplate redisTemplate;

    public RateLimitResult checkRateLimit(
            String clientIp,
            RateLimitPolicy policy
    ) {
        String key = "rate-limit:" + policy.name() + ":" + clientIp;

        List<?> result = redisTemplate.execute(
                RATE_LIMIT_SCRIPT,
                List.of(key),
                String.valueOf(policy.getDuration().toMillis())
        );

        if (result == null || result.size() != 2) {
            throw new IllegalStateException("Invalid Redis rate limit response");
        }

        long requestCount = ((Number) result.get(0)).longValue();
        long ttlMillis = ((Number) result.get(1)).longValue();

        long retryAfterSeconds = Math.max(
                0,
                (long) Math.ceil(ttlMillis / 1000.0)
        );

        long remaining = Math.max(
                0,
                policy.getLimit() - requestCount
        );

        boolean allowed = requestCount <= policy.getLimit();

        return new RateLimitResult(
                allowed,
                policy.getLimit(),
                remaining,
                retryAfterSeconds
        );
    }
}
