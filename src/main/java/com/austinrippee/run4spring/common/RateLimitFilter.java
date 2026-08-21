package com.austinrippee.run4spring.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS_PER_WINDOW = 30;
    private static final long WINDOW_MILLIS = 60_000;

    private final ConcurrentHashMap<String, Window> requestsByClient = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (request.getRequestURI().startsWith("/api/") && !isAllowed(clientId(request))) {
            response.setStatus(429);
            response.setContentType("text/plain");
            response.getWriter().write("Too many requests. Please slow down.");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean isAllowed(String clientId) {
        long now = System.currentTimeMillis();
        Window window = requestsByClient.compute(clientId, (id, existing) ->
                (existing == null || now - existing.windowStart > WINDOW_MILLIS) ? new Window(now) : existing);
        return window.count.incrementAndGet() <= MAX_REQUESTS_PER_WINDOW;
    }

    private String clientId(HttpServletRequest request) {
        String cfConnectingIp = request.getHeader("CF-Connecting-IP");
        if (cfConnectingIp != null && !cfConnectingIp.isBlank()) {
            return cfConnectingIp.trim();
        }
        return request.getRemoteAddr();
    }

    private static final class Window {
        final long windowStart;
        final AtomicInteger count = new AtomicInteger(0);

        Window(long windowStart) {
            this.windowStart = windowStart;
        }
    }
}