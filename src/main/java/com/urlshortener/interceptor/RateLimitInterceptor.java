
package com.urlshortener.interceptor;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int MAX_REQUESTS = 10;

    private final Cache<String, AtomicInteger> requestCounts =
            Caffeine.newBuilder()
                    .maximumSize(10000)
                    .expireAfterWrite(1, TimeUnit.MINUTES)
                    .build();

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws IOException {

        String clientIp = request.getRemoteAddr();

        AtomicInteger counter = requestCounts.get(
                clientIp,
                key -> new AtomicInteger(0)
        );

        int requests = counter.incrementAndGet();

        if (requests > MAX_REQUESTS) {

            response.setStatus(429);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Retry-After", "60");

            response.getWriter().write(
                    "{\"message\":\"Too many requests. Please try again later.\"}"
            );

            return false;
        }

        return true;
    }
}
