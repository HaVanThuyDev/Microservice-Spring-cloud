package com.example.securityservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class SpeedLimiterFilter extends OncePerRequestFilter {

    private final Map<String, RequestCounter> requestCounts = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS = 10;
    private static final long TIME_WINDOW = 10_000;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String clientIp = request.getRemoteAddr();
        RequestCounter counter = requestCounts.computeIfAbsent(clientIp, k -> new RequestCounter());
        synchronized (counter) {
            long now = Instant.now().toEpochMilli();
            if (now - counter.startTime > TIME_WINDOW) {
                counter.startTime = now;
                counter.count.set(0);
            }

            if (counter.count.incrementAndGet() > MAX_REQUESTS) {
                response.setStatus(429);
                response.getWriter().write(" Too many requests. Please try again later.");
                return;
            }

        }

        filterChain.doFilter(request, response);
    }

    private static class RequestCounter {
        long startTime = Instant.now().toEpochMilli();
        AtomicInteger count = new AtomicInteger(0);
    }
}
