
package com.ragheb.book.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.RedisSystemException;

@Slf4j
public class RedisCacheErrorHandler implements CacheErrorHandler {

    @Override
    public void handleCacheGetError(
            RuntimeException exception,
            Cache cache,
            Object key
    ) {
        handleRedisError(exception, "GET", cache, key);
    }

    @Override
    public void handleCachePutError(
            RuntimeException exception,
            Cache cache,
            Object key,
            Object value
    ) {
        handleRedisError(exception, "PUT", cache, key);
    }

    @Override
    public void handleCacheEvictError(
            RuntimeException exception,
            Cache cache,
            Object key
    ) {
        handleRedisError(exception, "EVICT", cache, key);
    }

    @Override
    public void handleCacheClearError(
            RuntimeException exception,
            Cache cache
    ) {
        handleRedisError(exception, "CLEAR", cache, null);
    }

    private void handleRedisError(
            RuntimeException exception,
            String operation,
            Cache cache,
            Object key
    ) {
        if (exception instanceof RedisConnectionFailureException
                || exception instanceof RedisSystemException) {

            log.warn(
                    "Redis {} operation failed for cache '{}', key '{}'. "
                            + "Application will continue without caching.",
                    operation,
                    cache.getName(),
                    key,
                    exception
            );

            return;
        }

        throw exception;
    }
}
