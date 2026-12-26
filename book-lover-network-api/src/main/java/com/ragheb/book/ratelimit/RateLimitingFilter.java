package com.ragheb.book.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        return !(
                ("POST".equals(method) && (
                        "/auth/authenticate".equals(path)
                                || "/auth/register".equals(path)
                ))
                        || ("GET".equals(method)
                        && "/auth/activate-account".equals(path))
        );
    }


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        RateLimitPolicy policy = resolvePolicy(request);
        String clientIp = request.getRemoteAddr();

        try {
            RateLimitResult result =
                    rateLimitService.checkRateLimit(clientIp, policy);

            // Rate Limit Headers
            response.setHeader(
                    "X-RateLimit-Limit",
                    String.valueOf(result.limit())
            );

            response.setHeader(
                    "X-RateLimit-Remaining",
                    String.valueOf(result.remaining())
            );

            if (!result.allowed()) {
                response.setHeader(
                        "Retry-After",
                        String.valueOf(result.retryAfterSeconds())
                );

                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setCharacterEncoding("UTF-8");

                response.getWriter().write("""
                        {
                            "status": 429,
                            "error": "Too Many Requests",
                            "message": "Rate limit exceeded. Please try again later."
                        }
                        """);
                return;
            }

            filterChain.doFilter(request, response);

        } catch (
                org.springframework.data.redis.RedisConnectionFailureException
                | org.springframework.data.redis.RedisSystemException ex
        ) {
            log.error("Redis unavailable. Rate limiting cannot be enforced.", ex);

            response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write("""
                    {
                        "status": 503,
                        "error": "Service Unavailable",
                        "message": "Authentication service is temporarily unavailable."
                    }
                    """);
        }
    }


    private RateLimitPolicy resolvePolicy(HttpServletRequest request) {
        String path = request.getServletPath();

        return switch (path) {
            case "/auth/authenticate" -> RateLimitPolicy.LOGIN;
            case "/auth/register" -> RateLimitPolicy.REGISTER;
            case "/auth/activate-account" -> RateLimitPolicy.ACTIVATE_ACCOUNT;
            default -> throw new IllegalStateException(
                    "Unsupported rate-limited endpoint: " + path
            );
        };
    }
}
